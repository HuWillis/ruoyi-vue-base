package com.ruoyi.common.util.json.databind;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import java.io.IOException;

/**
 * 按生成字段的声明类型读取字典编码，避免 Jackson 截断小数、合并前导零或把数字转换为布尔值。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public final class DictCodeDeserializer extends JsonDeserializer<Object> implements ContextualDeserializer {

    /** 标量类型或集合的元素类型，实例按属性隔离。 */
    private final Class<?> target;

    /**
     * 供 Jackson 创建尚未绑定字段的实例。
     *
     * @since 1.0.0
     */
    public DictCodeDeserializer() {
        this(null);
    }

    /** 绑定后不再修改类型，允许 Jackson 缓存。 */
    private DictCodeDeserializer(Class<?> target) {
        this.target = target;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext context, BeanProperty property) {
        JavaType type = property.getType();
        return new DictCodeDeserializer((type.isCollectionLikeType() ? type.getContentType() : type).getRawClass());
    }

    /**
     * 仅接受与目标类型规范文本一致的编码。
     *
     * @param parser JSON 输入
     * @param context 当前属性的反序列化上下文
     * @return 无损转换的整数或布尔值
     * @throws IOException 类型不匹配、格式错误或数值越界
     * @since 1.0.0
     */
    @Override
    public Object deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String code = parser.getText();
        if (target == Boolean.class) {
            if ("true".equals(code) || "false".equals(code)) {
                return Boolean.valueOf(code);
            }
        } else if (parser.hasToken(JsonToken.VALUE_NUMBER_INT) || parser.hasToken(JsonToken.VALUE_STRING)) {
            try {
                Number value;
                if (target == Integer.class) {
                    value = Integer.valueOf(code);
                } else if (target == Short.class) {
                    value = Short.valueOf(code);
                } else if (target == Byte.class) {
                    value = Byte.valueOf(code);
                } else {
                    throw InvalidFormatException.from(parser, "字典字段类型不受支持", code, target);
                }
                if (code.equals(value.toString())) {
                    return value;
                }
            } catch (NumberFormatException ex) {
                throw InvalidFormatException.from(parser, "字典编码格式错误或超出字段范围", code, target);
            }
        }
        throw InvalidFormatException.from(parser, "字典编码与字段类型不匹配", code, target);
    }
}
