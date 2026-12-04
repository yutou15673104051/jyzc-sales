package com.sbwork.sales.support;

import com.sbwork.sys.service.SysAttachmentService;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 名录照片、封面保存后确认附件，避免临时文件被清掉。
 */
public final class SalesFiles {

    private SalesFiles() {
    }

    public static String blankToNull(String value) {
        return StringUtils.isBlank(value) ? null : value.trim();
    }

    public static void confirm(SysAttachmentService attachmentService, String previousFile, String currentFile) {
        List<String> removed = new ArrayList<>();
        String previous = blankToNull(previousFile);
        String current = blankToNull(currentFile);
        if (previous != null && !previous.equals(current)) {
            removed.add(previous);
        }
        List<String> confirmIds = new ArrayList<>();
        if (current != null && attachmentService.getById(current) != null) {
            confirmIds.add(current);
        }
        if (removed.isEmpty() && confirmIds.isEmpty()) {
            return;
        }
        attachmentService.confirms(
                removed.isEmpty() ? null : removed.toArray(new String[0]),
                confirmIds.isEmpty() ? null : confirmIds.toArray(new String[0])
        );
    }
}
