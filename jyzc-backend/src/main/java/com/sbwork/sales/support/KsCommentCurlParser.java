package com.sbwork.sales.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 只解析浏览器复制出来的快手评论列表 curl，不执行命令。
 */
public final class KsCommentCurlParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private KsCommentCurlParser() {
    }

    public static KsCommentCall parse(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("请粘贴评论接口 curl");
        }
        List<String> tokens = CurlText.tokenize(raw);
        String url = null;
        String method = null;
        String cookie = null;
        String body = null;
        Map<String, String> headers = new LinkedHashMap<String, String>();
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            if ("curl".equalsIgnoreCase(token) || "curl.exe".equalsIgnoreCase(token)) {
                continue;
            }
            if (CurlText.is(token, "--url")) {
                url = CurlText.required(tokens, ++i, "--url");
                continue;
            }
            if (CurlText.is(token, "-H", "--header")) {
                CurlText.putHeader(headers, CurlText.required(tokens, ++i, "-H"));
                continue;
            }
            if (CurlText.is(token, "-b", "--cookie")) {
                cookie = CurlText.required(tokens, ++i, "-b");
                continue;
            }
            if (CurlText.is(token, "--data-raw", "--data", "--data-binary", "--data-ascii", "-d")) {
                body = CurlText.required(tokens, ++i, token);
                continue;
            }
            if (CurlText.is(token, "-X", "--request")) {
                method = CurlText.required(tokens, ++i, "-X");
                continue;
            }
            if (CurlText.is(token, "--compressed", "--insecure", "-k", "-s", "--silent", "-L", "--location")) {
                continue;
            }
            if (token.startsWith("-")) {
                throw new IllegalArgumentException("不支持的 curl 参数：" + token);
            }
            if (url == null && token.startsWith("http")) {
                url = token;
            }
        }
        if (method != null && !"POST".equalsIgnoreCase(method)) {
            throw new IllegalArgumentException("快手评论列表接口是 POST");
        }
        if (!CurlText.hostPath(url, "kuaishou.com", "/rest/v/photo/comment/list")) {
            throw new IllegalArgumentException("只接受快手评论接口 /rest/v/photo/comment/list");
        }
        if (body == null || body.trim().isEmpty()) {
            throw new IllegalArgumentException("快手评论 curl 里没有请求体");
        }
        String photoId = photoIdOf(body);
        if (photoId.isEmpty()) {
            throw new IllegalArgumentException("curl 里没有视频 id");
        }
        if (cookie != null && !cookie.isEmpty() && !CurlText.hasHeader(headers, "cookie")) {
            headers.put("cookie", cookie);
        }
        if (!CurlText.hasHeader(headers, "content-type")) {
            headers.put("Content-Type", "application/json");
        }
        return new KsCommentCall(url, headers, body.trim(), photoId);
    }

    /**
     * 刷新时换成监控池里的视频 id，并从第一页重新翻。
     */
    public static String replaceBody(String body, String photoId, String pcursor) {
        try {
            JsonNode root = MAPPER.readTree(body);
            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException("快手评论请求体不是 JSON");
            }
            ObjectNode node = (ObjectNode) root;
            node.put("photoId", photoId == null ? "" : photoId);
            node.put("pcursor", pcursor == null ? "" : pcursor);
            return MAPPER.writeValueAsString(node);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("快手评论请求体无法改写");
        }
    }

    private static String photoIdOf(String body) {
        try {
            JsonNode root = MAPPER.readTree(body.trim());
            String id = text(root, "photoId");
            if (id.isEmpty()) {
                id = text(root, "photo_id");
            }
            return id;
        } catch (Exception ex) {
            throw new IllegalArgumentException("快手评论请求体不是 JSON");
        }
    }

    private static String text(JsonNode root, String field) {
        if (root == null || !root.has(field) || root.get(field).isNull()) {
            return "";
        }
        return root.get(field).asText("").trim();
    }

    public static final class KsCommentCall {
        private final String url;
        private final Map<String, String> headers;
        private final String body;
        private final String photoId;

        private KsCommentCall(String url, Map<String, String> headers, String body, String photoId) {
            this.url = url;
            this.headers = headers;
            this.body = body;
            this.photoId = photoId;
        }

        public String getUrl() {
            return url;
        }

        public Map<String, String> getHeaders() {
            return headers;
        }

        public String getBody() {
            return body;
        }

        public String getPhotoId() {
            return photoId;
        }
    }
}
