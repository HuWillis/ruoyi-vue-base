package com.ruoyi.common.util.json.databind;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证同一请求中标量与集合按各自声明的类型无损读取编码。
 *
 * @author HuWillis
 * @since 1.0.0
 */
class DictCodeDeserializerTest {

    /** 复用映射器，验证属性级反序列化器缓存不会串用类型。 */
    private final ObjectMapper mapper = new ObjectMapper();

    /** 模拟生成的保存字段。 */
    static class Codes {
        /** 单选字节编码。 */
        @JsonDeserialize(using = DictCodeDeserializer.class)
        public Byte level;

        /** 多选短整数编码。 */
        @JsonDeserialize(contentUsing = DictCodeDeserializer.class)
        public List<Short> groups;

        /** 布尔字典只接受标准布尔编码。 */
        @JsonDeserialize(using = DictCodeDeserializer.class)
        public Boolean flag;
    }

    /** 数字和字符串在边界处应得到相同编码，布尔值不受数值类型影响。 */
    @Test
    void readBoundaries() throws IOException {
        Codes codes = mapper.readValue("{\"level\":-128,\"groups\":[\"-32768\",32767],\"flag\":\"true\"}", Codes.class);
        assertEquals(Byte.MIN_VALUE, codes.level);
        assertEquals(Arrays.asList(Short.MIN_VALUE, Short.MAX_VALUE), codes.groups);
        assertEquals(Boolean.TRUE, codes.flag);
        Codes other = mapper.readValue("{\"level\":\"127\",\"flag\":false}", Codes.class);
        assertEquals(Byte.MAX_VALUE, other.level);
        assertEquals(Boolean.FALSE, other.flag);
    }

    /** 禁止小数截断、越界、非规范编码与隐式布尔转换。 */
    @Test
    void rejectLossyCoercions() {
        for (String field : Arrays.asList("\"level\":128", "\"level\":\"-129\"", "\"level\":1.9",
                "\"groups\":[-32769]", "\"groups\":[\"32768\"]", "\"groups\":[\"001\"]",
                "\"flag\":0", "\"flag\":\"1\"", "\"flag\":\"TRUE\"")) {
            assertThrows(InvalidFormatException.class, () -> mapper.readValue("{" + field + "}", Codes.class), field);
        }
    }
}
