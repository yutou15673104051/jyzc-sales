package com.sbwork.sales.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 只解析浏览器复制出来的 curl，不执行命令。只接受小红书笔记搜索这一个地址。
 */
public final class XhsCurlParser {

    public static final String SEARCH_URL = "https://so.xiaohongshu.com/api/sns/web/v2/search/notes";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private XhsCurlParser() {
    }

    public static XhsCurlCall parse(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("请粘贴 curl");
        }
        if (raw.length() > 512 * 1024) {
            throw new IllegalArgumentException("curl 太长");
        }
        String text = raw.charAt(0) == '\uFEFF' ? raw.substring(1) : raw;
        List<String> tokens = text.contains("^\"") ? tokenizeCmd(text) : tokenizeBash(text);
        String url = null;
        String method = "POST";
        String body = null;
        String cookie = null;
        Map<String, String> headers = new LinkedHashMap<String, String>();
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            if ("curl".equalsIgnoreCase(token) || "curl.exe".equalsIgnoreCase(token)) {
                continue;
            }
            if (is(token, "--url")) {
                url = required(tokens, ++i, "--url");
                continue;
            }
            if (is(token, "-H", "--header")) {
                putHeader(headers, required(tokens, ++i, "-H"));
                continue;
            }
            if (is(token, "-b", "--cookie")) {
                cookie = required(tokens, ++i, "-b");
                continue;
            }
            if (is(token, "--data-raw", "--data", "--data-binary")) {
                body = required(tokens, ++i, "--data-raw");
                continue;
            }
            if (is(token, "-X", "--request")) {
                method = required(tokens, ++i, "-X");
                continue;
            }
            if (token.startsWith("-")) {
                throw new IllegalArgumentException("不支持的 curl 参数：" + token);
            }
            if (url == null && token.startsWith("http")) {
                url = token;
            }
        }
        if (!"POST".equalsIgnoreCase(method)) {
            throw new IllegalArgumentException("只接受 POST 搜索请求");
        }
        if (!SEARCH_URL.equals(url)) {
            throw new IllegalArgumentException("只接受笔记搜索接口 " + SEARCH_URL);
        }
        if (body == null || body.isEmpty()) {
            throw new IllegalArgumentException("curl 里没有请求体");
        }
        if (cookie != null && !cookie.isEmpty() && !hasHeader(headers, "cookie")) {
            headers.put("cookie", cookie);
        }
        JsonNode payload;
        try {
            payload = MAPPER.readTree(body);
        } catch (Exception ex) {
            throw new IllegalArgumentException("请求体不是 JSON，中文可能在复制时丢了");
        }
        String keyword = payload.path("keyword").asText("");
        Integer page = payload.has("page") && payload.get("page").canConvertToInt()
                ? payload.get("page").asInt() : null;
        return new XhsCurlCall(url, headers, body.getBytes(StandardCharsets.UTF_8), keyword, page);
    }

    private static boolean hasHeader(Map<String, String> headers, String name) {
        for (String key : headers.keySet()) {
            if (key.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    private static void putHeader(Map<String, String> headers, String header) {
        int colon = header.indexOf(':');
        if (colon <= 0) {
            throw new IllegalArgumentException("请求头格式不对");
        }
        String name = header.substring(0, colon).trim();
        String value = header.substring(colon + 1).trim();
        if (!name.isEmpty()) {
            headers.put(name, value);
        }
    }

    private static boolean is(String token, String... names) {
        for (String name : names) {
            if (name.equalsIgnoreCase(token)) {
                return true;
            }
        }
        return false;
    }

    private static String required(List<String> tokens, int index, String flag) {
        if (index >= tokens.size()) {
            throw new IllegalArgumentException(flag + " 后面没有值");
        }
        return tokens.get(index);
    }

    private static List<String> tokenizeCmd(String text) {
        String decoded = unescapeCmd(text);
        List<String> tokens = new ArrayList<String>();
        int i = 0;
        int n = decoded.length();
        while (i < n) {
            char c = decoded.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }
            if (c == '"') {
                StringBuilder value = new StringBuilder();
                i++;
                while (i < n) {
                    char current = decoded.charAt(i);
                    if (current == '\\' && i + 1 < n) {
                        value.append(decoded.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    if (current == '"') {
                        i++;
                        break;
                    }
                    value.append(current);
                    i++;
                }
                tokens.add(value.toString());
                continue;
            }
            int start = i;
            while (i < n && !Character.isWhitespace(decoded.charAt(i))) {
                i++;
            }
            tokens.add(decoded.substring(start, i));
        }
        return tokens;
    }

    private static String unescapeCmd(String text) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '^' && i + 1 < text.length()) {
                char next = text.charAt(i + 1);
                if (next == '\r') {
                    i++;
                    if (i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                        i++;
                    }
                    continue;
                }
                if (next == '\n') {
                    i++;
                    continue;
                }
                out.append(next);
                i++;
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }

    private static List<String> tokenizeBash(String text) {
        List<String> tokens = new ArrayList<String>();
        int i = 0;
        int n = text.length();
        while (i < n) {
            char c = text.charAt(i);
            if (c == ' ' || c == '\t' || c == '\r' || c == '\n') {
                i++;
                continue;
            }
            if (c == '\\' && i + 1 < n && (text.charAt(i + 1) == '\n' || text.charAt(i + 1) == '\r')) {
                i++;
                if (text.charAt(i) == '\r') {
                    i++;
                }
                if (i < n && text.charAt(i) == '\n') {
                    i++;
                }
                continue;
            }
            if (c == '\'') {
                int end = text.indexOf('\'', i + 1);
                if (end < 0) {
                    throw new IllegalArgumentException("curl 的引号没有闭合");
                }
                tokens.add(text.substring(i + 1, end));
                i = end + 1;
                continue;
            }
            if (c == '"') {
                StringBuilder value = new StringBuilder();
                i++;
                while (i < n && text.charAt(i) != '"') {
                    if (text.charAt(i) == '\\' && i + 1 < n) {
                        value.append(text.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    value.append(text.charAt(i));
                    i++;
                }
                if (i >= n || text.charAt(i) != '"') {
                    throw new IllegalArgumentException("curl 的引号没有闭合");
                }
                tokens.add(value.toString());
                i++;
                continue;
            }
            int start = i;
            while (i < n && !Character.isWhitespace(text.charAt(i))) {
                i++;
            }
            tokens.add(text.substring(start, i));
        }
        return tokens;
    }

    public static final class XhsCurlCall {
        private final String url;
        private final Map<String, String> headers;
        private final byte[] body;
        private final String keyword;
        private final Integer page;

        private XhsCurlCall(String url, Map<String, String> headers, byte[] body, String keyword, Integer page) {
            this.url = url;
            this.headers = headers;
            this.body = body;
            this.keyword = keyword;
            this.page = page;
        }

        public String getUrl() {
            return url;
        }

        public Map<String, String> getHeaders() {
            return headers;
        }

        public byte[] getBody() {
            return body;
        }

        public String getKeyword() {
            return keyword;
        }

        public Integer getPage() {
            return page;
        }
    }
}
