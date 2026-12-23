package com.sbwork.sales.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.sbwork.base.service.BaseService;
import com.sbwork.sales.convert.DyVideoConvert;
import com.sbwork.sales.entity.DyVideo;
import com.sbwork.sales.form.DyVideoForm;
import com.sbwork.sales.form.DyVideoImportForm;
import com.sbwork.sales.persistence.DyVideoMapper;
import com.sbwork.sales.searchForm.DyVideoSearchForm;
import com.sbwork.sales.support.DyCurlParser;
import com.sbwork.sales.support.DySearchStream;
import com.sbwork.sales.support.XhsPublishTime;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 用用户粘贴的 curl 请求抖音综合搜索，并把视频按发布时间入库。
 */
@Service
public class DyVideoService implements BaseService<DyVideoSearchForm, DyVideoForm> {

    public static final String STATUS_UNCONTACTED = "未联系";
    private static final String[] STATUSES = {"未联系", "联系中", "已联系", "已加微信", "已到访", "已成交", "已失效"};
    /** 标题里出现这些字就不入库。后续字眼加在这里。 */
    private static final String[] SELL_TITLE_WORDS = {"车", "盲盒", "手环", "家电", "显卡", "闲置"};

    private static final int MAX_RESPONSE_BYTES = 8 * 1024 * 1024;
    private static final int MAX_PAGES = 5;
    private static final String DICT_SQL = "SELECT c.name FROM sys_code c "
            + "INNER JOIN sys_code_module m ON c.module_id = m.id "
            + "WHERE m.code = 'KEYWORD_MANAGEMENT' AND c.active = 'Y' AND m.active = 'Y' "
            + "ORDER BY c.sort_no, c.name";
    private static final String BLACKLIST_SQL = "SELECT c.name FROM sys_code c "
            + "INNER JOIN sys_code_module m ON c.module_id = m.id "
            + "WHERE m.code = 'DY_BLACKLIST' AND c.active = 'Y' AND m.active = 'Y' "
            + "ORDER BY c.sort_no, c.name";

    @Resource
    private DyVideoMapper dyVideoMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private DyVideoConvert dyVideoConvert;

    @Override
    public List<DyVideoForm> listPageBySearchForm(DyVideoSearchForm searchForm) {
        if (searchForm.getDeleteFlag() == null) {
            searchForm.setDeleteFlag(false);
        }
        return dyVideoConvert.convertToFormList(dyVideoMapper.getBySearchForm(searchForm));
    }

