package com.sbwork.sales.support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 只解析浏览器复制出来的收藏列表 curl，不执行命令，也不保存这段 curl。
 */
public final class DyCollectionCurlParser {

    private DyCollectionCurlParser() {
    }

    public static DyCollectionCall parse(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("请粘贴收藏列表 curl");
        }
        if (raw.length() > 512 * 1024) {
            throw new IllegalArgumentException("curl 太长");
        }
        String text = raw.charAt(0) == '\uFEFF' ? raw.substring(1) : raw;
        List<String> tokens = text.contains("^\"") ? tokenizeCmd(text) : tokenizeBash(text);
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
            if (is(token, "--data-raw", "--data", "--data-binary", "--data-ascii", "-d")) {
                body = required(tokens, ++i, token);
                continue;
            }
            if (is(token, "-X", "--request")) {
                method = required(tokens, ++i, "-X");
                continue;
            }
            if (is(token, "--compressed", "--insecure", "-k", "-s", "--silent", "-L", "--location")) {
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
            throw new IllegalArgumentException("收藏列表接口是 POST");
        }
        if (body == null || body.trim().isEmpty()) {
            throw new IllegalArgumentException("收藏列表 curl 里没有请求体");
        }
        if (!isCollectionList(url)) {
            throw new IllegalArgumentException("只接受收藏列表接口 /aweme/v1/web/aweme/listcollection/，主机名可以是 www.douyin.com 或 www-hj.douyin.com");
        }
        if (cookie != null && !cookie.isEmpty() && !hasHeader(headers, "cookie")) {
            headers.put("cookie", cookie);
        }
        String form = body.trim();
        return new DyCollectionCall(url, headers, form, cursorOf(form));
    }

    /**
     * 只替换请求体里的 cursor，count 和其它参数保持原样。
     */
    public static String replaceCursor(String body, long cursor) {
        String[] parts = body.split("&", -1);
        StringBuilder out = new StringBuilder();
        boolean hasCursor = false;
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                out.append('&');
            }
            String part = parts[i];
            int eq = part.indexOf('=');
            String name = eq < 0 ? part : part.substring(0, eq);
            if ("cursor".equals(name)) {
                out.append("cursor=").append(cursor);
                hasCursor = true;
            } else {
                out.append(part);
            }
        }
        if (!hasCursor) {
            if (out.length() > 0) {
                out.append('&');
            }
            out.append("cursor=").append(cursor);
        }
        return out.toString();
    }

    private static long cursorOf(String body) {
        String[] parts = body.split("&", -1);
        for (String part : parts) {
            int eq = part.indexOf('=');
            String name = eq < 0 ? part : part.substring(0, eq);
            if (!"cursor".equals(name) || eq < 0) {
                continue;
            }
            try {
                return Long.parseLong(part.substring(eq + 1).trim());
            } catch (NumberFormatException ex) {
                return 0L;
            }
        }
        return 0L;
    }

    private static boolean isCollectionList(String url) {
        if (url == null || !url.startsWith("https://")) {
            return false;
        }
        int q = url.indexOf('?');
        String base = q < 0 ? url : url.substring(0, q);
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        String rest = base.substring("https://".length());
        int slash = rest.indexOf('/');
        if (slash <= 0) {
            return false;
        }
        String host = rest.substring(0, slash).toLowerCase();
        String path = rest.substring(slash);
        boolean douyinHost = "douyin.com".equals(host) || host.endsWith(".douyin.com");
        return douyinHost && "/aweme/v1/web/aweme/listcollection".equals(path);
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

    public static final class DyCollectionCall {
        private final String url;
        private final Map<String, String> headers;
        private final String body;
        private final long cursor;

        private DyCollectionCall(String url, Map<String, String> headers, String body, long cursor) {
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

        public long getCursor() {
            return cursor;
        }
    }
}
