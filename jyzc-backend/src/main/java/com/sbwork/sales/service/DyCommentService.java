package com.sbwork.sales.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sbwork.base.service.BaseService;
import com.sbwork.sales.convert.DyCommentConvert;
import com.sbwork.sales.entity.DyComment;
import com.sbwork.sales.entity.DyCommentConfig;
import com.sbwork.sales.entity.DyCommentRefreshLog;
import com.sbwork.sales.entity.DyMonitor;
import com.sbwork.sales.form.DyCommentConfigForm;
import com.sbwork.sales.form.DyCommentForm;
import com.sbwork.sales.form.DyCommentRefreshForm;
import com.sbwork.sales.form.DyCommentRefreshProgressForm;
import com.sbwork.sales.persistence.DyCommentConfigMapper;
import com.sbwork.sales.persistence.DyCommentMapper;
import com.sbwork.sales.persistence.DyCommentRefreshLogMapper;
import com.sbwork.sales.persistence.DyMonitorMapper;
import com.sbwork.sales.searchForm.DyCommentConfigSearchForm;
import com.sbwork.sales.searchForm.DyCommentSearchForm;
import com.sbwork.sales.searchForm.DyMonitorSearchForm;
import com.sbwork.sales.support.DyCommentBody;
import com.sbwork.sales.support.DyCommentCurlParser;
import com.sbwork.sales.support.DyCommentDropRules;
import com.sbwork.sales.support.KsCommentBody;
import com.sbwork.sales.support.KsCommentCurlParser;
import com.sbwork.sales.support.VideoPlatform;
import com.sbwork.sales.support.XhsPublishTime;
import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 用保存的评论 curl 拉取监控池视频的一级评论。抖音只刷平台为 dy 的视频，快手只刷 ks。
 * 评论时间不晚于该视频上次更新时间的不入库。命中 DyCommentDropRules 的也不入库。新评论状态为未读。
 */
@Service
public class DyCommentService implements BaseService<DyCommentSearchForm, DyCommentForm> {

    public static final String STATUS_UNREAD = "未读";
    public static final String STATUS_READ = "已读";
    public static final String STATUS_CONTACTED = "已联系";
    private static final String[] STATUSES = {STATUS_UNREAD, STATUS_READ, STATUS_CONTACTED};

    private static final int MAX_RESPONSE_BYTES = 8 * 1024 * 1024;
    private static final int MAX_PAGES = 20;
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    private final Object refreshGate = new Object();
    private volatile boolean refreshRunning;
    private volatile boolean refreshCancel;
    private volatile HttpURLConnection activeConnection;
    private final AtomicInteger refreshDone = new AtomicInteger();
    private final AtomicInteger refreshTotal = new AtomicInteger();

    @Resource
    private DyCommentMapper dyCommentMapper;

    @Resource
    private DyCommentConfigMapper dyCommentConfigMapper;

    @Resource
    private DyCommentRefreshLogMapper dyCommentRefreshLogMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private DyMonitorMapper dyMonitorMapper;

    @Resource
    private DyCommentConvert dyCommentConvert;

    @Override
    public List<DyCommentForm> listPageBySearchForm(DyCommentSearchForm searchForm) {
        if (searchForm.getDeleteFlag() == null) {
            searchForm.setDeleteFlag(false);
        }
        if (!searchForm.isOrderBy()) {
            searchForm.setOrderByStr("(CASE WHEN status = '未读' THEN 0 ELSE 1 END) ASC, comment_time DESC");
        }
        return dyCommentConvert.convertToFormList(dyCommentMapper.getBySearchForm(searchForm));
    }

