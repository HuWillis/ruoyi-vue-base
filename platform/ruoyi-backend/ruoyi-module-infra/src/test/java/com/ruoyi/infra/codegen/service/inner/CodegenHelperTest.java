package com.ruoyi.infra.codegen.service.inner;

import com.google.common.collect.ImmutableList;
import com.ruoyi.framework.excel.core.convert.JsonConvert;
import com.ruoyi.framework.excel.core.convert.MultiDictConvert;
import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link CodegenHelper} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CodegenHelperTest {

    /**
     * 代码生成辅助类。
     *
     * @since 1.0.0
     */
    private final CodegenHelper codegenHelper = new CodegenHelper();

    /**
     * 验证 isCollection 的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testIsCollection() {
        assertTrue(codegenHelper.isCollection(column("String", "checkbox")));
        assertTrue(codegenHelper.isCollection(column("Integer", "checkbox")));
        assertTrue(codegenHelper.isCollection(column("Long", "checkbox")));
        assertFalse(codegenHelper.isCollection(column("Boolean", "checkbox")));
        assertFalse(codegenHelper.isCollection(column("String", "select")));
        assertTrue(codegenHelper.isLongCollection(column("Long", "checkbox")));
        assertFalse(codegenHelper.isLongCollection(column("Integer", "checkbox")));
    }

    /**
     * 核对 hasCollection 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testHasCollection() {
        CodegenColumnDO collection = column("String", "checkbox").setDictType("system_user_sex")
                .setListOperation(true).setListOperationResult(true).setCreateOperation(true);
        CodegenColumnDO scalar = column("String", "input");
        assertTrue(codegenHelper.hasCollection(ImmutableList.of(scalar, collection)));
        assertFalse(codegenHelper.hasCollection(Collections.singletonList(scalar)));
        assertTrue(codegenHelper.hasCollectionListCondition(ImmutableList.of(scalar, collection)));
        assertFalse(codegenHelper.hasCollectionListCondition(ImmutableList.of(column("String", "checkbox"))));
        assertTrue(codegenHelper.hasCollectionDictListResult(Collections.singletonList(collection)));
        assertTrue(codegenHelper.hasSubCollectionDictListResult(
                ImmutableList.of(Collections.singletonList(scalar), Collections.singletonList(collection))));
        // 表单中的集合字段
        assertEquals(Collections.singletonList(collection), codegenHelper.getCollectionFormColumns(ImmutableList.of(scalar, collection)));
        assertTrue(codegenHelper.hasCollectionFormColumn(Collections.singletonList(collection)));
        assertFalse(codegenHelper.hasCollectionFormColumn(ImmutableList.of(column("String", "checkbox"))));
        assertTrue(codegenHelper.hasSubCollectionFormColumn(
                ImmutableList.of(Collections.singletonList(scalar), Collections.singletonList(collection))));
    }

    /**
     * 核对 type 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testType() {
        assertEquals("List<String>", codegenHelper.getJavaType(column("String", "checkbox")));
        assertEquals("List<Long>", codegenHelper.getJavaType(column("Long", "checkbox")));
        assertEquals("String", codegenHelper.getJavaType(column("String", "input")));
        assertEquals("string[]", codegenHelper.getCollectionTsType(column("String", "checkbox")));
        assertEquals("number[]", codegenHelper.getCollectionTsType(column("Integer", "checkbox")));
        // Long：前端使用字符串表示元素，接口返回的安全范围内的 Long 仍为 number
        assertEquals("(number | string)[]", codegenHelper.getCollectionTsType(column("Long", "checkbox")));
    }

    /**
     * 验证 excel 的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testExcel() {
        CodegenColumnDO dict = column("Integer", "checkbox").setDictType("system_user_sex")
                .setListOperationResult(true).setCreateOperation(true);
        CodegenColumnDO noDict = column("Long", "checkbox").setDictType("").setListOperationResult(true);
        // 设置字典：MultiDictConvert 双向转换；未设置字典：JsonConvert 仅导出
        assertEquals("MultiDictConvert", codegenHelper.getExcelConverter(dict));
        assertEquals("JsonConvert", codegenHelper.getExcelConverter(noDict));
        assertNull(codegenHelper.getExcelConverter(column("String", "input")));
        // 不同场景的转换器
        List<CodegenColumnDO> columns = ImmutableList.of(dict, noDict, column("String", "input").setCreateOperation(true));
        assertEquals(ImmutableList.of(JsonConvert.class.getName(), MultiDictConvert.class.getName()),
                codegenHelper.getExcelConverterClassNames(columns, CodegenHelper.EXCEL_SCENE_RESP));
        assertEquals(ImmutableList.of(MultiDictConvert.class.getName()),
                codegenHelper.getExcelConverterClassNames(columns, CodegenHelper.EXCEL_SCENE_IMPORT));
    }

    /**
     * 核对 formImport 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testFormImport() {
        CodegenColumnDO id = column("Long", "input").setPrimaryKey(true).setNullable(false).setUpdateOperation(true);
        CodegenColumnDO join = column("Long", "input").setNullable(false).setCreateOperation(true);
        CodegenColumnDO sex = column("Integer", "select").setDictType("system_user_sex").setNullable(true)
                .setCreateOperation(true);
        CodegenColumnDO birthday = column("LocalDateTime", "datetime").setNullable(true).setUpdateOperation(true);
        CodegenColumnDO readonly = column("String", "editor").setNullable(false);
        // 组件：主键不渲染 input；非表单字段不计入
        assertFalse(codegenHelper.hasFormHtmlType(ImmutableList.of(id, readonly), "input"));
        assertFalse(codegenHelper.hasFormHtmlType(ImmutableList.of(id, readonly), "editor"));
        assertTrue(codegenHelper.hasFormHtmlType(ImmutableList.of(id, sex), "select"));
        // 字典、日期
        assertTrue(codegenHelper.hasFormDict(ImmutableList.of(id, sex)));
        assertFalse(codegenHelper.hasFormDict(ImmutableList.of(id, join)));
        assertTrue(codegenHelper.hasFormDateColumn(ImmutableList.of(sex, birthday)));
        assertFalse(codegenHelper.hasFormDateColumn(Collections.singletonList(sex)));
        assertTrue(codegenHelper.hasSubFormDateColumn(ImmutableList.of(Collections.singletonList(sex), Collections.singletonList(birthday))));
        // 必填：主键、非表单字段不计入；排除子表的 join 字段后再判断
        assertTrue(codegenHelper.hasFormRequiredColumn(ImmutableList.of(id, join, sex)));
        List<CodegenColumnDO> formColumns = codegenHelper.excludeColumn(ImmutableList.of(id, join, sex, readonly), join);
        assertEquals(ImmutableList.of(id, sex, readonly), formColumns);
        assertFalse(codegenHelper.hasFormRequiredColumn(formColumns));
    }

    /**
     * 构造测试用的列定义。
     *
     * @param javaType Java 属性类型
     * @param htmlType 显示类型
     * @return 代码生成 column 字段定义
     * @since 1.0.0
     */
    private static CodegenColumnDO column(String javaType, String htmlType) {
        return new CodegenColumnDO().setJavaType(javaType).setHtmlType(htmlType).setPrimaryKey(false)
                .setCreateOperation(false).setUpdateOperation(false)
                .setListOperation(false).setListOperationResult(false);
    }

}
