package com.ruoyi.common.util.json.databind;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;

import java.io.IOException;

/**
 * Long 序列化规则。
 * <p>
 * 会将超长 long 值转换为 string，解决前端 JavaScript 最大安全整数是 2^53-1 的问题
 *
 * @author HuWillis
 * @since 1.0.0
 */
@JacksonStdImpl
public class NumberSerializer extends com.fasterxml.jackson.databind.ser.std.NumberSerializer {

    /**
     * 前端能够精确表示的最大安全整数。
     *
     * @since 1.0.0
     */
    private static final long MAX_SAFE_INTEGER = 9007199254740991L;
    /**
     * 前端能够精确表示的最小安全整数。
     *
     * @since 1.0.0
     */
    private static final long MIN_SAFE_INTEGER = -9007199254740991L;

    /**
     * 共享的编号序列化器。
     *
     * @since 1.0.0
     */
    public static final NumberSerializer INSTANCE = new NumberSerializer(Number.class);

    /**
     * 创建 NumberSerializer 实例并初始化原始类型。
     *
     * @param rawType 原始类型
     * @since 1.0.0
     */
    public NumberSerializer(Class<? extends Number> rawType) {
        super(rawType);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void serialize(Number value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        // 超出范围 序列化位字符串
        if (value.longValue() > MIN_SAFE_INTEGER && value.longValue() < MAX_SAFE_INTEGER) {
            super.serialize(value, gen, serializers);
        } else {
            gen.writeString(value.toString());
        }
    }
}