    @Override
    public DyCommentForm commit(DyCommentForm form) {
        throw new IllegalArgumentException("评论通过刷新保存");
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void changeStatus(String id, String status) {
        if (StringUtils.isBlank(id)) {
            throw new IllegalArgumentException("请选择要变更的评论");
        }
        String next = status == null ? "" : status.trim();
        boolean allowed = false;
        for (String item : STATUSES) {
            if (item.equals(next)) {
                allowed = true;
                break;
            }
        }
        if (!allowed) {
            throw new IllegalArgumentException("状态只能是未读、已读、已联系");
        }
        DyComment row = dyCommentMapper.getByKeyId(id.trim());
        if (row == null || Boolean.TRUE.equals(row.getDeleteFlag())) {
            throw new IllegalArgumentException("评论不存在");
        }
        row.setStatus(next);
        dyCommentMapper.update(row);
    }

    /**
     * 从库里删掉评论。表格勾选后走这条。
     */
    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void remove(String... ids) {
        if (ids == null) {
            return;
        }
        for (String id : ids) {
            if (StringUtils.isBlank(id)) {
                continue;
            }
            dyCommentMapper.deleteByKeyId(id.trim());
        }
    }

    /**
     * 把选中的评论标为已读。
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void markRead(String... ids) {
        if (ids == null || ids.length == 0) {
            throw new IllegalArgumentException("请选择要标为已读的评论");
        }
        int chosen = 0;
        for (String id : ids) {
            if (StringUtils.isBlank(id)) {
                continue;
            }
            chosen++;
            DyComment row = dyCommentMapper.getByKeyId(id.trim());
            if (row == null || Boolean.TRUE.equals(row.getDeleteFlag())) {
                continue;
            }
            if (STATUS_READ.equals(row.getStatus())) {
                continue;
            }
            row.setStatus(STATUS_READ);
            dyCommentMapper.update(row);
        }
        if (chosen == 0) {
            throw new IllegalArgumentException("请选择要标为已读的评论");
        }
    }

    public int unreadCount() {
        return countOf("SELECT COUNT(*) FROM dy_comment WHERE delete_flag = 'N' AND status = ?", STATUS_UNREAD);
    }

    public DyCommentConfigForm curlInfo() {
        return toConfigForm(loadConfig(VideoPlatform.DY), loadConfig(VideoPlatform.KS), null);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public DyCommentConfigForm saveCurl(String curl) {
        String platform = VideoPlatform.commentCurlPlatform(curl);
        String sampleId;
        if (VideoPlatform.KS.equals(platform)) {
            sampleId = KsCommentCurlParser.parse(curl).getPhotoId();
        } else {
            sampleId = DyCommentCurlParser.parse(curl).getAwemeId();
        }
        Date now = new Date();
        DyCommentConfig row = loadConfig(platform);
        if (row == null) {
            row = new DyCommentConfig();
            row.setId(null);
            row.setVersion(0);
            row.setDeleteFlag(false);
            row.setPlatform(platform);
            row.setCurlText(curl);
            row.setAwemeId(limit(sampleId, 64));
            row.setSaveTime(now);
            dyCommentConfigMapper.insert(row);
        } else {
            row.setDeleteFlag(false);
            row.setPlatform(platform);
            row.setCurlText(curl);
            row.setAwemeId(limit(sampleId, 64));
            row.setSaveTime(now);
            dyCommentConfigMapper.update(row);
        }
        return toConfigForm(loadConfig(VideoPlatform.DY), loadConfig(VideoPlatform.KS), platform);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public DyCommentRefreshForm refresh() {
        synchronized (refreshGate) {
            if (refreshRunning) {
                throw new IllegalArgumentException("正在刷新，请稍候");
            }
            refreshCancel = false;
            refreshRunning = true;
            refreshDone.set(0);
            refreshTotal.set(0);
        }
        try {
            List<DyMonitor> videos = loadPool();
            if (videos.isEmpty()) {
                throw new IllegalArgumentException("监控池是空的");
            }
            boolean needDy = false;
            boolean needKs = false;
            for (DyMonitor video : videos) {
                if (video == null || StringUtils.isBlank(video.getVideoId())) {
                    continue;
                }
                if (VideoPlatform.isKs(video.getPlatform())) {
                    needKs = true;
                } else {
                    needDy = true;
                }
            }
            DyCommentCurlParser.DyCommentCall dyCall = null;
            KsCommentCurlParser.KsCommentCall ksCall = null;
            if (needDy) {
                DyCommentConfig dyConfig = loadConfig(VideoPlatform.DY);
                if (dyConfig == null || StringUtils.isBlank(dyConfig.getCurlText())) {
                    throw new IllegalArgumentException("请先保存抖音评论接口 curl");
                }
                dyCall = DyCommentCurlParser.parse(dyConfig.getCurlText());
            }
            if (needKs) {
                DyCommentConfig ksConfig = loadConfig(VideoPlatform.KS);
                if (ksConfig == null || StringUtils.isBlank(ksConfig.getCurlText())) {
                    throw new IllegalArgumentException("请先保存快手评论接口 curl");
                }
                ksCall = KsCommentCurlParser.parse(ksConfig.getCurlText());
            }
            refreshTotal.set(videos.size());
            Date now = new Date();
            int fetched = 0;
            int inserted = 0;
            int skipped = 0;
            StringBuilder errors = new StringBuilder();
            boolean cancelled = false;
            for (DyMonitor video : videos) {
                if (refreshCancel) {
                    cancelled = true;
                    break;
                }
                try {
                    if (video == null || StringUtils.isBlank(video.getVideoId())) {
                        continue;
                    }
                    int[] counts = VideoPlatform.isKs(video.getPlatform())
                            ? refreshKsOne(ksCall, video, now, errors)
                            : refreshOne(dyCall, video, now, errors);
                    fetched += counts[0];
                    inserted += counts[1];
                    skipped += counts[2];
                    if (refreshCancel) {
                        cancelled = true;
                        break;
                    }
                } finally {
                    refreshDone.incrementAndGet();
                }
            }
            DyCommentRefreshForm result = new DyCommentRefreshForm();
            result.setVideoCount(videos.size());
            result.setFetched(fetched);
            result.setInserted(inserted);
            result.setSkipped(skipped);
            result.setCancelled(cancelled);
            if (errors.length() > 0) {
                result.setError(errors.toString());
            }
            recordRun(now, inserted, result.getError());
            fillStat(result);
            return result;
        } finally {
            refreshRunning = false;
        }
    }

    public void cancelRefresh() {
        HttpURLConnection connection;
        synchronized (refreshGate) {
            if (!refreshRunning) {
                return;
            }
            refreshCancel = true;
            connection = activeConnection;
        }
        if (connection != null) {
            connection.disconnect();
        }
    }

    public DyCommentRefreshProgressForm refreshProgress() {
        DyCommentRefreshProgressForm form = new DyCommentRefreshProgressForm();
        form.setDone(refreshDone.get());
        form.setTotal(refreshTotal.get());
        form.setRunning(refreshRunning);
        return form;
    }

    public DyCommentRefreshForm refreshStat() {
        DyCommentRefreshForm form = new DyCommentRefreshForm();
        fillStat(form);
        return form;
    }

    private int[] refreshOne(DyCommentCurlParser.DyCommentCall call, DyMonitor video, Date now, StringBuilder errors) {
        String videoId = video.getVideoId().trim();
        String title = limit(video.getTitle(), 500);
        String url = limit(video.getVideoUrl(), 800);
        String label = title.isEmpty() ? videoId : title;
        Set<String> known = loadCommentIds(VideoPlatform.DY, videoId);
        Date watermark = video.getLastRefreshTime();
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        long cursor = 0L;
        boolean touched = false;
        boolean complete = true;
        for (int page = 1; page <= MAX_PAGES; page++) {
            if (refreshCancel) {
                complete = false;
                break;
            }
            DyCommentCurlParser.updateReferer(call.getHeaders(), videoId);
            String requestUrl = DyCommentCurlParser.replaceQuery(call.getUrl(), videoId, cursor);
            String body;
            try {
                body = request(call, requestUrl);
            } catch (IllegalArgumentException ex) {
                appendError(errors, label, page, ex.getMessage());
                break;
            }
            if (body == null) {
                complete = false;
                break;
            }
            DyCommentBody.Result result = DyCommentBody.read(body, cursor);
            if (result.getError() != null) {
                appendError(errors, label, page, result.getError());
                break;
            }
            touched = true;
            int[] counts = saveComments(result.getComments(), VideoPlatform.DY, videoId, title, url, known, watermark, now);
            fetched += counts[0];
            inserted += counts[1];
            skipped += counts[2];
            addNewCommentCount(video, counts[1]);
            if (!result.isHasMore()) {
                break;
            }
            if (refreshCancel) {
                complete = false;
                break;
            }
            long next = result.getNextCursor();
            if (next <= cursor) {
                break;
            }
            cursor = next;
        }
        if (touched && complete) {
            video.setLastRefreshTime(now);
            dyMonitorMapper.update(video);
        } else if (inserted > 0) {
            dyMonitorMapper.update(video);
        }
        return new int[]{fetched, inserted, skipped};
    }

    /**
     * 只累加真正入库的新评论。评论监控里删除评论不改这个数。
     */
    private void addNewCommentCount(DyMonitor video, int inserted) {
        if (video == null || inserted <= 0) {
            return;
        }
        int current = video.getNewCommentCount() == null ? 0 : video.getNewCommentCount();
        video.setNewCommentCount(current + inserted);
    }

    private int[] refreshKsOne(KsCommentCurlParser.KsCommentCall call, DyMonitor video, Date now, StringBuilder errors) {
        String videoId = video.getVideoId().trim();
        String title = limit(video.getTitle(), 500);
        String url = limit(video.getVideoUrl(), 800);
        String label = title.isEmpty() ? videoId : title;
        Set<String> known = loadCommentIds(VideoPlatform.KS, videoId);
        Date watermark = video.getLastRefreshTime();
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        String cursor = "";
        boolean touched = false;
        boolean complete = true;
        for (int page = 1; page <= MAX_PAGES; page++) {
            if (refreshCancel) {
                complete = false;
                break;
            }
            String requestBody = KsCommentCurlParser.replaceBody(call.getBody(), videoId, cursor);
            String body;
            try {
                body = requestPost(call.getUrl(), call.getHeaders(), requestBody);
            } catch (IllegalArgumentException ex) {
                appendError(errors, label, page, ex.getMessage());
                break;
            }
            if (body == null) {
                complete = false;
                break;
            }
            KsCommentBody.Result result = KsCommentBody.read(body, cursor);
            if (result.getError() != null) {
                appendError(errors, label, page, result.getError());
                break;
            }
            touched = true;
            int[] counts = saveKsComments(result.getComments(), videoId, title, url, known, watermark, now);
            fetched += counts[0];
            inserted += counts[1];
            skipped += counts[2];
            addNewCommentCount(video, counts[1]);
            if (!result.isHasMore()) {
                break;
            }
            if (refreshCancel) {
                complete = false;
                break;
            }
            String next = result.getNextCursor();
            if (next == null || next.isEmpty() || next.equals(cursor)) {
                break;
            }
            cursor = next;
        }
        if (touched && complete) {
            video.setLastRefreshTime(now);
            dyMonitorMapper.update(video);
        } else if (inserted > 0) {
            dyMonitorMapper.update(video);
        }
        return new int[]{fetched, inserted, skipped};
    }

    private int[] saveComments(List<JsonNode> comments, String platform, String videoId, String title, String url,
                               Set<String> known, Date watermark, Date now) {
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        if (comments == null || comments.isEmpty()) {
            return new int[]{0, 0, 0};
        }
        for (JsonNode comment : comments) {
            String commentId = comment.path("cid").asText("").trim();
            if (commentId.isEmpty()) {
                continue;
            }
            fetched++;
            Date time = commentTime(comment);
            if (watermark == null || time == null || !time.after(watermark)) {
                skipped++;
                continue;
            }
            String content = limit(commentText(comment), 2000);
            String name = limit(nickname(comment), 100);
            String ip = limit(normalizeIpLocation(ipLocation(comment)), 50);
            if (DyCommentDropRules.drop(content, name, ip)) {
                skipped++;
                continue;
            }
            String storedId = limit(commentId, 64);
            if (!known.add(storedId)) {
                skipped++;
                continue;
            }
            DyComment row = new DyComment();
            row.setId(null);
            row.setVersion(0);
            row.setDeleteFlag(false);
            row.setCommentId(storedId);
            row.setVideoId(limit(videoId, 64));
            row.setPlatform(VideoPlatform.normalize(platform));
            row.setVideoTitle(title);
            row.setVideoUrl(url);
            row.setContent(content);
            row.setNickname(name);
            row.setCommentTime(time);
            row.setIpLocation(ip);
            row.setStatus(STATUS_UNREAD);
            row.setFetchTime(now);
            dyCommentMapper.insert(row);
            inserted++;
        }
        return new int[]{fetched, inserted, skipped};
    }

    private int[] saveKsComments(List<JsonNode> comments, String videoId, String title, String url,
                                 Set<String> known, Date watermark, Date now) {
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        if (comments == null || comments.isEmpty()) {
            return new int[]{0, 0, 0};
        }
        for (JsonNode comment : comments) {
            String commentId = KsCommentBody.commentId(comment);
            if (commentId.isEmpty()) {
                continue;
            }
            fetched++;
            Date time = ksCommentTime(comment);
            if (watermark == null || time == null || !time.after(watermark)) {
                skipped++;
                continue;
            }
            String content = limit(firstText(comment.path("content"), comment.path("text")), 2000);
            String name = limit(firstText(comment.path("author_name"), comment.path("authorName"), comment.path("userName")), 100);
            String ip = limit(normalizeIpLocation(firstText(
                    comment.path("ipLocation"), comment.path("ip_location"), comment.path("area"),
                    comment.path("commentAuthorArea"))), 50);
            if (DyCommentDropRules.drop(content, name, ip)) {
                skipped++;
                continue;
            }
            String storedId = limit(commentId, 64);
            if (!known.add(storedId)) {
                skipped++;
                continue;
            }
            DyComment row = new DyComment();
            row.setId(null);
            row.setVersion(0);
            row.setDeleteFlag(false);
            row.setCommentId(storedId);
            row.setVideoId(limit(videoId, 64));
            row.setPlatform(VideoPlatform.KS);
            row.setVideoTitle(title);
            row.setVideoUrl(url);
            row.setContent(content);
            row.setNickname(name);
            row.setCommentTime(time);
            row.setIpLocation(ip);
            row.setStatus(STATUS_UNREAD);
            row.setFetchTime(now);
            dyCommentMapper.insert(row);
            inserted++;
        }
        return new int[]{fetched, inserted, skipped};
    }

    private Date ksCommentTime(JsonNode comment) {
        JsonNode node = comment.path("timestamp");
        if (node.isMissingNode() || node.isNull()) {
            node = comment.path("time");
        }
        if (node.isMissingNode() || node.isNull()) {
            return null;
        }
        if (node.isNumber() || (node.isTextual() && node.asText("").trim().matches("\\d+"))) {
            long raw;
            try {
                raw = node.isNumber() ? node.asLong() : Long.parseLong(node.asText("").trim());
            } catch (NumberFormatException ex) {
                return null;
            }
            if (raw <= 0) {
                return null;
            }
            if (raw < 100000000000L) {
                raw *= 1000L;
            }
            return new Date(raw);
        }
        String text = node.asText("").trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(text);
        } catch (Exception ex) {
            return null;
        }
    }

