package com.sbwork.sales.support;

/**
 * 监控池和评论上的视频平台。库里存短码，页面显示中文。
 */
public final class VideoPlatform {

    public static final String DY = "dy";
    public static final String KS = "ks";

    private VideoPlatform() {
    }

    /**
     * 空值按抖音处理，兼容补字段前的旧数据。
     */
    public static String normalize(String platform) {
        if (platform == null) {
            return DY;
        }
        String text = platform.trim().toLowerCase();
        if (text.isEmpty()) {
            return DY;
        }
        return text;
    }

    public static boolean isKs(String platform) {
        return KS.equals(normalize(platform));
    }

    public static String label(String platform) {
        String code = normalize(platform);
        if (KS.equals(code)) {
            return "快手";
        }
        if (DY.equals(code)) {
            return "抖音";
        }
        return code;
    }

    public static String commentCurlPlatform(String curl) {
        String text = curl == null ? "" : curl.toLowerCase();
        if (text.contains("kuaishou.com") && text.contains("/rest/v/photo/comment/list")) {
            return KS;
        }
        if (text.contains("douyin.com") && text.contains("/aweme/v1/web/comment/list")) {
            return DY;
        }
        throw new IllegalArgumentException("只接受抖音或快手的评论列表 curl");
    }

    public static String collectionCurlPlatform(String curl) {
        String text = curl == null ? "" : curl.toLowerCase();
        if (text.contains("kuaishou.com") && text.contains("/rest/v/collect/list")) {
            return KS;
        }
        if (text.contains("douyin.com") && text.contains("/aweme/v1/web/aweme/listcollection")) {
            return DY;
        }
        throw new IllegalArgumentException("只接受抖音或快手的收藏列表 curl");
    }
}
