package com.sbwork.sales.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * 快手评论列表返回 JSON。只收一级评论。
 */
public final class KsCommentBody {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String SIGN_HINT = "接口没有返回评论，签名或登录态可能已经失效，请重新复制快手评论 curl";

    private KsCommentBody() {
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
        JsonNode data = root.has("rootComments") || root.has("rootCommentsV2") || root.has("result")
                ? root : root.path("data");
        if (data.has("result") && !data.get("result").isNull()) {
            int code = data.get("result").asInt(-1);
            if (code != 1) {
                String msg = firstText(data.path("error_msg"), data.path("errorMsg"), data.path("message"), root.path("error_msg"));
                return Result.fail(msg.isEmpty() ? SIGN_HINT : msg);
            }
        } else if (!data.has("rootComments") && !data.has("rootCommentsV2")) {
            return Result.fail(SIGN_HINT);
        }
        List<JsonNode> comments = new ArrayList<JsonNode>();
        collect(data.get("rootCommentsV2"), comments);
        if (comments.isEmpty()) {
            collect(data.get("rootComments"), comments);
        }
        String next = firstText(data.path("pcursorV2"), data.path("pcursor"), root.path("pcursorV2"), root.path("pcursor"));
        boolean hasMore = !comments.isEmpty() && !next.isEmpty() && !"no_more".equalsIgnoreCase(next)
                && (cursor == null || !next.equals(cursor));
        return new Result(comments, hasMore, next, null);
    }

    private static void collect(JsonNode list, List<JsonNode> comments) {
        if (list == null || !list.isArray()) {
            return;
        }
        for (JsonNode comment : list) {
            if (comment == null || !comment.isObject()) {
                continue;
            }
            String id = commentId(comment);
            if (id.isEmpty()) {
                continue;
            }
            comments.add(comment);
        }
    }

    public static String commentId(JsonNode comment) {
        return firstText(comment.path("comment_id"), comment.path("commentId"), comment.path("id"));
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
        private final List<JsonNode> comments;
        private final boolean hasMore;
        private final String nextCursor;
        private final String error;

        private Result(List<JsonNode> comments, boolean hasMore, String nextCursor, String error) {
            this.comments = comments;
            this.hasMore = hasMore;
            this.nextCursor = nextCursor;
            this.error = error;
        }

        static Result fail(String error) {
            return new Result(new ArrayList<JsonNode>(), false, "", error);
        }

        public List<JsonNode> getComments() {
            return comments;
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