    private String commentText(JsonNode comment) {
        return firstText(comment.path("text"), comment.path("content"));
    }

    private String nickname(JsonNode comment) {
        JsonNode user = comment.path("user");
        return firstText(user.path("nickname"), user.path("nick_name"));
    }

    private String ipLocation(JsonNode comment) {
        JsonNode user = comment.path("user");
        return firstText(comment.path("ip_label"), comment.path("ip_location"), user.path("ip_location"));
    }

    private String normalizeIpLocation(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw.trim();
        if (text.startsWith("IP属地")) {
            text = text.substring("IP属地".length()).trim();
            if (text.startsWith("：") || text.startsWith(":")) {
                text = text.substring(1).trim();
            }
        }
        if (text.isEmpty() || "CN".equalsIgnoreCase(text)) {
            return "";
        }
        return text;
    }

    private Date commentTime(JsonNode comment) {
        JsonNode node = comment.path("create_time");
        if (node.isMissingNode() || node.isNull()) {
            return null;
        }
        long raw;
        try {
            raw = node.isNumber() ? node.asLong() : Long.parseLong(node.asText("").trim());
        } catch (NumberFormatException ex) {
            return null;
        }
        if (raw <= 0) {
            return null;
        }
        if (raw < 100000000000L) {
            raw *= 1000L;
        }
        return new Date(raw);
    }

