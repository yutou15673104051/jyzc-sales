package com.sbwork.sales.support;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 只解析浏览器复制出来的 curl，不执行命令。只接受抖音网页综合搜索这一个地址。
 */
public final class DyCurlParser {

    public static final String SEARCH_URL = "https://www.douyin.com/aweme/v1/web/general/search/stream";

    private DyCurlParser() {
    }

    public static DyCurlCall parse(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("请粘贴 curl");
        }
        if (raw.length() > 512 * 1024) {
            throw new IllegalArgumentException("curl 太长");
        }
        String text = raw.charAt(0) == '\uFEFF' ? raw.substring(1) : raw;
        List<String> tokens = text.contains("^\"") ? tokenizeCmd(text) : tokenizeBash(text);
        String url = null;
        String method = null;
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
            if (is(token, "--data-raw", "--data", "--data-binary", "--data-ascii")) {
                throw new IllegalArgumentException("这个搜索接口是 GET，curl 里不应该有请求体");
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
        if (method != null && !"GET".equalsIgnoreCase(method)) {
            throw new IllegalArgumentException("只接受 GET 搜索请求");
        }
        if (!isSearch(url)) {
            throw new IllegalArgumentException("只接受抖音综合搜索接口 " + SEARCH_URL + "/");
        }
        String keyword = decode(queryParam(url, "keyword"));
        if (keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("curl 里没有关键词");
        }
        int offset = parseInt(queryParam(url, "offset"), 0);
        int count = parseInt(queryParam(url, "count"), 10);
        if (offset < 0) {
            offset = 0;
        }
        if (count <= 0) {
            count = 10;
        }
        if (cookie != null && !cookie.isEmpty() && !hasHeader(headers, "cookie")) {
            headers.put("cookie", cookie);
        }
        return new DyCurlCall(url, headers, keyword.trim(), offset, count);
    }

    /**
     * 只替换关键词和偏移。签名参数保持原样。searchId 为空时不改 search_id。
     */
    public static String replaceQuery(String url, String keyword, int offset, String searchId) {
        int q = url.indexOf('?');
        String base = q < 0 ? url : url.substring(0, q);
        String query = q < 0 ? "" : url.substring(q + 1);
        String[] parts = query.isEmpty() ? new String[0] : query.split("&", -1);
        StringBuilder out = new StringBuilder(base).append('?');
        boolean hasKeyword = false;
        boolean hasOffset = false;
        boolean wroteSearchId = false;
        boolean appendSearchId = searchId != null && !searchId.isEmpty();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                out.append('&');
            }
            String part = parts[i];
            int eq = part.indexOf('=');
            String name = eq < 0 ? part : part.substring(0, eq);
            if ("keyword".equals(name)) {
                out.append("keyword=").append(encode(keyword));
                hasKeyword = true;
            } else if ("offset".equals(name)) {
                out.append("offset=").append(offset);
                hasOffset = true;
            } else if (appendSearchId && "search_id".equals(name)) {
                out.append("search_id=").append(encode(searchId));
                wroteSearchId = true;
            } else {
                out.append(part);
            }
        }
        if (!hasKeyword) {
            if (parts.length > 0) {
                out.append('&');
            }
            out.append("keyword=").append(encode(keyword));
        }
        if (!hasOffset) {
            out.append("&offset=").append(offset);
        }
        if (appendSearchId && !wroteSearchId) {
            out.append("&search_id=").append(encode(searchId));
        }
        return out.toString();
    }

    public static void updateReferer(Map<String, String> headers, String keyword) {
        if (headers == null) {
            return;
        }
        String name = null;
        for (String key : headers.keySet()) {
            if ("referer".equalsIgnoreCase(key)) {
                name = key;
                break;
            }
        }
        if (name == null) {
            return;
        }
        String value = headers.get(name);
        if (value == null || value.isEmpty()) {
            return;
        }
        String mark = "/jingxuan/search/";
        int start = value.indexOf(mark);
        if (start < 0) {
            return;
        }
        start += mark.length();
        int end = value.indexOf('?', start);
        if (end < 0) {
            end = value.length();
        }
        headers.put(name, value.substring(0, start) + encode(keyword) + value.substring(end));
    }

    public static String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException ex) {
            return value == null ? "" : value;
        }
    }

    private static boolean isSearch(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        int q = url.indexOf('?');
        String base = q < 0 ? url : url.substring(0, q);
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return SEARCH_URL.equals(base);
    }

    private static String queryParam(String url, String name) {
        int q = url.indexOf('?');
        if (q < 0 || q + 1 >= url.length()) {
            return null;
        }
        String[] parts = url.substring(q + 1).split("&", -1);
        for (String part : parts) {
            int eq = part.indexOf('=');
            String key = eq < 0 ? part : part.substring(0, eq);
            if (name.equals(key)) {
                return eq < 0 ? "" : part.substring(eq + 1);
            }
        }
        return null;
    }

    private static String decode(String value) {
        if (value == null) {
            return "";
        }
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (Exception ex) {
            return value;
        }
    }

    private static int parseInt(String value, int fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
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

    public static final class DyCurlCall {
        private final String url;
        private final Map<String, String> headers;
        private final String keyword;
        private final int offset;
        private final int count;

        private DyCurlCall(String url, Map<String, String> headers, String keyword, int offset, int count) {
            this.url = url;
            this.headers = headers;
            this.keyword = keyword;
            this.offset = offset;
            this.count = count;
        }

        public String getUrl() {
            return url;
        }

        public Map<String, String> getHeaders() {
            return headers;
        }

        public String getKeyword() {
            return keyword;
        }

        public int getOffset() {
            return offset;
        }

        public int getCount() {
            return count;
        }
    }
}
