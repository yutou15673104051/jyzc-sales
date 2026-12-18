package com.sbwork.sales.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sbwork.base.service.BaseService;
import com.sbwork.sales.convert.XhsNoteConvert;
import com.sbwork.sales.entity.XhsNote;
import com.sbwork.sales.form.XhsNoteForm;
import com.sbwork.sales.form.XhsNoteImportForm;
import com.sbwork.sales.persistence.XhsNoteMapper;
import com.sbwork.sales.searchForm.XhsNoteSearchForm;
import com.sbwork.sales.support.XhsCurlParser;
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
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 用用户粘贴的 curl 请求小红书搜索，并把笔记按发布时间入库。
 */
@Service
public class XhsNoteService implements BaseService<XhsNoteSearchForm, XhsNoteForm> {

    public static final String STATUS_UNCONTACTED = "未联系";
    private static final String[] STATUSES = {"未联系", "联系中", "已联系", "已加微信", "已到访", "已成交", "已失效"};
    /** 标题里出现这些字就不入库。后续字眼加在这里。 */
    private static final String[] SELL_TITLE_WORDS = {"车", "盲盒", "手环", "家电", "显卡", "闲置"};

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int MAX_RESPONSE_BYTES = 5 * 1024 * 1024;
    private static final int MAX_PAGES = 5;
    private static final String DICT_SQL = "SELECT c.name FROM sys_code c "
            + "INNER JOIN sys_code_module m ON c.module_id = m.id "
            + "WHERE m.code = 'KEYWORD_MANAGEMENT' AND c.active = 'Y' AND m.active = 'Y' "
            + "ORDER BY c.sort_no, c.name";
    private static final String BLACKLIST_SQL = "SELECT c.name FROM sys_code c "
            + "INNER JOIN sys_code_module m ON c.module_id = m.id "
            + "WHERE m.code = 'XHS_BLACKLIST' AND c.active = 'Y' AND m.active = 'Y' "
            + "ORDER BY c.sort_no, c.name";

    @Resource
    private XhsNoteMapper xhsNoteMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Resource
    private XhsNoteConvert xhsNoteConvert;

    @Override
    public List<XhsNoteForm> listPageBySearchForm(XhsNoteSearchForm searchForm) {
        if (searchForm.getDeleteFlag() == null) {
            searchForm.setDeleteFlag(false);
        }
        return xhsNoteConvert.convertToFormList(xhsNoteMapper.getBySearchForm(searchForm));
    }