    private String firstText(JsonNode... nodes) {
        for (JsonNode node : nodes) {
            if (node == null || node.isMissingNode() || node.isNull()) {
                continue;
            }
            String text = node.asText("").trim();
            if (!text.isEmpty() && !"null".equals(text)) {
                return text;
            }
        }
        return "";
    }

    /**
     * 库里还在的评论不再插入，以前逻辑删除留下的也算。
     */
    private Set<String> loadCommentIds(String platform, String videoId) {
        List<String> rows = jdbcTemplate.queryForList(
                "SELECT comment_id FROM dy_comment WHERE video_id = ? AND IFNULL(NULLIF(platform, ''), 'dy') = ?",
                String.class,
                videoId,
                VideoPlatform.normalize(platform));
        Set<String> ids = new HashSet<String>();
        if (rows == null) {
            return ids;
        }
        for (String row : rows) {
            if (StringUtils.isNotBlank(row)) {
                ids.add(row.trim());
            }
        }
        return ids;
    }

    private List<DyMonitor> loadPool() {
        DyMonitorSearchForm searchForm = new DyMonitorSearchForm();
        searchForm.setDeleteFlag(false);
        searchForm.setSearchAll(true);
        List<DyMonitor> rows = dyMonitorMapper.getBySearchForm(searchForm);
        if (rows == null) {
            return new java.util.ArrayList<DyMonitor>();
        }
        return rows;
    }

