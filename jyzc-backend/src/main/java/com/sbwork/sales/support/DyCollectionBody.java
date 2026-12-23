package com.sbwork.sales.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * 收藏列表接口返回的是一段 JSON。
 */
public final class DyCollectionBody {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String SIGN_HINT = "接口没有返回收藏，签名或登录态可能已经失效，请重新复制收藏列表 curl";

    private DyCollectionBody() {
    }

    public static Result read(String text, long cursor) {
        if (text == null || text.isEmpty()) {
            return Result.fail("接口没有返回内容");
        }
        String trimmed = text.charAt(0) == '\uFEFF' ? text.substring(1).trim() : text.trim();
        if (trimmed.isEmpty()) {
            return Result.fail("接口没有返回内容");
        }
        if (trimmed.startsWith("<")) {
            return Result.fail(SIGN_HINT);
        }
        JsonNode root;
        try {
            root = MAPPER.readTree(trimmed);
        } catch (Exception ex) {
            return Result.fail("接口返回的不是 JSON");
        }
        if (root == null || !root.isObject()) {
            return Result.fail("接口返回的不是 JSON");
        }
        if (root.has("status_code") && !root.get("status_code").isNull()) {
            int code = root.get("status_code").asInt(-1);
            if (code != 0) {
                String msg = firstText(root.path("status_msg"), root.path("status_message"), root.path("msg"));
                return Result.fail(msg.isEmpty() ? SIGN_HINT : msg);
            }
        } else if (!hasList(root)) {
            return Result.fail(SIGN_HINT);
        }
        List<JsonNode> videos = new ArrayList<JsonNode>();
        collect(listOf(root), videos);
        Boolean hasMore = readHasMore(root);
        if (hasMore == null) {
            hasMore = readHasMore(root.path("data"));
        }
        long next = readNextCursor(root, cursor);
        if (next == cursor) {
            next = readNextCursor(root.path("data"), cursor);
        }
        if (hasMore == null) {
            hasMore = !videos.isEmpty() && next != cursor;
        }
        if (videos.isEmpty() || next == cursor) {
            hasMore = false;
        }
        return new Result(videos, hasMore, next, null);
    }

    private static Boolean readHasMore(JsonNode node) {
        if (node == null || !node.isObject()) {
            return null;
        }
        JsonNode flag = node.get("has_more");
        if (flag == null || flag.isNull()) {
            flag = node.get("hasMore");
        }
        if (flag == null || flag.isNull()) {
            return null;
        }
        if (flag.isBoolean()) {
            return flag.asBoolean();
        }
        if (flag.isTextual()) {
            String text = flag.asText("").trim();
            if ("true".equalsIgnoreCase(text)) {
                return true;
            }
            if ("false".equalsIgnoreCase(text)) {
                return false;
            }
        }
        return flag.asInt(0) != 0;
    }

    /**
     * 收藏往更早翻时，返回的 cursor 会比本次请求更小。只要和本次不同就用它，不再改成页码相加。
     */
    private static long readNextCursor(JsonNode node, long cursor) {
        if (node == null || !node.isObject()) {
            return cursor;
        }
        if (isCursor(node.get("cursor"))) {
            long value = node.get("cursor").asLong(cursor);
            if (value != cursor) {
                return value;
            }
        }
        if (isCursor(node.get("max_cursor"))) {
            long maxCursor = node.get("max_cursor").asLong(cursor);
            if (maxCursor != cursor) {
                return maxCursor;
            }
        }
        return cursor;
    }

    private static boolean isCursor(JsonNode node) {
        return node != null && !node.isNull() && (node.isNumber() || node.isTextual());
    }

    private static boolean hasList(JsonNode root) {
        return root.has("aweme_list") || root.path("data").has("aweme_list");
    }

    private static JsonNode listOf(JsonNode root) {
        JsonNode list = root.get("aweme_list");
        if (list != null && list.isArray()) {
            return list;
        }
        return root.path("data").get("aweme_list");
    }

    private static void collect(JsonNode list, List<JsonNode> videos) {
        if (list == null || !list.isArray()) {
            return;
        }
        for (JsonNode item : list) {
            if (item == null || !item.isObject()) {
                continue;
            }
            JsonNode aweme = item.has("aweme_id") ? item : item.path("aweme");
            if (!aweme.isObject() || aweme.path("aweme_id").asText("").trim().isEmpty()) {
                continue;
            }
            if (aweme.path("is_ads").asBoolean(false)) {
                continue;
            }
            videos.add(aweme);
        }
    }

    private static String firstText(JsonNode... nodes) {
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

    public static final class Result {
        private final List<JsonNode> videos;
        private final boolean hasMore;
        private final long nextCursor;
        private final String error;

        private Result(List<JsonNode> videos, boolean hasMore, long nextCursor, String error) {
            this.videos = videos;
            this.hasMore = hasMore;
            this.nextCursor = nextCursor;
            this.error = error;
        }

        static Result fail(String error) {
            return new Result(new ArrayList<JsonNode>(), false, 0L, error);
        }

        public List<JsonNode> getVideos() {
            return videos;
        }

        public boolean isHasMore() {
            return hasMore;
        }

        public long getNextCursor() {
            return nextCursor;
        }

        public String getError() {
            return error;
        }
    }
}
