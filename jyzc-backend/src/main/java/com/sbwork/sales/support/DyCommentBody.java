package com.sbwork.sales.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

/**
 * 评论列表接口返回的是一段 JSON。失败时给出可展示的原因。
 */
public final class DyCommentBody {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String SIGN_HINT = "接口没有返回评论，签名或登录态可能已经失效，请重新复制评论 curl";

    private DyCommentBody() {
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
        JsonNode root = null;
        try {
            root = MAPPER.readTree(trimmed);
        } catch (Exception ignored) {
            List<JsonNode> docs = scanObjects(trimmed);
            for (JsonNode doc : docs) {
                if (doc != null && doc.isObject() && (doc.has("comments") || doc.has("status_code"))) {
                    root = doc;
                    break;
                }
            }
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
        } else if (!root.has("comments")) {
            return Result.fail(SIGN_HINT);
        }
        List<JsonNode> comments = new ArrayList<JsonNode>();
        collect(root.get("comments"), comments);
        if (comments.isEmpty()) {
            collect(root.path("data").get("comments"), comments);
        }
        boolean hasMore = false;
        if (root.has("has_more") && !root.get("has_more").isNull()) {
            JsonNode flag = root.get("has_more");
            hasMore = flag.isBoolean() ? flag.asBoolean() : flag.asInt(0) != 0;
        }
        long next = cursor;
        JsonNode cursorNode = root.get("cursor");
        if (cursorNode != null && !cursorNode.isNull() && (cursorNode.isNumber() || cursorNode.isTextual())) {
            next = cursorNode.asLong(cursor);
        }
        if (!hasMore || next <= cursor) {
            hasMore = false;
        }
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
            String replyId = comment.path("reply_id").asText("0").trim();
            if (!replyId.isEmpty() && !"0".equals(replyId)) {
                continue;
            }
            String cid = comment.path("cid").asText("").trim();
            if (cid.isEmpty() || "null".equals(cid)) {
                continue;
            }
            comments.add(comment);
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
                // 从下一个字符继续找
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

    public static final class Result {
        private final List<JsonNode> comments;
        private final boolean hasMore;
        private final long nextCursor;
        private final String error;

        private Result(List<JsonNode> comments, boolean hasMore, long nextCursor, String error) {
            this.comments = comments;
            this.hasMore = hasMore;
            this.nextCursor = nextCursor;
            this.error = error;
        }

        private static Result fail(String error) {
            return new Result(new ArrayList<JsonNode>(), false, 0L, error);
        }

        public List<JsonNode> getComments() {
            return comments;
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