    private DyCommentConfig loadConfig(String platform) {
        DyCommentConfigSearchForm searchForm = new DyCommentConfigSearchForm();
        searchForm.setDeleteFlag(false);
        searchForm.setPlatform(VideoPlatform.normalize(platform));
        searchForm.setSearchAll(true);
        List<DyCommentConfig> rows = dyCommentConfigMapper.getBySearchForm(searchForm);
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        return rows.get(0);
    }

    private DyCommentConfigForm toConfigForm(DyCommentConfig dy, DyCommentConfig ks, String savedPlatform) {
        DyCommentConfigForm form = new DyCommentConfigForm();
        boolean dySaved = dy != null && StringUtils.isNotBlank(dy.getCurlText());
        boolean ksSaved = ks != null && StringUtils.isNotBlank(ks.getCurlText());
        form.setDySaved(dySaved);
        form.setKsSaved(ksSaved);
        form.setDyAwemeId(dySaved && dy.getAwemeId() != null ? dy.getAwemeId() : "");
        form.setKsAwemeId(ksSaved && ks.getAwemeId() != null ? ks.getAwemeId() : "");
        form.setDySaveTimeLabel(dySaved ? XhsPublishTime.label(dy.getSaveTime()) : "");
        form.setKsSaveTimeLabel(ksSaved ? XhsPublishTime.label(ks.getSaveTime()) : "");
        form.setSaved(dySaved || ksSaved);
        String platform = savedPlatform == null ? (dySaved ? VideoPlatform.DY : (ksSaved ? VideoPlatform.KS : "")) : savedPlatform;
        form.setPlatform(platform);
        if (VideoPlatform.KS.equals(platform) && ksSaved) {
            form.setAwemeId(form.getKsAwemeId());
            form.setSaveTimeLabel(form.getKsSaveTimeLabel());
        } else if (dySaved) {
            form.setAwemeId(form.getDyAwemeId());
            form.setSaveTimeLabel(form.getDySaveTimeLabel());
        } else {
            form.setAwemeId("");
            form.setSaveTimeLabel("");
        }
        return form;
    }

