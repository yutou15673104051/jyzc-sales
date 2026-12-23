package com.sbwork.sales.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 只解析浏览器复制出来的快手收藏列表 curl，不执行命令，也不保存这段 curl。
 */
public final class KsCollectionCurlParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private KsCollectionCurlParser() {
    }

    public static KsCollectionCall parse(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("请粘贴收藏列表 curl");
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
            throw new IllegalArgumentException("快手收藏列表接口是 POST");
        }
        if (!CurlText.hostPath(url, "kuaishou.com", "/rest/v/collect/list")) {
            throw new IllegalArgumentException("只接受快手收藏列表接口 /rest/v/collect/list");
        }
        if (body == null || body.trim().isEmpty()) {
            throw new IllegalArgumentException("快手收藏 curl 里没有请求体");
        }
        if (cookie != null && !cookie.isEmpty() && !CurlText.hasHeader(headers, "cookie")) {
            headers.put("cookie", cookie);
        }
        if (!CurlText.hasHeader(headers, "content-type")) {
            headers.put("Content-Type", "application/json");
        }
        String form = body.trim();
        return new KsCollectionCall(url, headers, form, cursorOf(form));
    }

    public static String replaceCursor(String body, String pcursor) {
        try {
            JsonNode root = MAPPER.readTree(body);
            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException("快手收藏请求体不是 JSON");
            }
            ObjectNode node = (ObjectNode) root;
            node.put("pcursor", pcursor == null ? "" : pcursor);
            return MAPPER.writeValueAsString(node);
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalArgumentException("快手收藏请求体无法改写");
        }
    }

    private static String cursorOf(String body) {
        try {
            JsonNode root = MAPPER.readTree(body);
            if (root != null && root.has("pcursor") && !root.get("pcursor").isNull()) {
                return root.get("pcursor").asText("").trim();
            }
            return "";
        } catch (Exception ex) {
            throw new IllegalArgumentException("快手收藏请求体不是 JSON");
        }
    }

    public static final class KsCollectionCall {
        private final String url;
        private final Map<String, String> headers;
        private final String body;
        private final String cursor;

        private KsCollectionCall(String url, Map<String, String> headers, String body, String cursor) {
            this.url = url;
            this.headers = headers;
            this.body = body;
            this.cursor = cursor;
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

        public String getCursor() {
            return cursor;
        }
    }
}