    @Override
    public DyVideoForm commit(DyVideoForm form) {
        throw new IllegalArgumentException("抖音视频通过导入保存");
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void changeStatus(String id, String status) {
        if (StringUtils.isBlank(id)) {
            throw new IllegalArgumentException("请选择要变更的视频");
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
            throw new IllegalArgumentException("状态只能是未联系、联系中、已联系、已加微信、已到访、已成交、已失效");
        }
        DyVideo row = dyVideoMapper.getByKeyId(id.trim());
        if (row == null || Boolean.TRUE.equals(row.getDeleteFlag())) {
            throw new IllegalArgumentException("视频不存在");
        }
        row.setStatus(next);
        dyVideoMapper.update(row);
    }

    /**
     * 逻辑删除。行还在库里，只是列表不再显示，下次导入也不会把它重新插回来。
     */
    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void remove(String... ids) {
        if (ids == null || ids.length == 0) {
            throw new IllegalArgumentException("请选择要移除的视频");
        }
        for (String id : ids) {
            if (StringUtils.isBlank(id)) {
                throw new IllegalArgumentException("请选择要移除的视频");
            }
            DyVideo row = dyVideoMapper.getByKeyId(id.trim());
            if (row == null || Boolean.TRUE.equals(row.getDeleteFlag())) {
                continue;
            }
            row.setDeleteFlag(true);
            row.setDeleteTime(new Date());
            dyVideoMapper.update(row);
        }
    }

    private boolean shouldDrop(DyVideo row) {
        return dropByTitleWords(row);
    }

    private boolean dropByTitleWords(DyVideo row) {
        String title = row.getTitle() == null ? "" : row.getTitle();
        for (String word : SELL_TITLE_WORDS) {
            if (title.contains(word)) {
                return true;
            }
        }
        return false;
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public DyVideoImportForm importCurl(String curl, String sampleKeyword) {
        String sample = sampleKeyword == null ? "" : sampleKeyword.trim();
        if (sample.isEmpty()) {
            throw new IllegalArgumentException("请粘贴一个关键字，用来决定按几个字去请求");
        }
        int length = sample.length();
        List<String> words = dictionaryWords(length);
        if (words.isEmpty()) {
            throw new IllegalArgumentException("关键字管理里没有 " + length + " 个字的词");
        }
        DyCurlParser.DyCurlCall call = DyCurlParser.parse(curl);
        checkKeywordLength(call.getKeyword(), length);

        Map<String, DyVideo> savedVideos = loadVideos();
        List<String> blacklist = blacklistNames();
        Date now = new Date();
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        int filtered = 0;
        int lastPage = 1;
        int startOffset = call.getOffset();
        int count = call.getCount();
        StringBuilder errors = new StringBuilder();
        for (String word : words) {
            int offset = startOffset;
            String searchId = null;
            for (int page = 1; page <= MAX_PAGES; page++) {
                lastPage = page;
                DyCurlParser.updateReferer(call.getHeaders(), word);
                String url = DyCurlParser.replaceQuery(call.getUrl(), word, offset, searchId);
                String body;
                try {
                    body = request(call, url);
                } catch (IllegalArgumentException ex) {
                    appendError(errors, word, page, ex.getMessage());
                    break;
                }
                DySearchStream.Page result = DySearchStream.read(body, offset, count);
                if (result.getError() != null) {
                    appendError(errors, word, page, result.getError());
                    break;
                }
                int[] counts = saveItems(result.getVideos(), word, savedVideos, blacklist, now);
                fetched += counts[0];
                inserted += counts[1];
                skipped += counts[2];
                filtered += counts[3];
                if (!result.isHasMore()) {
                    break;
                }
                int nextOffset = result.getNextOffset();
                if (nextOffset <= offset) {
                    break;
                }
                offset = nextOffset;
                if (StringUtils.isNotBlank(result.getSearchId())) {
                    searchId = result.getSearchId();
                }
            }
        }
        DyVideoImportForm form = new DyVideoImportForm();
        form.setKeyword(sample);
        form.setKeywords(StringUtils.join(words, "、"));
        form.setPage(lastPage);
        form.setFetched(fetched);
        form.setInserted(inserted);
        form.setSkipped(skipped);
        form.setFiltered(filtered);
        if (errors.length() > 0) {
            form.setError(errors.toString());
        }
        return form;
    }

    private List<String> dictionaryWords(int length) {
        List<String> names = jdbcTemplate.queryForList(DICT_SQL, String.class);
        List<String> matched = new ArrayList<String>();
        Set<String> seen = new HashSet<String>();
        if (names == null) {
            return matched;
        }
        for (String name : names) {
            if (name == null) {
                continue;
            }
            String word = name.trim();
            if (word.length() == length && seen.add(word)) {
                matched.add(word);
            }
        }
        return matched;
    }

    private List<String> blacklistNames() {
        List<String> names = jdbcTemplate.queryForList(BLACKLIST_SQL, String.class);
        List<String> matched = new ArrayList<String>();
        Set<String> seen = new HashSet<String>();
        if (names == null) {
            return matched;
        }
        for (String name : names) {
            if (name == null) {
                continue;
            }
            String word = name.trim();
            if (!word.isEmpty() && seen.add(word)) {
                matched.add(word);
            }
        }
        return matched;
    }

    private boolean blacklisted(String publisherName, List<String> blacklist) {
        if (publisherName == null || publisherName.isEmpty() || blacklist == null || blacklist.isEmpty()) {
            return false;
        }
        for (String word : blacklist) {
            if (publisherName.contains(word)) {
                return true;
            }
        }
        return false;
    }

    private void checkKeywordLength(String raw, int length) {
        String compact = raw == null ? "" : raw.trim();
        int actual = compact.isEmpty() ? (raw == null ? 0 : raw.length()) : compact.length();
        if (actual != length) {
            throw new IllegalArgumentException("粘贴的关键字是 " + length + " 个字，curl 里的关键词是 "
                    + actual + " 个字，两边对不上");
        }
    }

    private int[] saveItems(List<JsonNode> videos, String keyword, Map<String, DyVideo> savedVideos,
                             List<String> blacklist, Date now) {
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        int filtered = 0;
        if (videos == null || videos.isEmpty()) {
            return new int[]{0, 0, 0, 0};
        }
        for (JsonNode aweme : videos) {
            String videoId = aweme.path("aweme_id").asText("").trim();
            if (videoId.isEmpty()) {
                continue;
            }
            String rawName = publisherName(aweme);
            if (blacklisted(rawName, blacklist)) {
                continue;
            }
            fetched++;
            String url = limit(buildVideoUrl(videoId), 800);
            String name = limit(rawName, 100);
            String location = limit(publisherLocation(aweme), 50);
            DyVideo saved = savedVideos.get(videoId);
            if (saved != null) {
                skipped++;
                if (!Boolean.TRUE.equals(saved.getDeleteFlag())) {
                    boolean changed = false;
                    if (!url.isEmpty() && !url.equals(saved.getVideoUrl())) {
                        saved.setVideoUrl(url);
                        changed = true;
                    }
                    if (!name.isEmpty() && !name.equals(saved.getPublisherName())) {
                        saved.setPublisherName(name);
                        changed = true;
                    }
                    if (!location.isEmpty() && !location.equals(saved.getPublisherLocation())) {
                        saved.setPublisherLocation(location);
                        changed = true;
                    }
                    if (changed) {
                        dyVideoMapper.update(saved);
                    }
                }
                continue;
            }
            DyVideo row = new DyVideo();
            row.setId(null);
            row.setVersion(0);
            row.setDeleteFlag(false);
            row.setVideoId(limit(videoId, 64));
            row.setTitle(limit(titleOf(aweme), 500));
            Date publishTime = publishTime(aweme);
            row.setPublishTime(publishTime);
            row.setPublishTimeText(limit(XhsPublishTime.label(publishTime), 50));
            row.setKeyword(limit(keyword, 100));
            row.setPublisherName(name);
            row.setPublisherLocation(location);
            row.setVideoUrl(url);
            row.setStatus(STATUS_UNCONTACTED);
            row.setFetchTime(now);
            if (shouldDrop(row)) {
                filtered++;
                continue;
            }
            dyVideoMapper.insert(row);
            savedVideos.put(videoId, row);
            inserted++;
        }
        return new int[]{fetched, inserted, skipped, filtered};
    }

    private String titleOf(JsonNode aweme) {
        return firstText(aweme.path("desc"), aweme.path("share_info").path("share_title"), aweme.path("preview_title"));
    }

    private String publisherName(JsonNode aweme) {
        JsonNode author = aweme.path("author");
        return firstText(author.path("nickname"), author.path("nick_name"));
    }

    private String publisherLocation(JsonNode aweme) {
        JsonNode author = aweme.path("author");
        return normalizeIpLocation(firstText(
                aweme.path("ip_label"),
                aweme.path("ip_attribution"),
                aweme.path("ip_location"),
                author.path("ip_location"),
                author.path("ip_label"),
                author.path("ip_attribution")));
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

    private Date publishTime(JsonNode aweme) {
        JsonNode node = aweme.path("create_time");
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

    private String buildVideoUrl(String videoId) {
        return "https://www.douyin.com/video/" + videoId;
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

    private void appendError(StringBuilder errors, String word, int page, String message) {
        if (errors.length() > 0) {
            errors.append("；");
        }
        errors.append(word).append(" 第 ").append(page).append(" 页：").append(message);
    }

    private String request(DyCurlParser.DyCurlCall call, String url) {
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
            bytes = ex.getResponseBodyAsByteArray();
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("搜索地址无法请求");
        }
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("接口没有返回内容");
        }
        if (bytes.length > MAX_RESPONSE_BYTES) {
            throw new IllegalArgumentException("接口返回内容过长");
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private Map<String, DyVideo> loadVideos() {
        DyVideoSearchForm searchForm = new DyVideoSearchForm();
        searchForm.setSearchAll(true);
        List<DyVideo> rows = dyVideoMapper.getBySearchForm(searchForm);
        Map<String, DyVideo> videos = new HashMap<String, DyVideo>();
        if (rows == null) {
            return videos;
        }
        for (DyVideo row : rows) {
            if (StringUtils.isNotBlank(row.getVideoId())) {
                videos.put(row.getVideoId(), row);
            }
        }
        return videos;
    }

    private String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        String text = value.trim();
        return text.length() <= max ? text : text.substring(0, max);
    }
}