    private void recordRun(Date now, int inserted, String error) {
        LocalDate today = LocalDate.now(ZONE);
        Date start = Date.from(today.atStartOfDay(ZONE).toInstant());
        Date end = Date.from(today.plusDays(1).atStartOfDay(ZONE).toInstant());
        int count = countOf(
                "SELECT COUNT(*) FROM dy_comment_refresh_log WHERE execute_time >= ? AND execute_time < ?",
                start, end);
        DyCommentRefreshLog row = new DyCommentRefreshLog();
        row.setId(null);
        row.setVersion(0);
        row.setDeleteFlag(false);
        row.setExecuteTime(now);
        row.setDaySeq(count + 1);
        row.setInsertedCount(Math.max(inserted, 0));
        row.setSuccess(StringUtils.isBlank(error));
        row.setErrorMessage(limit(error, 500));
        dyCommentRefreshLogMapper.insert(row);
    }

    private void fillStat(DyCommentRefreshForm form) {
        LocalDate today = LocalDate.now(ZONE);
        Date start = Date.from(today.atStartOfDay(ZONE).toInstant());
        Date end = Date.from(today.plusDays(1).atStartOfDay(ZONE).toInstant());
        int todayCount = countOf(
                "SELECT COUNT(*) FROM dy_comment_refresh_log WHERE execute_time >= ? AND execute_time < ?",
                start, end);
        int total = countOf(
                "SELECT COALESCE(SUM(inserted_count), 0) FROM dy_comment_refresh_log WHERE execute_time >= ? AND execute_time < ?",
                start, end);
        Date last = jdbcTemplate.queryForObject(
                "SELECT MAX(execute_time) FROM dy_comment_refresh_log",
                Date.class);
        form.setTodayCount(todayCount);
        form.setTotalInserted(total);
        form.setLastExecuteLabel(last == null ? "" : XhsPublishTime.label(last));
    }

