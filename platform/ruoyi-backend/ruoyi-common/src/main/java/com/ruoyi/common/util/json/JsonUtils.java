package com.ruoyi.common.util.json;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.util.json.databind.TimestampLocalDateTimeDeserializer;
import com.ruoyi.common.util.json.databind.TimestampLocalDateTimeSerializer;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * JSON 工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class JsonUtils {

    /**
     * 在 Java 对象和 JSON 数据间进行转换。
     *
     * @since 1.0.0
     */
    @Getter
    private static ObjectMapper objectMapper = buildObjectMapper();

    /**
     * 构建对象数据访问接口。
     *
     * @return 对象数据访问接口
     * @since 1.0.0
     */
    private static ObjectMapper buildObjectMapper() {
        SimpleModule simpleModule = new JavaTimeModule()
                // 解决 LocalDateTime 的序列化
                .addSerializer(LocalDateTime.class, TimestampLocalDateTimeSerializer.INSTANCE)
                .addDeserializer(LocalDateTime.class, TimestampLocalDateTimeDeserializer.INSTANCE);
        return JsonMapper.builder()
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .defaultPropertyInclusion(JsonInclude.Value.construct(JsonInclude.Include.NON_NULL, JsonInclude.Include.NON_NULL))
                .addModule(simpleModule)
                .build();
    }

    /**
     * 初始化 objectMapper 属性。
     *
     * <p>
     * 通过这样的方式，使用 Spring 创建的 ObjectMapper Bean
     *
     * @param objectMapper ObjectMapper 对象
     * @since 1.0.0
     */
    public static void init(ObjectMapper objectMapper) {
        JsonUtils.objectMapper = objectMapper;
    }

    /**
     * 转换为JSON字符串。
     *
     * @param object 目标对象
     * @return 处理后的字符串
     * @since 1.0.0
     */
    @SneakyThrows
    public static String toJsonString(Object object) {
        return objectMapper.writeValueAsString(object);
    }

    /**
     * 将对象序列化为JSON字节数组。
     *
     * @param object 目标对象
     * @return 序列化后的JSON字节数组
     * @since 1.0.0
     */
    @SneakyThrows
    public static byte[] toJsonByte(Object object) {
        return objectMapper.writeValueAsBytes(object);
    }

    /**
     * 将对象序列化为带缩进的JSON文本。
     *
     * @param object 目标对象
     * @return 处理后的字符串
     * @since 1.0.0
     */
    @SneakyThrows
    public static String toJsonPrettyString(Object object) {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
    }

    /**
     * 将 JSON 反序列化为指定类型的对象。
     *
     * @param <T> 数据类型
     * @param text 文本
     * @param clazz 目标类型
     * @return 反序列化后的目标对象，无结果时为 null
     * @since 1.0.0
     */
    public static <T> T parseObject(String text, Class<T> clazz) {
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        try {
            return objectMapper.readValue(text, clazz);
        } catch (JacksonException e) {
            log.error("json parse err,json:{}", text, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 将 JSON 反序列化为指定类型的对象。
     *
     * @param <T> 数据类型
     * @param text 文本
     * @param path 路径
     * @param clazz 目标类型
     * @return 反序列化后的目标对象，无结果时为 null
     * @since 1.0.0
     */
    public static <T> T parseObject(String text, String path, Class<T> clazz) {
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        try {
            JsonNode treeNode = objectMapper.readTree(text);
            JsonNode pathNode = treeNode.path(path);
            return objectMapper.readValue(pathNode.toString(), clazz);
        } catch (JacksonException e) {
            log.error("json parse err,json:{}", text, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 将 JSON 反序列化为指定类型的对象。
     *
     * @param <T> 数据类型
     * @param text 文本
     * @param type 类型
     * @return 反序列化后的目标对象，无结果时为 null
     * @since 1.0.0
     */
    public static <T> T parseObject(String text, Type type) {
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        try {
            return objectMapper.readValue(text, objectMapper.getTypeFactory().constructType(type));
        } catch (JacksonException e) {
            log.error("json parse err,json:{}", text, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 将 JSON 反序列化为指定类型的对象。
     *
     * @param <T> 数据类型
     * @param text 文本
     * @param type 类型
     * @return 反序列化后的目标对象，无结果时为 null
     * @since 1.0.0
     */
    public static <T> T parseObject(byte[] text, Type type) {
        if (ArrayUtil.isEmpty(text)) {
            return null;
        }
        try {
            return objectMapper.readValue(text, objectMapper.getTypeFactory().constructType(type));
        } catch (IOException e) {
            log.error("json parse err,json:{}", text, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 将字符串解析成指定类型的对象。
     * <p>
     * 使用 {@link #parseObject(String, Class)} 时，在@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS) 的场景下，
     * 如果 text 没有 class 属性，则会报错。此时，使用这个方法，可以解决。
     *
     * @param <T> 数据类型
     * @param text 字符串
     * @param clazz 类型
     * @return 对象
     * @since 1.0.0
     */
    public static <T> T parseObject2(String text, Class<T> clazz) {
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        return JSONUtil.toBean(text, clazz);
    }

    /**
     * 将 JSON 反序列化为指定类型的对象。
     *
     * @param <T> 数据类型
     * @param bytes 字节数组
     * @param clazz 目标类型
     * @return 反序列化后的目标对象，无结果时为 null
     * @since 1.0.0
     */
    public static <T> T parseObject(byte[] bytes, Class<T> clazz) {
        if (ArrayUtil.isEmpty(bytes)) {
            return null;
        }
        try {
            return objectMapper.readValue(bytes, clazz);
        } catch (IOException e) {
            log.error("json parse err,json:{}", bytes, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 将 JSON 反序列化为指定类型的对象。
     *
     * @param <T> 数据类型
     * @param text 文本
     * @param typeReference 包含泛型信息的目标类型
     * @return 反序列化后的目标对象
     * @since 1.0.0
     */
    public static <T> T parseObject(String text, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(text, typeReference);
        } catch (JacksonException e) {
            log.error("json parse err,json:{}", text, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 解析 JSON 字符串成指定类型的对象，如果解析失败，则返回 null。
     *
     * @param <T> 数据类型
     * @param text 字符串
     * @param typeReference 类型引用
     * @return 指定类型的对象
     * @since 1.0.0
     */
    public static <T> T parseObjectQuietly(String text, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(text, typeReference);
        } catch (JacksonException e) {
            return null;
        }
    }

    /**
     * 解析 JSON 字符串成 Map，空字符串或解析失败返回 null。
     *
     * @param text JSON 字符串
     * @return Map 对象
     * @since 1.0.0
     */
    public static Map<String, Object> parseMap(String text) {
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        try {
            return objectMapper.readValue(text, new TypeReference<Map<String, Object>>() {});
        } catch (JacksonException e) {
            return null;
        }
    }

    /**
     * 解析 JSON 字符串成指定类型的对象，如果解析失败，则返回 null。
     *
     * @param <T> 数据类型
     * @param text 字符串
     * @param clazz 类型
     * @return 指定类型的对象
     * @since 1.0.0
     */
    public static <T> T parseObjectQuietly(String text, Class<T> clazz) {
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        try {
            return objectMapper.readValue(text, clazz);
        } catch (JacksonException e) {
            return null;
        }
    }

    /**
     * 将 JSON 数组解析为指定类型的元素列表。
     *
     * @param <T> 数据类型
     * @param text 文本
     * @param clazz 目标类型
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T> List<T> parseArray(String text, Class<T> clazz) {
        if (StrUtil.isEmpty(text)) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(text, objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (JacksonException e) {
            log.error("json parse err,json:{}", text, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 将 JSON 数组解析为指定类型的元素列表。
     *
     * @param <T> 数据类型
     * @param text 文本
     * @param path 路径
     * @param clazz 目标类型
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T> List<T> parseArray(String text, String path, Class<T> clazz) {
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        try {
            JsonNode treeNode = objectMapper.readTree(text);
            JsonNode pathNode = treeNode.path(path);
            return objectMapper.readValue(pathNode.toString(), objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (JacksonException e) {
            log.error("json parse err,json:{}", text, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 将 JSON 解析为可遍历的节点树。
     *
     * @param text 文本
     * @return JSON根节点
     * @since 1.0.0
     */
    public static JsonNode parseTree(String text) {
        try {
            return objectMapper.readTree(text);
        } catch (JacksonException e) {
            log.error("json parse err,json:{}", text, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 将 JSON 解析为可遍历的节点树。
     *
     * @param text 文本
     * @return JSON根节点
     * @since 1.0.0
     */
    public static JsonNode parseTree(byte[] text) {
        try {
            return objectMapper.readTree(text);
        } catch (IOException e) {
            log.error("json parse err,json:{}", text, e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 解析 JSON 字符串成 JsonNode，空字符串或解析失败返回 null。
     *
     * @param text JSON 字符串
     * @return JsonNode 对象
     * @since 1.0.0
     */
    public static JsonNode parseTreeQuietly(String text) {
        if (StrUtil.isEmpty(text)) {
            return null;
        }
        try {
            return objectMapper.readTree(text);
        } catch (JacksonException e) {
            return null;
        }
    }

    /**
     * 获取文本。
     *
     * @param node 流程节点
     * @param fieldName 字段名
     * @return 文本，未匹配时为 null
     * @since 1.0.0
     */
    public static String getText(JsonNode node, String fieldName) {
        if (node == null) {
            return null;
        }
        JsonNode value = node.get(fieldName);
        return value != null && !value.isNull() ? value.asText() : null;
    }

    /**
     * 判断是否为JSON文本。
     *
     * @param text 文本
     * @return 符合“JSON文本”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isJson(String text) {
        return JSONUtil.isTypeJSON(text);
    }

    /**
     * 判断字符串是否为 JSON 类型的字符串。
     *
     * @param str 字符串
     * @return 字符串为 JSON 类型的字符串时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isJsonObject(String str) {
        return JSONUtil.isTypeJSONObject(str);
    }

    /**
     * 将 Object 转换为目标类型。
     *
     * <p>
     * 避免先转 jsonString 再 parseObject 的性能损耗
     *
     * @param <T> 数据类型
     * @param obj 源对象（可以是 Map、POJO 等）
     * @param clazz 目标类型
     * @return 转换后的对象
     * @since 1.0.0
     */
    public static <T> T convertObject(Object obj, Class<T> clazz) {
        if (obj == null) {
            return null;
        }
        if (clazz.isInstance(obj)) {
            return clazz.cast(obj);
        }
        return objectMapper.convertValue(obj, clazz);
    }

    /**
     * 将 Object 转换为目标类型（支持泛型）
     *
     * @param <T> 数据类型
     * @param obj 源对象
     * @param typeReference 目标类型引用
     * @return 转换后的对象
     * @since 1.0.0
     */
    public static <T> T convertObject(Object obj, TypeReference<T> typeReference) {
        if (obj == null) {
            return null;
        }
        return objectMapper.convertValue(obj, typeReference);
    }

    /**
     * 将 Object 转换为 List 类型。
     *
     * <p>
     * 避免先转 jsonString 再 parseArray 的性能损耗
     *
     * @param <T> 数据类型
     * @param obj 源对象（可以是 List、数组等）
     * @param clazz 目标元素类型
     * @return 转换后的 List
     * @since 1.0.0
     */
    public static <T> List<T> convertList(Object obj, Class<T> clazz) {
        if (obj == null) {
            return new ArrayList<>();
        }
        return objectMapper.convertValue(obj, objectMapper.getTypeFactory().constructCollectionType(List.class, clazz));
    }

}
