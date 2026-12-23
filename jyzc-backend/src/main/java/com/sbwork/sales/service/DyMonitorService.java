package com.sbwork.sales.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sbwork.base.service.BaseService;
import com.sbwork.sales.convert.DyMonitorConvert;
import com.sbwork.sales.entity.DyMonitor;
import com.sbwork.sales.entity.DyVideo;
import com.sbwork.sales.form.DyCollectionImportForm;
import com.sbwork.sales.form.DyMonitorBatchForm;
import com.sbwork.sales.form.DyMonitorForm;
import com.sbwork.sales.persistence.DyMonitorMapper;
import com.sbwork.sales.persistence.DyVideoMapper;
import com.sbwork.sales.searchForm.DyMonitorSearchForm;
import com.sbwork.sales.support.DyCollectionBody;
import com.sbwork.sales.support.DyCollectionCurlParser;
import com.sbwork.sales.support.KsCollectionBody;
import com.sbwork.sales.support.KsCollectionCurlParser;
import com.sbwork.sales.support.VideoPlatform;
import org.apache.commons.lang.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 监控池只记录要拉评论的视频。移出池子时，这条视频已入库的评论从库里删掉。
 */
@Service
public class DyMonitorService implements BaseService<DyMonitorSearchForm, DyMonitorForm> {

    private static final int MAX_PAGES = 500;
    private static final int MAX_RESPONSE_BYTES = 8 * 1024 * 1024;
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    @Resource
    private DyMonitorMapper dyMonitorMapper;

    @Resource
    private DyVideoMapper dyVideoMapper;

    @Resource
    private DyMonitorConvert dyMonitorConvert;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    public List<DyMonitorForm> listPageBySearchForm(DyMonitorSearchForm searchForm) {
        if (searchForm.getDeleteFlag() == null) {
            searchForm.setDeleteFlag(false);
        }
        List<DyMonitor> rows = dyMonitorMapper.getBySearchForm(searchForm);
        List<DyMonitorForm> forms = dyMonitorConvert.convertToFormList(rows);
        fillRecent3DayCounts(rows, forms);
        return forms;
    }

