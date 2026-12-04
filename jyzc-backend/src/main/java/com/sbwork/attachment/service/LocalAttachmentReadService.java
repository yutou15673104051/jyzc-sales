package com.sbwork.attachment.service;

import com.sbwork.sys.form.SysAttachmentForm;
import com.sbwork.sys.service.SysAttachmentService;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.OutputStream;
import java.io.RandomAccessFile;

/**
 * 本地附件读取：按 sys_attachment.id 找文件，支持 HTTP Range（视频拖进度）。
 */
@Service
public class LocalAttachmentReadService {

    private static final Logger log = LoggerFactory.getLogger(LocalAttachmentReadService.class);
    private static final int BUF_SIZE = 8192;
    /** 视频无 Range / 开口 Range 时单次最多返回的字节，促使播放器按块续传。 */
    private static final long VIDEO_RANGE_CHUNK = 2L * 1024 * 1024;
    private static final int FLUSH_EVERY = 64 * 1024;

    @Resource
    private SysAttachmentService sysAttachmentService;

    public void read(String id, HttpServletRequest request, HttpServletResponse response) {
        try {
            if (StringUtils.isBlank(id)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            SysAttachmentForm form = sysAttachmentService.getById(id.trim());
            if (form == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            File file = sysAttachmentService.getFile(form, false);
            if (file == null || !file.isFile()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            readFile(file, resolveContentType(form.getFileType(), file.getName()), request, response);
        } catch (Exception e) {
            handleReadError("读取附件失败, id=" + id, e, response);
        }
    }

    /**
     * 按本地文件输出，支持 HTTP Range（视频拖进度）。
     */
    public void readFile(File file, String contentType, HttpServletRequest request, HttpServletResponse response) {
        try {
            if (file == null || !file.isFile()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            long fileLength = file.length();
            response.setHeader("Accept-Ranges", "bytes");
            response.setHeader("Access-Control-Expose-Headers", "Content-Range, Accept-Ranges, Content-Length, Content-Type");
            response.setContentType(StringUtils.isBlank(contentType) ? "application/octet-stream" : contentType);
            response.setHeader("Content-Disposition", "inline");

            if (fileLength <= 0) {
                response.setStatus(HttpServletResponse.SC_OK);
                response.setContentLengthLong(0);
                return;
            }

            String rangeHeader = request.getHeader("Range");
            boolean hasByteRange = StringUtils.isNotBlank(rangeHeader) && rangeHeader.startsWith("bytes=");
            long start = 0;
            long end = fileLength - 1;
            boolean partial = false;

            if (hasByteRange) {
                long[] range = parseRange(rangeHeader, fileLength);
                if (range == null) {
                    response.setStatus(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
                    response.setHeader("Content-Range", "bytes */" + fileLength);
                    return;
                }
                if (isVideoContentType(contentType)) {
                    capOpenVideoRange(range, fileLength, rangeHeader);
                }
                start = range[0];
                end = range[1];
                partial = true;
            }

            long outLength = end - start + 1;
            if (partial) {
                response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
                response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileLength);
            } else {
                response.setStatus(HttpServletResponse.SC_OK);
            }
            response.setContentLengthLong(outLength);
            if ("HEAD".equalsIgnoreCase(request.getMethod())) {
                return;
            }
            copyRange(file, start, end, response);
        } catch (Exception e) {
            handleReadError("读取文件失败, file=" + (file == null ? "" : file.getAbsolutePath()), e, response);
        }
    }

    private void copyRange(File file, long start, long end, HttpServletResponse response) throws Exception {
        if (end < start) {
            return;
        }
        try (RandomAccessFile raf = new RandomAccessFile(file, "r");
             OutputStream out = response.getOutputStream()) {
            raf.seek(start);
            long remaining = end - start + 1;
            byte[] buf = new byte[BUF_SIZE];
            long sinceFlush = 0;
            while (remaining > 0) {
                int len = raf.read(buf, 0, (int) Math.min(buf.length, remaining));
                if (len < 0) {
                    break;
                }
                out.write(buf, 0, len);
                remaining -= len;
                sinceFlush += len;
                if (sinceFlush >= FLUSH_EVERY) {
                    out.flush();
                    sinceFlush = 0;
                }
            }
            out.flush();
        }
    }

    private boolean isVideoContentType(String contentType) {
        if (StringUtils.isBlank(contentType)) {
            return false;
        }
        String type = contentType.trim().toLowerCase();
        int semi = type.indexOf(';');
        if (semi >= 0) {
            type = type.substring(0, semi).trim();
        }
        return type.startsWith("video/");
    }

    /**
     * 只截开口 Range（bytes=N-）和过大的后缀 Range（bytes=-N）。
     * 闭合区间（bytes=N-M，含 Safari 的 0-1）原样返回。
     * 开口请求必须保留起点：bytes=2097152- 应继续从 2MB 读，不能改成文件尾。
     */
    private void capOpenVideoRange(long[] range, long fileLength, String rangeHeader) {
        String spec = rangeHeader.substring("bytes=".length()).trim();
        int comma = spec.indexOf(',');
        if (comma >= 0) {
            spec = spec.substring(0, comma).trim();
        }
        boolean suffix = spec.startsWith("-");
        boolean openEnded = !suffix && spec.endsWith("-");
        if (!openEnded && !suffix) {
            return;
        }
        long start = range[0];
        long end = range[1];
        if (end - start + 1 <= VIDEO_RANGE_CHUNK) {
            return;
        }
        if (suffix) {
            range[0] = end - VIDEO_RANGE_CHUNK + 1;
        } else {
            range[1] = start + VIDEO_RANGE_CHUNK - 1;
        }
        if (range[0] < 0) {
            range[0] = 0;
        }
        if (range[1] > fileLength - 1) {
            range[1] = fileLength - 1;
        }
    }

    private long[] parseRange(String rangeHeader, long fileLength) {
        if (fileLength <= 0) {
            return null;
        }
        String spec = rangeHeader.substring("bytes=".length()).trim();
        int comma = spec.indexOf(',');
        if (comma >= 0) {
            spec = spec.substring(0, comma).trim();
        }
        if (spec.isEmpty()) {
            return null;
        }
        try {
            if (spec.startsWith("-")) {
                long suffix = Long.parseLong(spec.substring(1));
                if (suffix <= 0) {
                    return null;
                }
                long start = Math.max(0, fileLength - suffix);
                return new long[]{start, fileLength - 1};
            }
            int dash = spec.indexOf('-');
            if (dash < 0) {
                return null;
            }
            long start = Long.parseLong(spec.substring(0, dash));
            long end = dash == spec.length() - 1 ? fileLength - 1 : Long.parseLong(spec.substring(dash + 1));
            if (start < 0 || start >= fileLength || end < start) {
                return null;
            }
            if (end >= fileLength) {
                end = fileLength - 1;
            }
            return new long[]{start, end};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String resolveContentType(String fileType, String fileName) {
        String ext = "";
        if (StringUtils.isNotBlank(fileType)) {
            ext = fileType.trim().toLowerCase();
            if (ext.startsWith(".")) {
                ext = ext.substring(1);
            }
        }
        if (StringUtils.isBlank(ext) && StringUtils.isNotBlank(fileName)) {
            int dot = fileName.lastIndexOf('.');
            if (dot >= 0 && dot < fileName.length() - 1) {
                ext = fileName.substring(dot + 1).toLowerCase();
            }
        }
        if ("mp4".equals(ext) || "m4v".equals(ext)) {
            return "video/mp4";
        }
        if ("mov".equals(ext) || "qt".equals(ext)) {
            return "video/quicktime";
        }
        if ("webm".equals(ext)) {
            return "video/webm";
        }
        if ("avi".equals(ext)) {
            return "video/x-msvideo";
        }
        if ("mkv".equals(ext)) {
            return "video/x-matroska";
        }
        if ("jpg".equals(ext) || "jpeg".equals(ext)) {
            return "image/jpeg";
        }
        if ("png".equals(ext)) {
            return "image/png";
        }
        if ("webp".equals(ext)) {
            return "image/webp";
        }
        if ("gif".equals(ext)) {
            return "image/gif";
        }
        if ("bmp".equals(ext)) {
            return "image/bmp";
        }
        String mapped = sysAttachmentService.getContentType(StringUtils.isBlank(ext) ? "" : "." + ext);
        return StringUtils.isBlank(mapped) ? "application/octet-stream" : mapped;
    }

    private void handleReadError(String message, Exception e, HttpServletResponse response) {
        if (isClientAbort(e)) {
            return;
        }
        log.error(message, e);
        if (!response.isCommitted()) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private boolean isClientAbort(Throwable e) {
        while (e != null) {
            String name = e.getClass().getName();
            if (name.contains("ClientAbortException") || name.contains("EofException")) {
                return true;
            }
            e = e.getCause();
        }
        return false;
    }
}