    private int countOf(String sql, Object... args) {
        Number value = jdbcTemplate.queryForObject(sql, Number.class, args);
        return value == null ? 0 : value.intValue();
    }

    private void appendError(StringBuilder errors, String label, int page, String message) {
        if (errors.length() > 0) {
            errors.append("；");
        }
        errors.append(label).append(" 第 ").append(page).append(" 页：").append(message);
    }

    private String request(DyCommentCurlParser.DyCommentCall call, String url) {
        final HttpURLConnection[] holder = new HttpURLConnection[1];
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws java.io.IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setInstanceFollowRedirects(false);
                holder[0] = connection;
                activeConnection = connection;
                if (refreshCancel) {
                    connection.disconnect();
                }
            }
        };
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(30000);
        RestTemplate restTemplate = new RestTemplate(factory);
        HttpHeaders headers = new HttpHeaders();
        for (Map.Entry<String, String> entry : call.getHeaders().entrySet()) {
            String name = entry.getKey().toLowerCase(Locale.ROOT);
            if ("content-length".equals(name) || "accept-encoding".equals(name)
                    || "host".equals(name) || "connection".equals(name)) {
                continue;
            }
            headers.add(entry.getKey(), entry.getValue());
        }
        HttpEntity<byte[]> entity = new HttpEntity<byte[]>(null, headers);
        byte[] bytes;
        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(URI.create(url), HttpMethod.GET, entity, byte[].class);
            bytes = response.getBody();
        } catch (RestClientResponseException ex) {
            if (refreshCancel) {
                return null;
            }
            bytes = ex.getResponseBodyAsByteArray();
        } catch (RestClientException ex) {
            if (refreshCancel) {
                return null;
            }
            throw new IllegalArgumentException("评论接口请求失败");
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("评论地址无法请求");
        } finally {
            if (holder[0] != null && activeConnection == holder[0]) {
                activeConnection = null;
            }
        }
        if (bytes == null || bytes.length == 0) {
            if (refreshCancel) {
                return null;
            }
            throw new IllegalArgumentException("接口没有返回内容");
        }
        if (bytes.length > MAX_RESPONSE_BYTES) {
            throw new IllegalArgumentException("接口返回内容过长");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private String requestPost(String url, Map<String, String> sourceHeaders, String form) {
        final HttpURLConnection[] holder = new HttpURLConnection[1];
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws java.io.IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setInstanceFollowRedirects(false);
                holder[0] = connection;
                activeConnection = connection;
                if (refreshCancel) {
                    connection.disconnect();
                }
            }
        };
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(30000);
        RestTemplate restTemplate = new RestTemplate(factory);
        HttpHeaders headers = new HttpHeaders();
        for (Map.Entry<String, String> entry : sourceHeaders.entrySet()) {
            String name = entry.getKey().toLowerCase(Locale.ROOT);
            if ("content-length".equals(name) || "accept-encoding".equals(name)
                    || "host".equals(name) || "connection".equals(name)) {
                continue;
            }
            headers.add(entry.getKey(), entry.getValue());
        }
        byte[] payload = form.getBytes(StandardCharsets.UTF_8);
        HttpEntity<byte[]> entity = new HttpEntity<byte[]>(payload, headers);
        byte[] bytes;
        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(URI.create(url), HttpMethod.POST, entity, byte[].class);
            bytes = response.getBody();
        } catch (RestClientResponseException ex) {
            if (refreshCancel) {
                return null;
            }
            bytes = ex.getResponseBodyAsByteArray();
        } catch (RestClientException ex) {
            if (refreshCancel) {
                return null;
            }
            throw new IllegalArgumentException("评论接口请求失败");
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("评论地址无法请求");
        } finally {
            if (holder[0] != null && activeConnection == holder[0]) {
                activeConnection = null;
            }
        }
        if (bytes == null || bytes.length == 0) {
            if (refreshCancel) {
                return null;
            }
            throw new IllegalArgumentException("接口没有返回内容");
        }
        if (bytes.length > MAX_RESPONSE_BYTES) {
            throw new IllegalArgumentException("接口返回内容过长");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        String text = value.trim();
        return text.length() <= max ? text : text.substring(0, max);
    }
}