    @Override
    public DyMonitorForm commit(DyMonitorForm form) {
        throw new IllegalArgumentException("监控池通过加入保存");
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void add(String sourceId) {
        if (!addOne(sourceId)) {
            throw new IllegalArgumentException("已在监控池");
        }
    }

    /**
     * 把多条已入库视频加入监控池。已在池里的跳过，其余照常加入。
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public DyMonitorBatchForm addBatch(String... sourceIds) {
        if (sourceIds == null || sourceIds.length == 0) {
            throw new IllegalArgumentException("请选择要加入的视频");
        }
        Set<String> unique = new LinkedHashSet<String>();
        for (String sourceId : sourceIds) {
            if (StringUtils.isNotBlank(sourceId)) {
                unique.add(sourceId.trim());
            }
        }
        if (unique.isEmpty()) {
            throw new IllegalArgumentException("请选择要加入的视频");
        }
        int inserted = 0;
        int skipped = 0;
        for (String sourceId : unique) {
            if (addOne(sourceId)) {
                inserted++;
            } else {
                skipped++;
            }
        }
        DyMonitorBatchForm form = new DyMonitorBatchForm();
        form.setInserted(inserted);
        form.setSkipped(skipped);
        return form;
    }

    /**
     * 加入监控池。已在池里返回 false。视频不存在或没有抖音视频 id 时抛错。
     */
    private boolean addOne(String sourceId) {
        if (StringUtils.isBlank(sourceId)) {
            throw new IllegalArgumentException("请选择要加入的视频");
        }
        DyVideo video = dyVideoMapper.getByKeyId(sourceId.trim());
        if (video == null || Boolean.TRUE.equals(video.getDeleteFlag())) {
            throw new IllegalArgumentException("视频不存在");
        }
        if (StringUtils.isBlank(video.getVideoId())) {
            throw new IllegalArgumentException("这条视频没有抖音视频id");
        }
        String videoId = video.getVideoId().trim();
        Date now = new Date();
        List<String> ids = jdbcTemplate.queryForList(
                "SELECT id FROM dy_monitor WHERE video_id = ? AND IFNULL(NULLIF(platform, ''), 'dy') = ? LIMIT 1",
                String.class, videoId, VideoPlatform.DY);
        if (ids != null && !ids.isEmpty()) {
            DyMonitor row = dyMonitorMapper.getByKeyId(ids.get(0));
            if (row == null) {
                throw new IllegalArgumentException("监控记录不存在");
            }
            if (!Boolean.TRUE.equals(row.getDeleteFlag())) {
                return false;
            }
            row.setDeleteFlag(false);
            row.setDeleteTime(null);
            fill(row, video, now);
            dyMonitorMapper.update(row);
            return true;
        }
        DyMonitor row = new DyMonitor();
        row.setId(null);
        row.setVersion(0);
        row.setDeleteFlag(false);
        row.setVideoId(limit(videoId, 64));
        row.setPlatform(VideoPlatform.DY);
        fill(row, video, now);
        dyMonitorMapper.insert(row);
        return true;
    }

    /**
     * 按收藏列表 curl 把视频写入监控池。已在池里的跳过。curl 不入库。
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public DyCollectionImportForm importCollection(String curl) {
        if (VideoPlatform.KS.equals(VideoPlatform.collectionCurlPlatform(curl))) {
            return importKsCollection(curl);
        }
        DyCollectionCurlParser.DyCollectionCall call = DyCollectionCurlParser.parse(curl);
        Date now = new Date();
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        String error = null;
        long cursor = call.getCursor();
        Set<String> seen = new HashSet<String>();
        for (int page = 1; page <= MAX_PAGES; page++) {
            String form = DyCollectionCurlParser.replaceCursor(call.getBody(), cursor);
            String body;
            try {
                body = request(call, form);
            } catch (IllegalArgumentException ex) {
                error = page == 1 ? ex.getMessage() : "第 " + page + " 页：" + ex.getMessage();
                break;
            }
            DyCollectionBody.Result result = DyCollectionBody.read(body, cursor);
            if (result.getError() != null) {
                error = page == 1 ? result.getError() : "第 " + page + " 页：" + result.getError();
                break;
            }
            if (onlySeen(result.getVideos(), seen)) {
                break;
            }
            int[] counts = saveFavorites(result.getVideos(), now);
            fetched += counts[0];
            inserted += counts[1];
            skipped += counts[2];
            if (!result.isHasMore()) {
                break;
            }
            long next = result.getNextCursor();
            if (next == cursor) {
                break;
            }
            cursor = next;
            if (page == MAX_PAGES) {
                error = "收藏还有更多，这一次只导入了前 " + MAX_PAGES + " 页";
            }
        }
        if (fetched == 0 && error != null) {
            throw new IllegalArgumentException(error);
        }
        DyCollectionImportForm form = new DyCollectionImportForm();
        form.setFetched(fetched);
        form.setInserted(inserted);
        form.setSkipped(skipped);
        form.setError(error);
        return form;
    }

    private DyCollectionImportForm importKsCollection(String curl) {
        KsCollectionCurlParser.KsCollectionCall call = KsCollectionCurlParser.parse(curl);
        Date now = new Date();
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        String error = null;
        String cursor = call.getCursor();
        Set<String> seen = new HashSet<String>();
        for (int page = 1; page <= MAX_PAGES; page++) {
            String form = KsCollectionCurlParser.replaceCursor(call.getBody(), cursor);
            String body;
            try {
                body = request(call.getUrl(), call.getHeaders(), form);
            } catch (IllegalArgumentException ex) {
                error = page == 1 ? ex.getMessage() : "第 " + page + " 页：" + ex.getMessage();
                break;
            }
            KsCollectionBody.Result result = KsCollectionBody.read(body, cursor);
            if (result.getError() != null) {
                error = page == 1 ? result.getError() : "第 " + page + " 页：" + result.getError();
                break;
            }
            if (onlySeenKs(result.getVideos(), seen)) {
                break;
            }
            int[] counts = saveKsFavorites(result.getVideos(), now);
            fetched += counts[0];
            inserted += counts[1];
            skipped += counts[2];
            if (!result.isHasMore()) {
                break;
            }
            String next = result.getNextCursor();
            if (next == null || next.equals(cursor)) {
                break;
            }
            cursor = next;
            if (page == MAX_PAGES) {
                error = "收藏还有更多，这一次只导入了前 " + MAX_PAGES + " 页";
            }
        }
        if (fetched == 0 && error != null) {
            throw new IllegalArgumentException(error);
        }
        DyCollectionImportForm form = new DyCollectionImportForm();
        form.setFetched(fetched);
        form.setInserted(inserted);
        form.setSkipped(skipped);
        form.setError(error);
        return form;
    }

    /**
     * 移出监控池，并按平台和视频 id 删掉已入库的评论。
     */
    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void remove(String... ids) {
        if (ids == null || ids.length == 0) {
            throw new IllegalArgumentException("请选择要移出的视频");
        }
        for (String id : ids) {
            if (StringUtils.isBlank(id)) {
                throw new IllegalArgumentException("请选择要移出的视频");
            }
            DyMonitor row = dyMonitorMapper.getByKeyId(id.trim());
            if (row == null || Boolean.TRUE.equals(row.getDeleteFlag())) {
                continue;
            }
            if (StringUtils.isNotBlank(row.getVideoId())) {
                jdbcTemplate.update(
                        "DELETE FROM dy_comment WHERE video_id = ? AND IFNULL(NULLIF(platform, ''), 'dy') = ?",
                        row.getVideoId().trim(), VideoPlatform.normalize(row.getPlatform()));
            }
            row.setDeleteFlag(true);
            row.setDeleteTime(new Date());
            dyMonitorMapper.update(row);
        }
    }

    private void fill(DyMonitor row, DyVideo video, Date now) {
        row.setSourceId(video.getId());
        row.setPlatform(VideoPlatform.DY);
        row.setTitle(limit(video.getTitle(), 500));
        row.setVideoUrl(limit(video.getVideoUrl(), 800));
        row.setPublisherName(limit(video.getPublisherName(), 100));
        row.setAddedTime(now);
        row.setNewCommentCount(0);
    }

    /**
     * 这一页的视频 id 上一页都见过时，说明游标没有往前走，停止翻页。
     */
    private boolean onlySeen(List<JsonNode> videos, Set<String> seen) {
        if (videos == null || videos.isEmpty()) {
            return true;
        }
        boolean fresh = false;
        for (JsonNode aweme : videos) {
            String videoId = aweme.path("aweme_id").asText("").trim();
            if (!videoId.isEmpty() && seen.add(videoId)) {
                fresh = true;
            }
        }
        return !fresh;
    }

    private int[] saveFavorites(List<JsonNode> videos, Date now) {
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        if (videos == null || videos.isEmpty()) {
            return new int[]{0, 0, 0};
        }
        for (JsonNode aweme : videos) {
            String videoId = aweme.path("aweme_id").asText("").trim();
            if (videoId.isEmpty()) {
                continue;
            }
            fetched++;
            if (rememberFavorite(VideoPlatform.DY, videoId, titleOf(aweme), publisherOf(aweme), now)) {
                inserted++;
            } else {
                skipped++;
            }
        }
        return new int[]{fetched, inserted, skipped};
    }

    private boolean onlySeenKs(List<JsonNode> videos, Set<String> seen) {
        if (videos == null || videos.isEmpty()) {
            return true;
        }
        boolean fresh = false;
        for (JsonNode item : videos) {
            String videoId = KsCollectionBody.videoId(item);
            if (!videoId.isEmpty() && seen.add(videoId)) {
                fresh = true;
            }
        }
        return !fresh;
    }

    private int[] saveKsFavorites(List<JsonNode> videos, Date now) {
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        if (videos == null || videos.isEmpty()) {
            return new int[]{0, 0, 0};
        }
        for (JsonNode item : videos) {
            String videoId = KsCollectionBody.videoId(item);
            if (videoId.isEmpty()) {
                continue;
            }
            fetched++;
            if (rememberFavorite(VideoPlatform.KS, videoId, KsCollectionBody.titleOf(item), KsCollectionBody.publisherOf(item), now)) {
                inserted++;
            } else {
                skipped++;
            }
        }
        return new int[]{fetched, inserted, skipped};
    }

    /**
     * 已在监控池返回 false。曾经移出的记录重新放回池子，算新加入。
     */
    private boolean rememberFavorite(String platform, String videoId, String title, String publisher, Date now) {
        String id = limit(videoId, 64);
        String code = VideoPlatform.normalize(platform);
        List<String> ids = jdbcTemplate.queryForList(
                "SELECT id FROM dy_monitor WHERE video_id = ? AND IFNULL(NULLIF(platform, ''), 'dy') = ? LIMIT 1",
                String.class, id, code);
        if (ids != null && !ids.isEmpty()) {
            DyMonitor row = dyMonitorMapper.getByKeyId(ids.get(0));
            if (row == null || !Boolean.TRUE.equals(row.getDeleteFlag())) {
                return false;
            }
            row.setDeleteFlag(false);
            row.setDeleteTime(null);
            applyFavorite(row, code, id, title, publisher, now);
            dyMonitorMapper.update(row);
            return true;
        }
        DyMonitor row = new DyMonitor();
        row.setId(null);
        row.setVersion(0);
        row.setDeleteFlag(false);
        row.setVideoId(id);
        row.setSourceId("");
        applyFavorite(row, code, id, title, publisher, now);
        dyMonitorMapper.insert(row);
        return true;
    }

    private void applyFavorite(DyMonitor row, String platform, String videoId, String title, String publisher, Date now) {
        String shown = title.isEmpty() ? videoId : title;
        row.setPlatform(platform);
        row.setTitle(limit(shown, 500));
        row.setVideoUrl(limit(videoUrl(platform, videoId), 800));
        row.setPublisherName(limit(publisher, 100));
        row.setAddedTime(now);
        row.setNewCommentCount(0);
    }

    private String videoUrl(String platform, String videoId) {
        if (VideoPlatform.KS.equals(platform)) {
            return "https://www.kuaishou.com/short-video/" + videoId;
        }
        return "https://www.douyin.com/video/" + videoId;
    }

    private String titleOf(JsonNode aweme) {
        return firstText(aweme.path("desc"), aweme.path("share_info").path("share_title"), aweme.path("preview_title"));
    }

    private String publisherOf(JsonNode aweme) {
        JsonNode author = aweme.path("author");
        return firstText(author.path("nickname"), author.path("nick_name"));
    }

    private String firstText(JsonNode... nodes) {
        for (JsonNode node : nodes) {
            if (node != null && node.isTextual()) {
                String text = node.asText("").trim();
                if (!text.isEmpty()) {
                    return text;
                }
            }
        }
        return "";
    }

    private String request(DyCollectionCurlParser.DyCollectionCall call, String form) {
        return request(call.getUrl(), call.getHeaders(), form);
    }

    private String request(String url, Map<String, String> sourceHeaders, String form) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws java.io.IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setInstanceFollowRedirects(false);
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
            ResponseEntity<byte[]> response = restTemplate.exchange(
                    URI.create(url), HttpMethod.POST, entity, byte[].class);
            bytes = response.getBody();
        } catch (RestClientResponseException ex) {
            bytes = ex.getResponseBodyAsByteArray();
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("收藏地址无法请求");
        }
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("接口没有返回内容");
        }
        if (bytes.length > MAX_RESPONSE_BYTES) {
            throw new IllegalArgumentException("接口返回内容过长");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * 近3天评论数不入库。按评论时间统计北京时间的今天、昨天、前天，只算库里还在的评论。
     */
    private void fillRecent3DayCounts(List<DyMonitor> rows, List<DyMonitorForm> forms) {
        if (forms == null || forms.isEmpty()) {
            return;
        }
        for (DyMonitorForm form : forms) {
            if (form.getNewCommentCount() == null) {
                form.setNewCommentCount(0);
            }
            form.setRecent3DayCommentCount(0);
        }
        List<String> videoIds = new ArrayList<String>();
        if (rows != null) {
            for (DyMonitor row : rows) {
                if (row != null && StringUtils.isNotBlank(row.getVideoId())) {
                    videoIds.add(row.getVideoId().trim());
                }
            }
        }
        if (videoIds.isEmpty()) {
            return;
        }
        Date start = Date.from(LocalDate.now(ZONE).minusDays(2).atStartOfDay(ZONE).toInstant());
        StringBuilder sql = new StringBuilder(
                "SELECT IFNULL(NULLIF(platform, ''), 'dy'), video_id, COUNT(*) FROM dy_comment WHERE delete_flag = 'N' AND comment_time >= ? AND video_id IN (");
        List<Object> args = new ArrayList<Object>();
        args.add(start);
        for (int i = 0; i < videoIds.size(); i++) {
            if (i > 0) {
                sql.append(',');
            }
            sql.append('?');
            args.add(videoIds.get(i));
        }
        sql.append(") GROUP BY IFNULL(NULLIF(platform, ''), 'dy'), video_id");
        Map<String, Integer> counts = new HashMap<String, Integer>();
        jdbcTemplate.query(sql.toString(), args.toArray(), rs -> {
            String platform = rs.getString(1);
            String videoId = rs.getString(2);
            if (StringUtils.isNotBlank(videoId)) {
                counts.put(VideoPlatform.normalize(platform) + "\t" + videoId.trim(), rs.getInt(3));
            }
        });
        for (int i = 0; i < forms.size(); i++) {
            DyMonitorForm form = forms.get(i);
            DyMonitor row = rows != null && i < rows.size() ? rows.get(i) : null;
            if (form == null || StringUtils.isBlank(form.getVideoId())) {
                continue;
            }
            String platform = row == null ? form.getPlatform() : row.getPlatform();
            Integer count = counts.get(VideoPlatform.normalize(platform) + "\t" + form.getVideoId().trim());
            form.setRecent3DayCommentCount(count == null ? 0 : count);
        }
    }

    private String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        String text = value.trim();
        return text.length() <= max ? text : text.substring(0, max);
    }
}
