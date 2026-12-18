package com.sbwork.sales.support;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 把小红书返回的发布时间文字估成时间。抓取时刻作为「现在」。
 */
public final class XhsPublishTime {

    public static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    public static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final Pattern MINUTE = Pattern.compile("^(\\d+)\\s*分钟前$");
    private static final Pattern HOUR = Pattern.compile("^(\\d+)\\s*小时前$");
    private static final Pattern DAY = Pattern.compile("^(\\d+)\\s*天前$");
    private static final Pattern FULL_DATE = Pattern.compile("^(\\d{4})-(\\d{1,2})-(\\d{1,2})(?:\\s+(\\d{1,2}):(\\d{2}))?$");
    private static final Pattern MONTH_DAY = Pattern.compile("^(\\d{1,2})-(\\d{1,2})(?:\\s+(\\d{1,2}):(\\d{2}))?$");
    private static final Pattern CLOCK = Pattern.compile("^(\\d{1,2}):(\\d{2})$");

    private XhsPublishTime() {
    }

    public static Date parse(String text, Date now) {
        if (text == null || now == null) {
            return null;
        }
        String value = text.trim();
        if (value.isEmpty()) {
            return null;
        }
        ZonedDateTime base = now.toInstant().atZone(ZONE);
        if ("刚刚".equals(value)) {
            return now;
        }
        Matcher matcher = MINUTE.matcher(value);
        if (matcher.matches()) {
            return Date.from(base.minusMinutes(Long.parseLong(matcher.group(1))).toInstant());
        }
        matcher = HOUR.matcher(value);
        if (matcher.matches()) {
            return Date.from(base.minusHours(Long.parseLong(matcher.group(1))).toInstant());
        }
        matcher = DAY.matcher(value);
        if (matcher.matches()) {
            return Date.from(base.minusDays(Long.parseLong(matcher.group(1))).toInstant());
        }
        if (value.startsWith("今天")) {
            return atClock(base.toLocalDate().atStartOfDay(ZONE), value.substring(2).trim());
        }
        if (value.startsWith("昨天")) {
            return atClock(base.minusDays(1).toLocalDate().atStartOfDay(ZONE), value.substring(2).trim());
        }
        if (value.startsWith("前天")) {
            return atClock(base.minusDays(2).toLocalDate().atStartOfDay(ZONE), value.substring(2).trim());
        }
        matcher = FULL_DATE.matcher(value);
        if (matcher.matches()) {
            return Date.from(build(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)), matcher.group(4), matcher.group(5)).toInstant());
        }
        matcher = MONTH_DAY.matcher(value);
        if (matcher.matches()) {
            int month = Integer.parseInt(matcher.group(1));
            int day = Integer.parseInt(matcher.group(2));
            ZonedDateTime parsed = build(base.getYear(), month, day, matcher.group(3), matcher.group(4));
            if (parsed.isAfter(base.plusDays(1))) {
                parsed = build(base.getYear() - 1, month, day, matcher.group(3), matcher.group(4));
            }
            return Date.from(parsed.toInstant());
        }
        return null;
    }

    public static String label(Date time) {
        if (time == null) {
            return "";
        }
        return time.toInstant().atZone(ZONE).format(LABEL);
    }

    private static Date atClock(ZonedDateTime dayStart, String clock) {
        Matcher matcher = CLOCK.matcher(clock);
        if (!matcher.matches()) {
            return Date.from(dayStart.toInstant());
        }
        return Date.from(dayStart.withHour(Integer.parseInt(matcher.group(1)))
                .withMinute(Integer.parseInt(matcher.group(2)))
                .toInstant());
    }

    private static ZonedDateTime build(int year, int month, int day, String hour, String minute) {
        int h = hour == null ? 0 : Integer.parseInt(hour);
        int m = minute == null ? 0 : Integer.parseInt(minute);
        return ZonedDateTime.of(year, month, day, h, m, 0, 0, ZONE);
    }
}
