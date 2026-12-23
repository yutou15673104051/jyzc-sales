package com.sbwork.sales.support;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 拆浏览器复制出来的 curl。不执行命令。
 */
public final class CurlText {

    private CurlText() {
    }

    public static List<String> tokenize(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("请粘贴 curl");
        }
        if (raw.length() > 512 * 1024) {
            throw new IllegalArgumentException("curl 太长");
        }
        String text = raw.charAt(0) == '\uFEFF' ? raw.substring(1) : raw;
        return text.contains("^\"") ? tokenizeCmd(text) : tokenizeBash(text);
    }

    public static boolean hasHeader(Map<String, String> headers, String name) {
        for (String key : headers.keySet()) {
            if (key.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    public static void putHeader(Map<String, String> headers, String header) {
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

    public static boolean is(String token, String... names) {
        for (String name : names) {
            if (name.equalsIgnoreCase(token)) {
                return true;
            }
        }
        return false;
    }

    public static String required(List<String> tokens, int index, String flag) {
        if (index >= tokens.size()) {
            throw new IllegalArgumentException(flag + " 后面没有值");
        }
        return tokens.get(index);
    }

    public static boolean hostPath(String url, String hostSuffix, String path) {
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
        String actual = rest.substring(slash);
        boolean hostOk = host.equals(hostSuffix) || host.endsWith("." + hostSuffix);
        return hostOk && path.equals(actual);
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
}
