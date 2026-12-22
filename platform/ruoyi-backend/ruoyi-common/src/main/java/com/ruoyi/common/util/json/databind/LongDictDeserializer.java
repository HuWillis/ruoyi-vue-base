package com.ruoyi.common.util.json.databind;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import java.io.IOException;

/**
 * 只接受可无损往返的 Long 字典编码，防止不同字符串被反序列化为同一个数值。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class LongDictDeserializer extends JsonDeserializer<Long> {

    /**
     * 兼容整数和规范十进制字符串，保留超出 JavaScript 安全整数范围的精度。
     *
     * @param parser JSON 输入
     * @param context 反序列化上下文
     * @return 字典编码
     * @throws IOException 编码格式错误或超出 Long 范围
     * @since 1.0.0
     */
    @Override
    public Long deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String code = parser.getText();
        if (parser.hasToken(JsonToken.VALUE_NUMBER_INT) || parser.hasToken(JsonToken.VALUE_STRING)) {
            try {
                Long value = Long.valueOf(code);
                if (value.toString().equals(code)) {
                    return value;
                }
            } catch (NumberFormatException ex) {
                throw InvalidFormatException.from(parser, "字典编码不是有效的 Long 整数", code, Long.class);
            }
        }
        throw InvalidFormatException.from(parser, "字典编码不能无损转换为 Long", code, Long.class);
    }
}
