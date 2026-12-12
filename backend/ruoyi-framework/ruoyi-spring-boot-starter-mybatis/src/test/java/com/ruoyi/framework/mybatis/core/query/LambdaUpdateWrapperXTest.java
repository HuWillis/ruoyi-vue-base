package com.ruoyi.framework.mybatis.core.query;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import lombok.Data;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link LambdaUpdateWrapperX} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class LambdaUpdateWrapperXTest {

    /**
     * 初始化表格信息。
     *
     * @since 1.0.0
     */
    @BeforeAll
    public static void initTableInfo() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), TestDO.class);
    }

    /**
     * 验证 setNullIfAbsent 在 value 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testSetNullIfAbsent_value() {
        // 调用：字段值为 null 时，追加空值更新
        LambdaUpdateWrapperX<TestDO> query = new LambdaUpdateWrapperX<TestDO>()
                .setNullIfAbsent(TestDO::getName, null);

        assertTrue(query.getSqlSet().startsWith("name="));
        assertEquals(1, query.getParamNameValuePairs().size());
        assertTrue(query.getParamNameValuePairs().containsValue(null));

        // 调用，并断言：非 null 值不追加更新，空字符串、空集合、0 和 false 同样保留
        for (Object value : new Object[]{"name", "", Collections.emptyList(), 0, false}) {
            query = new LambdaUpdateWrapperX<TestDO>().setNullIfAbsent(TestDO::getName, value);
            assertNull(query.getSqlSet());
            assertTrue(query.getParamNameValuePairs().isEmpty());
        }
    }

    /**
     * 验证 setNullIfAbsent 在 entity 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testSetNullIfAbsent_entity() {
        TestDO entity = new TestDO();
        entity.setId(7L);
        entity.setName("保留原值");

        LambdaUpdateWrapperX<TestDO> query = new LambdaUpdateWrapperX<TestDO>()
                .eq(TestDO::getId, entity.getId())
                .setNullIfAbsent(entity, TestDO::getName, TestDO::getDescription);

        // 断言：仅清空指定的 null 字段，非 null 字段不追加更新
        assertTrue(query.getSqlSet().startsWith("description="));
        assertFalse(query.getSqlSet().contains("name="));
        // 断言：实体只提供字段值，WHERE 条件仍由显式 eq 指定
        assertTrue(query.getSqlSegment().contains("id ="));
        assertNull(query.getEntity());
        assertEquals(2, query.getParamNameValuePairs().size());
        assertTrue(query.getParamNameValuePairs().containsValue(7L));
        assertTrue(query.getParamNameValuePairs().containsValue(null));
    }

    /**
     * 供 LambdaUpdateWrapperXTest 验证数据对象行为的测试类型，映射表 {@code test_update_data}。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    @TableName("test_update_data")
    private static class TestDO {

        /**
         * 编号。
         *
         * @since 1.0.0
         */
        private Long id;
        /**
         * 名称。
         *
         * @since 1.0.0
         */
        private String name;
        /**
         * 说明。
         *
         * @since 1.0.0
         */
        private String description;
    }

}
