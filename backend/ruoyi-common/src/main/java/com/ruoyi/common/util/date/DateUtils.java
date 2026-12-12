package com.ruoyi.common.util.date;

import cn.hutool.core.date.LocalDateTimeUtil;

import java.time.*;
import java.util.Calendar;
import java.util.Date;

/**
 * 时间工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class DateUtils {

    /**
     * 时区 - 默认。
     *
     * @since 1.0.0
     */
    public static final String TIME_ZONE_DEFAULT = "GMT+8";

    /**
     * 秒转换成毫秒。
     *
     * @since 1.0.0
     */
    public static final long SECOND_MILLIS = 1000;

    /**
     * 精确到日期的格式模板。
     *
     * @since 1.0.0
     */
    public static final String FORMAT_YEAR_MONTH_DAY = "yyyy-MM-dd";

    /**
     * 精确到秒的日期时间格式模板。
     *
     * @since 1.0.0
     */
    public static final String FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND = "yyyy-MM-dd HH:mm:ss";

    /**
     * 整点格式：分钟固定输出 00，例如 2026-01-01 08:00。
     *
     * @since 1.0.0
     */
    public static final String FORMAT_YEAR_MONTH_DAY_HOUR = "yyyy-MM-dd HH:00";

    /**
     * 将 LocalDateTime 转换成 Date。
     *
     * @param date 日期
     * @return LocalDateTime
     * @since 1.0.0
     */
    public static Date of(LocalDateTime date) {
        if (date == null) {
            return null;
        }
        // 将此日期时间与时区相结合以创建 ZonedDateTime
        ZonedDateTime zonedDateTime = date.atZone(ZoneId.systemDefault());
        // 本地时间线 LocalDateTime 到即时时间线 Instant 时间戳
        Instant instant = zonedDateTime.toInstant();
        // UTC时间(世界协调时间,UTC + 00:00)转北京(北京,UTC + 8:00)时间
        return Date.from(instant);
    }

    /**
     * 将 Date 转换成 LocalDateTime。
     *
     * @param date 日期
     * @return LocalDateTime
     * @since 1.0.0
     */
    public static LocalDateTime of(Date date) {
        if (date == null) {
            return null;
        }
        // 转为时间戳
        Instant instant = date.toInstant();
        // UTC时间(世界协调时间,UTC + 00:00)转北京(北京,UTC + 8:00)时间
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }

    /**
     * 在基准时间上增加指定时长。
     *
     * @param duration 执行时长
     * @return 增加指定时长后的时间
     * @since 1.0.0
     */
    public static Date addTime(Duration duration) {
        return new Date(System.currentTimeMillis() + duration.toMillis());
    }

    /**
     * 判断是否为已过期。
     *
     * @param time 时间
     * @return 符合“已过期”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isExpired(LocalDateTime time) {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(time);
    }

    /**
     * 创建指定时间。
     *
     * @param year 年
     * @param month 月
     * @param day 日
     * @return 指定时间
     * @since 1.0.0
     */
    public static Date buildTime(int year, int month, int day) {
        return buildTime(year, month, day, 0, 0, 0);
    }

    /**
     * 创建指定时间。
     *
     * @param year 年
     * @param month 月
     * @param day 日
     * @param hour 小时
     * @param minute 分钟
     * @param second 秒
     * @return 指定时间
     * @since 1.0.0
     */
    public static Date buildTime(int year, int month, int day,
                                 int hour, int minute, int second) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month - 1);
        calendar.set(Calendar.DAY_OF_MONTH, day);
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, second);
        calendar.set(Calendar.MILLISECOND, 0); // 一般情况下，都是 0 毫秒
        return calendar.getTime();
    }

    /**
     * 取候选值中的最大值。
     *
     * @param a 第一个输入值
     * @param b 第二个输入值
     * @return 候选项中的最大值
     * @since 1.0.0
     */
    public static Date max(Date a, Date b) {
        if (a == null) {
            return b;
        }
        if (b == null) {
            return a;
        }
        return a.compareTo(b) > 0 ? a : b;
    }

    /**
     * 取候选值中的最大值。
     *
     * @param a 第一个输入值
     * @param b 第二个输入值
     * @return 候选项中的最大值
     * @since 1.0.0
     */
    public static LocalDateTime max(LocalDateTime a, LocalDateTime b) {
        if (a == null) {
            return b;
        }
        if (b == null) {
            return a;
        }
        return a.isAfter(b) ? a : b;
    }

    /**
     * 是否今天。
     *
     * @param date 日期
     * @return 是否
     * @since 1.0.0
     */
    public static boolean isToday(LocalDateTime date) {
        return LocalDateTimeUtil.isSameDay(date, LocalDateTime.now());
    }

    /**
     * 是否昨天。
     *
     * @param date 日期
     * @return 是否
     * @since 1.0.0
     */
    public static boolean isYesterday(LocalDateTime date) {
        return LocalDateTimeUtil.isSameDay(date, LocalDateTime.now().minusDays(1));
    }

}
