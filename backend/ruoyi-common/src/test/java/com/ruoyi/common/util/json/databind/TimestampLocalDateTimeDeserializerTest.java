package com.ruoyi.common.util.json.databind;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link TimestampLocalDateTimeDeserializer} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TimestampLocalDateTimeDeserializerTest {

    /**
     * 对象数据访问接口。
     *
     * @since 1.0.0
     */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        SimpleModule module = new SimpleModule();
        module.addDeserializer(LocalDateTime.class, TimestampLocalDateTimeDeserializer.INSTANCE);
        MAPPER.registerModule(module);
    }

    /**
     * 解析测试输入的内容。
     *
     * @param json JSON文本
     * @return 测试输入的内容
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private LocalDateTime parse(String json) throws Exception {
        return MAPPER.readValue(json, LocalDateTime.class);
    }

    /**
     * 核对 epochMilliNumber 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testEpochMilliNumber() throws Exception {
        // 1700000000000 = 2023-11-14T22:13:20Z（本地时区换算后）
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(1700000000000L),
                ZoneId.systemDefault());
        assertEquals(expected, parse("1700000000000"));
    }

    /**
     * 核对 epochMilliString 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testEpochMilliString() throws Exception {
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(1700000000000L),
                ZoneId.systemDefault());
        assertEquals(expected, parse("\"1700000000000\""));
    }

    /**
     * 核对 spaceFormat 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSpaceFormat() throws Exception {
        assertEquals(LocalDateTime.of(2026, 9, 11, 8, 0, 0), parse("\"2026-09-11 08:00:00\""));
    }

    /**
     * 核对 spaceFormatWithMillis 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSpaceFormatWithMillis() throws Exception {
        assertEquals(LocalDateTime.of(2026, 9, 11, 8, 0, 0, 123000000), parse("\"2026-09-11 08:00:00.123\""));
    }

    /**
     * 核对 isoLocal 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testIsoLocal() throws Exception {
        assertEquals(LocalDateTime.of(2026, 9, 11, 8, 0, 0), parse("\"2026-09-11T08:00:00\""));
    }

    /**
     * 核对 isoLocalWithNanos 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testIsoLocalWithNanos() throws Exception {
        assertEquals(LocalDateTime.of(2026, 9, 11, 8, 0, 0, 123456789),
                parse("\"2026-09-11T08:00:00.123456789\""));
    }

    /**
     * 核对 isoWithOffset 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testIsoWithOffset() throws Exception {
        // 前端 Date 对象序列化：带 Z（UTC）。2026-09-11T00:00:00Z 换算到系统时区
        LocalDateTime expected = OffsetDateTime.parse("2026-09-11T00:00:00Z")
                .atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        assertEquals(expected, parse("\"2026-09-11T00:00:00Z\""));
    }

    /**
     * 核对 isoWithOffsetMillis 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testIsoWithOffsetMillis() throws Exception {
        // JSON.stringify(Date) 实际产物：带毫秒 + Z（无 value-format 的 Date 对象控件提交格式）
        LocalDateTime expected = OffsetDateTime.parse("2026-09-11T00:00:00.000Z")
                .atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        assertEquals(expected, parse("\"2026-09-11T00:00:00.000Z\""));
    }

    /**
     * 核对 isoWithOffsetPlus 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testIsoWithOffsetPlus() throws Exception {
        // 带 +08:00 时区偏移的形式
        LocalDateTime expected = OffsetDateTime.parse("2026-09-11T08:00:00.000+08:00")
                .atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        assertEquals(expected, parse("\"2026-09-11T08:00:00.000+08:00\""));
    }

    /**
     * 核对 dateOnly 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testDateOnly() throws Exception {
        assertEquals(LocalDateTime.of(2026, 9, 11, 0, 0, 0), parse("\"2026-09-11\""));
    }

    /**
     * 核对 isoWithNegativeOffsetAndMillis 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testIsoWithNegativeOffsetAndMillis() throws Exception {
        LocalDateTime expected = OffsetDateTime.parse("2026-09-11T23:30:00.123-05:30")
                .atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime();
        assertEquals(expected, parse("\"2026-09-11T23:30:00.123-05:30\""));
    }

    /**
     * 核对 zeroAndNegativeEpochMilli 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testZeroAndNegativeEpochMilli() throws Exception {
        for (long millis : new long[]{0L, -1L}) {
            LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(millis),
                    ZoneId.systemDefault());
            assertEquals(expected, parse(Long.toString(millis)));
            assertEquals(expected, parse("\"" + millis + "\""));
        }
    }

    /**
     * 核对 surroundingWhitespace 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testSurroundingWhitespace() throws Exception {
        assertEquals(LocalDateTime.of(2026, 9, 11, 8, 0, 0), parse("\" 2026-09-11 08:00:00 \""));
    }

    /**
     * 验证 nullAndEmpty 的空值结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testNullAndEmpty() throws Exception {
        assertNull(parse("null"));
        assertNull(parse("\"\""));
        assertNull(parse("\"   \""));
    }

    /**
     * 核对 hutoolDateFormats 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testHutoolDateFormats() throws Exception {
        assertEquals(LocalDateTime.of(2026, 9, 11, 0, 0), parse("\"2026/09/11\""));
        assertEquals(LocalDateTime.of(2026, 9, 11, 8, 0), parse("\"2026/09/11 08:00:00\""));
    }

    /**
     * 验证 invalidThrows 在异常分支抛出 Exception。
     *
     * @since 1.0.0
     */
    @Test
    public void testInvalidThrows() {
        assertThrows(Exception.class, () -> parse("\"not-a-date\""));
    }

}
