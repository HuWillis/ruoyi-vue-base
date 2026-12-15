package com.ruoyi.infra.codegen.service.inner;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import com.ruoyi.infra.codegen.model.entity.CodegenTableDO;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.config.rules.IColumnType;
import org.apache.ibatis.type.JdbcType;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;

import java.util.Collections;
import java.util.List;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomLongId;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证 CodegenBuilder 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CodegenBuilderTest extends BaseMockitoUnitTest {

    /**
     * 代码生成构建器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private CodegenBuilder codegenBuilder;

    /**
     * 核对 buildTable 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildTable() {
        TableInfo tableInfo = mock(TableInfo.class);
        when(tableInfo.getName()).thenReturn("system_user");
        when(tableInfo.getComment()).thenReturn("用户");

        CodegenTableDO table = codegenBuilder.buildTable(tableInfo);
        assertEquals("system_user", table.getTableName());
        assertEquals("用户", table.getTableComment());
        assertEquals("system", table.getModuleName());
        assertEquals("user", table.getBusinessName());
        assertEquals("User", table.getClassName());
        assertEquals("用户", table.getClassComment());
    }

    /**
     * 验证 buildColumns 的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildColumns() {
        Long tableId = randomLongId();
        TableField tableField = mock(TableField.class);
        List<TableField> tableFields = Collections.singletonList(tableField);
        TableField.MetaInfo metaInfo = mock(TableField.MetaInfo.class);
        when(tableField.getMetaInfo()).thenReturn(metaInfo);
        when(metaInfo.getJdbcType()).thenReturn(JdbcType.BIGINT);
        when(tableField.getComment()).thenReturn("编号");
        when(tableField.isKeyFlag()).thenReturn(true);
        IColumnType columnType = mock(IColumnType.class);
        when(tableField.getColumnType()).thenReturn(columnType);
        when(columnType.getType()).thenReturn("Long");
        when(tableField.getName()).thenReturn("id2");
        when(tableField.getPropertyName()).thenReturn("id");

        List<CodegenColumnDO> columns = codegenBuilder.buildColumns(tableId, tableFields);
        assertEquals(1, columns.size());
        CodegenColumnDO column = columns.get(0);
        assertEquals(tableId, column.getTableId());
        assertEquals("id2", column.getColumnName());
        assertEquals("BIGINT", column.getDataType());
        assertEquals("编号", column.getColumnComment());
        assertFalse(column.getNullable());
        assertTrue(column.getPrimaryKey());
        assertEquals(1, column.getOrdinalPosition());
        assertEquals("Long", column.getJavaType());
        assertEquals("id", column.getJavaField());
        assertNull(column.getDictType());
        assertNotNull(column.getExample());
        assertFalse(column.getCreateOperation());
        assertTrue(column.getUpdateOperation());
        assertFalse(column.getListOperation());
        assertEquals("=", column.getListOperationCondition());
        assertTrue(column.getListOperationResult());
        assertEquals("input", column.getHtmlType());
    }

    /**
     * 验证 sanitizeComment 的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testSanitizeComment() {
        // 1. null / 空字符串：原样返回
        assertNull(codegenBuilder.sanitizeComment(null));
        assertEquals("", codegenBuilder.sanitizeComment(""));
        // 2. 无英文引号：原样返回
        assertEquals("无引号注释", codegenBuilder.sanitizeComment("无引号注释"));
        // 3. 含英文双引号：替换为中文左双引号
        assertEquals("含“双“引号", codegenBuilder.sanitizeComment("含\"双\"引号"));
        // 4. 含英文单引号：替换为中文左单引号
        assertEquals("含‘单‘引号", codegenBuilder.sanitizeComment("含'单'引号"));
        // 5. 双 / 单引号混合
        assertEquals("“混‘搭“‘", codegenBuilder.sanitizeComment("\"混'搭\"'"));
    }

}
