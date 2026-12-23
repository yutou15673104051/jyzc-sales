package com.sbwork.sales.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 抖音综合搜索 stream 的正文不一定是一整段 JSON，可能是多段，前面还可能带长度前缀。
 */
public final class DySearchStream {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String SIGN_HINT = "接口没有返回视频，签名或登录态可能已经失效，请重新复制 curl";

    private DySearchStream() {
    }

    public static Page read(String text, int offset, int count) {
        if (text == null || text.isEmpty()) {
            return Page.fail("接口没有返回内容");
        }
        String trimmed = text.charAt(0) == '\uFEFF' ? text.substring(1).trim() : text.trim();
        if (trimmed.isEmpty()) {
            return Page.fail("接口没有返回内容");
        }
        if (trimmed.startsWith("<")) {
            return Page.fail(SIGN_HINT);
        }
        List<JsonNode> docs = scanObjects(trimmed);
        if (docs.isEmpty()) {
            return Page.fail("接口返回的不是 JSON");
        }
        List<JsonNode> videos = new ArrayList<JsonNode>();
        Set<String> seen = new HashSet<String>();
        boolean sawStatus = false;
        String error = null;
        Boolean hasMore = null;
        int nextOffset = offset + (count > 0 ? count : 10);
        String searchId = "";
        for (JsonNode doc : docs) {
            if (doc == null || !doc.isObject()) {
                continue;
            }
            collect(doc, videos, seen);
            if (doc.has("status_code") && !doc.get("status_code").isNull()) {
                sawStatus = true;
                int code = doc.get("status_code").asInt(-1);
                if (code != 0) {
                    String msg = firstText(doc.path("status_msg"), doc.path("status_message"), doc.path("msg"));
                    error = msg.isEmpty() ? SIGN_HINT : msg;
                }
            }
            boolean resultFrame = doc.has("cursor")
                    || (doc.has("data") && doc.get("data").isArray())
                    || (doc.has("aweme_list") && doc.get("aweme_list").isArray());
            if (resultFrame && doc.has("has_more") && !doc.get("has_more").isNull()) {
                JsonNode flag = doc.get("has_more");
                hasMore = flag.isBoolean() ? flag.asBoolean() : flag.asInt(0) != 0;
            }
            JsonNode cursorNode = doc.get("cursor");
            if (resultFrame && cursorNode != null && !cursorNode.isNull()
                    && (cursorNode.isNumber() || cursorNode.isTextual())) {
                int cursor = cursorNode.asInt(offset);
                if (cursor > offset) {
                    nextOffset = cursor;
                }
            }
            if (searchId.isEmpty()) {
                searchId = searchId(doc);
            }
        }
        if (videos.isEmpty() && error != null) {
            return Page.fail(error);
        }
        if (videos.isEmpty() && !sawStatus) {
            return Page.fail(SIGN_HINT);
        }
        if (hasMore == null) {
            hasMore = count > 0 && videos.size() >= count;
        }
        if (nextOffset <= offset) {
            hasMore = false;
        }
        return new Page(videos, hasMore, nextOffset, searchId, null);
    }

    private static void collect(JsonNode doc, List<JsonNode> videos, Set<String> seen) {
        JsonNode data = doc.get("data");
        if (data != null && data.isArray()) {
            for (JsonNode card : data) {
                take(card, videos, seen);
            }
        }
        JsonNode awemeList = doc.get("aweme_list");
        if (awemeList != null && awemeList.isArray()) {
            for (JsonNode aweme : awemeList) {
                take(aweme, videos, seen);
            }
        }
    }

    private static void take(JsonNode card, List<JsonNode> videos, Set<String> seen) {
        if (card == null || !card.isObject() || card.path("is_ads").asBoolean(false)) {
            return;
        }
        JsonNode aweme = card.get("aweme_info");
        if (aweme == null || !aweme.isObject()) {
            aweme = card.has("aweme_id") ? card : null;
        }
        if (aweme == null || aweme.path("is_ads").asBoolean(false)) {
            return;
        }
        String id = aweme.path("aweme_id").asText("").trim();
        if (id.isEmpty() || "null".equals(id) || !seen.add(id)) {
            return;
        }
        videos.add(aweme);
    }

    private static String searchId(JsonNode doc) {
        String id = firstText(doc.path("search_id"), doc.path("extra").path("search_id"), doc.path("log_pb").path("impr_id"));
        if (!id.isEmpty()) {
            return id;
        }
        JsonNode data = doc.path("data");
        if (!data.isArray()) {
            return "";
        }
        for (JsonNode card : data) {
            id = firstText(card.path("log_data").path("search_id"));
            if (!id.isEmpty()) {
                return id;
            }
        }
        return "";
    }

    private static String firstText(JsonNode... nodes) {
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

    private static List<JsonNode> scanObjects(String text) {
        List<JsonNode> docs = new ArrayList<JsonNode>();
        int n = text.length();
        for (int i = 0; i < n; i++) {
            if (text.charAt(i) != '{') {
                continue;
            }
            int end = endOfObject(text, i);
            if (end < 0) {
                break;
            }
            try {
                docs.add(MAPPER.readTree(text.substring(i, end + 1)));
                i = end;
            } catch (Exception ignored) {
                // 这段不是完整 JSON，从下一个字符继续找
            }
        }
        return docs;
    }

    private static int endOfObject(String text, int start) {
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = start; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (c == '"') {
                inString = true;
            } else if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static final class Page {
        private final List<JsonNode> videos;
        private final boolean hasMore;
        private final int nextOffset;
        private final String searchId;
        private final String error;

        private Page(List<JsonNode> videos, boolean hasMore, int nextOffset, String searchId, String error) {
            this.videos = videos;
            this.hasMore = hasMore;
            this.nextOffset = nextOffset;
            this.searchId = searchId == null ? "" : searchId;
            this.error = error;
        }

        private static Page fail(String error) {
            return new Page(new ArrayList<JsonNode>(), false, 0, "", error);
        }

        public List<JsonNode> getVideos() {
            return videos;
        }

        public boolean isHasMore() {
            return hasMore;
        }

        public int getNextOffset() {
            return nextOffset;
        }

        public String getSearchId() {
            return searchId;
        }

        public String getError() {
            return error;
        }
    }
}
