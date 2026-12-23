package com.sbwork.sales.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * 快手收藏列表返回 JSON。
 */
public final class KsCollectionBody {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String SIGN_HINT = "接口没有返回收藏，签名或登录态可能已经失效，请重新复制快手收藏 curl";

    private KsCollectionBody() {
    }

    public static Result read(String text, String cursor) {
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
        JsonNode data = root.has("feeds") || root.has("result") ? root : root.path("data");
        if (data.has("result") && !data.get("result").isNull()) {
            int code = data.get("result").asInt(-1);
            if (code != 1) {
                String msg = firstText(data.path("error_msg"), data.path("errorMsg"), data.path("message"), root.path("error_msg"));
                return Result.fail(msg.isEmpty() ? SIGN_HINT : msg);
            }
        } else if (!data.has("feeds") && !root.path("data").has("feeds")) {
            return Result.fail(SIGN_HINT);
        }
        List<JsonNode> videos = new ArrayList<JsonNode>();
        collect(listOf(data, root), videos);
        String next = firstText(data.path("pcursor"), root.path("pcursor"), root.path("data").path("pcursor"));
        boolean hasMore = !videos.isEmpty() && !next.isEmpty() && !"no_more".equalsIgnoreCase(next)
                && (cursor == null || !next.equals(cursor));
        return new Result(videos, hasMore, next, null);
    }

    public static String videoId(JsonNode item) {
        if (item == null) {
            return "";
        }
        JsonNode photo = item.has("photo") ? item.path("photo") : item;
        return firstText(photo.path("id"), photo.path("photoId"), photo.path("photo_id"),
                item.path("photoId"), item.path("id"));
    }

    public static String titleOf(JsonNode item) {
        if (item == null) {
            return "";
        }
        JsonNode photo = item.has("photo") ? item.path("photo") : item;
        return firstText(photo.path("caption"), photo.path("originCaption"), item.path("caption"), photo.path("title"));
    }

    public static String publisherOf(JsonNode item) {
        if (item == null) {
            return "";
        }
        JsonNode author = item.path("author");
        JsonNode photo = item.path("photo");
        return firstText(author.path("name"), author.path("userName"), author.path("user_name"),
                photo.path("userName"), item.path("userName"));
    }

    private static JsonNode listOf(JsonNode data, JsonNode root) {
        if (data != null && data.has("feeds") && data.get("feeds").isArray()) {
            return data.get("feeds");
        }
        return root.path("data").get("feeds");
    }

    private static void collect(JsonNode list, List<JsonNode> videos) {
        if (list == null || !list.isArray()) {
            return;
        }
        for (JsonNode item : list) {
            if (item == null || !item.isObject()) {
                continue;
            }
            if (videoId(item).isEmpty()) {
                continue;
            }
            videos.add(item);
        }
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

    public static final class Result {
        private final List<JsonNode> videos;
        private final boolean hasMore;
        private final String nextCursor;
        private final String error;

        private Result(List<JsonNode> videos, boolean hasMore, String nextCursor, String error) {
            this.videos = videos;
            this.hasMore = hasMore;
            this.nextCursor = nextCursor;
            this.error = error;
        }

        static Result fail(String error) {
            return new Result(new ArrayList<JsonNode>(), false, "", error);
        }

        public List<JsonNode> getVideos() {
            return videos;
        }

        public boolean isHasMore() {
            return hasMore;
        }

        public String getNextCursor() {
            return nextCursor;
        }

        public String getError() {
            return error;
        }
    }
}