    @Override
    public XhsNoteForm commit(XhsNoteForm form) {
        throw new IllegalArgumentException("小红书笔记通过导入保存");
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void changeStatus(String id, String status) {
        if (StringUtils.isBlank(id)) {
            throw new IllegalArgumentException("请选择要变更的笔记");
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
        XhsNote row = xhsNoteMapper.getByKeyId(id.trim());
        if (row == null || Boolean.TRUE.equals(row.getDeleteFlag())) {
            throw new IllegalArgumentException("笔记不存在");
        }
        row.setStatus(next);
        xhsNoteMapper.update(row);
    }

    /**
     * 逻辑删除。行还在库里，只是列表不再显示，下次导入也不会把它重新插回来。
     */
    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void remove(String... ids) {
        if (ids == null || ids.length == 0) {
            throw new IllegalArgumentException("请选择要移除的笔记");
        }
        for (String id : ids) {
            if (StringUtils.isBlank(id)) {
                throw new IllegalArgumentException("请选择要移除的笔记");
            }
            XhsNote row = xhsNoteMapper.getByKeyId(id.trim());
            if (row == null || Boolean.TRUE.equals(row.getDeleteFlag())) {
                continue;
            }
            row.setDeleteFlag(true);
            row.setDeleteTime(new Date());
            xhsNoteMapper.update(row);
        }
    }

    /**
     * 命中任一条就不入库。新规则加在这里。
     */
    private boolean shouldDrop(XhsNote row) {
        return dropByTitleWords(row);
    }

    private boolean dropByTitleWords(XhsNote row) {
        String title = row.getTitle() == null ? "" : row.getTitle();
        for (String word : SELL_TITLE_WORDS) {
            if (title.contains(word)) {
                return true;
            }
        }
        return false;
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public XhsNoteImportForm importCurl(String curl, String sampleKeyword) {
        String sample = sampleKeyword == null ? "" : sampleKeyword.trim();
        if (sample.isEmpty()) {
            throw new IllegalArgumentException("请粘贴一个关键字，用来决定按几个字去请求");
        }
        int length = sample.length();
        List<String> words = dictionaryWords(length);
        if (words.isEmpty()) {
            throw new IllegalArgumentException("关键字管理里没有 " + length + " 个字的词");
        }
        XhsCurlParser.XhsCurlCall call = XhsCurlParser.parse(curl);
        ObjectNode payload = readPayload(call);
        checkKeywordLength(payload.path("keyword").asText(""), length);
        restoreFilterSpaces(payload);

        Map<String, XhsNote> savedNotes = loadNotes();
        List<String> blacklist = blacklistNames();
        Date now = new Date();
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        int filtered = 0;
        int lastPage = 1;
        StringBuilder errors = new StringBuilder();
        for (String word : words) {
            payload.put("keyword", word);
            for (int page = 1; page <= MAX_PAGES; page++) {
                payload.put("page", page);
                lastPage = page;
                JsonNode root;
                try {
                    root = request(call, payload);
                } catch (IllegalArgumentException ex) {
                    appendError(errors, word, page, ex.getMessage());
                    break;
                }
                int code = root.path("code").asInt(-1);
                boolean success = root.path("success").asBoolean(false);
                if (code != 0 || !success) {
                    String msg = root.path("msg").asText("");
                    appendError(errors, word, page, StringUtils.isBlank(msg)
                            ? "接口没有返回笔记，签名或登录态可能已经失效，请重新复制 curl"
                            : msg);
                    break;
                }
                int[] counts = saveItems(root.path("data").path("items"), word, savedNotes, blacklist, now);
                fetched += counts[0];
                inserted += counts[1];
                skipped += counts[2];
                filtered += counts[3];
                if (!root.path("data").path("has_more").asBoolean(false)) {
                    break;
                }
            }
        }
        XhsNoteImportForm result = new XhsNoteImportForm();
        result.setKeyword(sample);
        result.setKeywords(StringUtils.join(words, "、"));
        result.setPage(lastPage);
        result.setFetched(fetched);
        result.setInserted(inserted);
        result.setSkipped(skipped);
        result.setFiltered(filtered);
        if (errors.length() > 0) {
            result.setError(errors.toString());
        }
        return result;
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

    private ObjectNode readPayload(XhsCurlParser.XhsCurlCall call) {
        try {
            JsonNode node = MAPPER.readTree(call.getBody());
            if (!node.isObject()) {
                throw new IllegalArgumentException("curl 的请求体不是 JSON 对象");
            }
            return (ObjectNode) node;
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("curl 的请求体不是 JSON");
        }
    }

    private void checkKeywordLength(String raw, int length) {
        String compact = raw == null ? "" : raw.trim();
        int actual = compact.isEmpty() ? (raw == null ? 0 : raw.length()) : compact.length();
        if (actual != length) {
            throw new IllegalArgumentException("粘贴的关键字是 " + length + " 个字，curl 里的关键词是 "
                    + actual + " 个字，两边对不上");
        }
    }

    private void restoreFilterSpaces(ObjectNode payload) {
        JsonNode filters = payload.path("filters");
        if (!filters.isArray()) {
            return;
        }
        for (JsonNode filter : filters) {
            if (!(filter instanceof ObjectNode)) {
                continue;
            }
            JsonNode tags = filter.path("tags");
            if (!tags.isArray()) {
                continue;
            }
            for (int i = 0; i < tags.size(); i++) {
                String tag = tags.get(i).asText("");
                if (StringUtils.isNotBlank(tag)) {
                    continue;
                }
                int spaces = tag.length();
                String restored = spaces == 2 ? "不限" : spaces == 3 ? "一周内" : null;
                if (restored == null) {
                    throw new IllegalArgumentException("筛选条件里有 " + spaces + " 个空格，对不上「不限」或「一周内」");
                }
                ((com.fasterxml.jackson.databind.node.ArrayNode) tags).set(i, MAPPER.getNodeFactory().textNode(restored));
            }
        }
    }

    private int[] saveItems(JsonNode items, String keyword, Map<String, XhsNote> savedNotes,
                             List<String> blacklist, Date now) {
        int fetched = 0;
        int inserted = 0;
        int skipped = 0;
        int filtered = 0;
        if (!items.isArray()) {
            return new int[]{0, 0, 0, 0};
        }
        for (JsonNode item : items) {
            if (!"note".equals(item.path("model_type").asText())) {
                continue;
            }
            String noteId = item.path("id").asText("").trim();
            if (noteId.isEmpty()) {
                continue;
            }
            String rawName = publisherName(item);
            if (blacklisted(rawName, blacklist)) {
                continue;
            }
            fetched++;
            String url = limit(buildNoteUrl(item, noteId), 800);
            String name = limit(rawName, 100);
            String location = limit(publisherLocation(item), 50);
            XhsNote saved = savedNotes.get(noteId);
            if (saved != null) {
                skipped++;
                if (!Boolean.TRUE.equals(saved.getDeleteFlag())) {
                    boolean changed = false;
                    if (url.contains("xsec_token=") && !url.equals(saved.getNoteUrl())) {
                        saved.setNoteUrl(url);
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
                        xhsNoteMapper.update(saved);
                    }
                }
                continue;
            }
            XhsNote row = new XhsNote();
            row.setId(null);
            row.setVersion(0);
            row.setDeleteFlag(false);
            row.setNoteId(limit(noteId, 64));
            JsonNode card = item.path("note_card");
            row.setTitle(limit(card.path("display_title").asText(""), 500));
            String timeText = publishText(card);
            row.setPublishTimeText(limit(timeText, 50));
            row.setPublishTime(XhsPublishTime.parse(timeText, now));
            row.setKeyword(limit(keyword, 100));
            row.setPublisherName(name);
            row.setPublisherLocation(location);
            row.setNoteUrl(url);
            row.setStatus(STATUS_UNCONTACTED);
            row.setFetchTime(now);
            if (shouldDrop(row)) {
                filtered++;
                continue;
            }
            xhsNoteMapper.insert(row);
            savedNotes.put(noteId, row);
            inserted++;
        }
        return new int[]{fetched, inserted, skipped, filtered};
    }

    private String publisherName(JsonNode item) {
        JsonNode card = item.path("note_card");
        JsonNode user = card.path("user");
        return firstText(user.path("nick_name"), user.path("nickname"));
    }

    private String publisherLocation(JsonNode item) {
        JsonNode card = item.path("note_card");
        String direct = firstText(card.path("ip_location"), card.path("user").path("ip_location"), item.path("ip_location"));
        if (!direct.isEmpty()) {
            return direct;
        }
        JsonNode tags = card.path("corner_tag_info");
        if (!tags.isArray()) {
            return "";
        }
        for (JsonNode tag : tags) {
            String type = tag.path("type").asText("");
            if (!"ip_location".equals(type) && !"location".equals(type)) {
                continue;
            }
            String text = tag.path("text").asText("").trim();
            if (!text.isEmpty()) {
                return text;
            }
        }
        return "";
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

    private String buildNoteUrl(JsonNode item, String noteId) {
        String token = item.path("xsec_token").asText("").trim();
        String base = "https://www.xiaohongshu.com/explore/" + noteId;
        if (token.isEmpty()) {
            return base;
        }
        try {
            return base + "?xsec_token=" + URLEncoder.encode(token, "UTF-8") + "&xsec_source=pc_search";
        } catch (Exception ex) {
            return base;
        }
    }

    private void appendError(StringBuilder errors, String word, int page, String message) {
        if (errors.length() > 0) {
            errors.append("；");
        }
        errors.append(word).append(" 第 ").append(page).append(" 页：").append(message);
    }

    private JsonNode request(XhsCurlParser.XhsCurlCall call, ObjectNode payload) {
        byte[] body;
        try {
            body = MAPPER.writeValueAsBytes(payload);
        } catch (Exception ex) {
            throw new IllegalArgumentException("请求体无法写成 JSON");
        }
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws java.io.IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setInstanceFollowRedirects(false);
            }
        };
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(20000);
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
        HttpEntity<byte[]> entity = new HttpEntity<byte[]>(body, headers);
        byte[] bytes;
        try {
            ResponseEntity<byte[]> response = restTemplate.exchange(
                    call.getUrl(), HttpMethod.POST, entity, byte[].class);
            bytes = response.getBody();
        } catch (RestClientResponseException ex) {
            bytes = ex.getResponseBodyAsByteArray();
        }
        if (bytes == null || bytes.length == 0) {
            throw new IllegalArgumentException("接口没有返回内容");
        }
        if (bytes.length > MAX_RESPONSE_BYTES) {
            throw new IllegalArgumentException("接口返回内容过长");
        }
        try {
            return MAPPER.readTree(new String(bytes, StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalArgumentException("接口返回的不是 JSON");
        }
    }

    private Map<String, XhsNote> loadNotes() {
        XhsNoteSearchForm searchForm = new XhsNoteSearchForm();
        searchForm.setSearchAll(true);
        List<XhsNote> rows = xhsNoteMapper.getBySearchForm(searchForm);
        Map<String, XhsNote> notes = new HashMap<String, XhsNote>();
        if (rows == null) {
            return notes;
        }
        for (XhsNote row : rows) {
            if (StringUtils.isNotBlank(row.getNoteId())) {
                notes.put(row.getNoteId(), row);
            }
        }
        return notes;
    }

    private String publishText(JsonNode card) {
        JsonNode tags = card.path("corner_tag_info");
        if (!tags.isArray()) {
            return "";
        }
        for (JsonNode tag : tags) {
            if ("publish_time".equals(tag.path("type").asText())) {
                return tag.path("text").asText("");
            }
        }
        return "";
    }

    private String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        String text = value.trim();
        return text.length() <= max ? text : text.substring(0, max);
    }
}
