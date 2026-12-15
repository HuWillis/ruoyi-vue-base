package com.ruoyi.infra.codegen.service.inner;

import cn.hutool.core.io.resource.ResourceUtil;
import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import com.ruoyi.infra.codegen.model.entity.CodegenTableDO;
import com.ruoyi.infra.codegen.model.enums.CodegenFrontTypeEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenTemplateTypeEnum;
import com.baomidou.mybatisplus.annotation.DbType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link CodegenEngine} 的 Vue3 + Vben5 + Antdv Next 单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CodegenEngineVben5AntdvNextTest extends CodegenEngineAbstractTest {

    /**
     * 用于匹配AntdvNext值导入的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern ANTDV_NEXT_VALUE_IMPORT_PATTERN = Pattern.compile(
            "import\\s*\\{([^}]*)}\\s*from\\s*'antdv-next';?", Pattern.DOTALL);
    /**
     * 用于匹配日期范围选择器组件的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern RANGE_PICKER_COMPONENT_PATTERN = Pattern.compile("<RangePicker\\b");
    /**
     * 用于匹配日期范围选择器辅助函数绑定的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern RANGE_PICKER_HELPER_BINDING_PATTERN = Pattern.compile(
            "\\bv-bind\\s*=\\s*([\"'])\\s*getRangePickerDefaultProps\\s*\\(\\s*\\)\\s*\\1");
    /**
     * 用于匹配日期范围选择器辅助函数调用的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern RANGE_PICKER_HELPER_CALL_PATTERN = Pattern.compile(
            "\\bgetRangePickerDefaultProps\\s*\\(\\s*\\)");
    /**
     * 用于匹配日期范围选择器辅助类导入的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern RANGE_PICKER_HELPER_IMPORT_PATTERN = Pattern.compile(
            "import\\s*\\{[^}]*\\bgetRangePickerDefaultProps\\b[^}]*}"
                    + "\\s*from\\s*'#/utils(?:/rangePickerProps)?';?", Pattern.DOTALL);
    /**
     * 用于匹配模式日期范围选择器组件的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern SCHEMA_RANGE_PICKER_COMPONENT_PATTERN = Pattern.compile(
            "\\bcomponent\\s*:\\s*([\"'])RangePicker\\1");
    /**
     * 用于匹配模式日期范围选择器辅助函数展开的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern SCHEMA_RANGE_PICKER_HELPER_SPREAD_PATTERN = Pattern.compile(
            "\\.\\.\\.\\s*getRangePickerDefaultProps\\s*\\(\\s*\\)");

    /**
     * 导入表单路径。
     *
     * @since 1.0.0
     */
    private static final String IMPORT_FORM_PATH =
            "ruoyi-ui-admin-vben/src/views/infra/demo/modules/import-form.vue";
    /**
     * 模式数据路径。
     *
     * @since 1.0.0
     */
    private static final String SCHEMA_DATA_PATH =
            "ruoyi-ui-admin-vben/src/views/infra/demo/data.ts";
    /**
     * 学生联系人子表单的生成路径。
     *
     * @since 1.0.0
     */
    private static final String STUDENT_CONTACT_FORM_PATH =
            "ruoyi-ui-admin-vben/src/views/infra/demo/modules/student-contact-form.vue";
    /**
     * 学生教师关联表单的生成路径。
     *
     * @since 1.0.0
     */
    private static final String STUDENT_TEACHER_FORM_PATH =
            "ruoyi-ui-admin-vben/src/views/infra/demo/modules/student-teacher-form.vue";

    /**
     * 内嵌模式的模板路径集合。
     *
     * @since 1.0.0
     */
    private static final List<String> INNER_TEMPLATE_PATHS = Arrays.asList(
            "codegen/vue3_vben5_antdv_next/general/views/modules/form_sub_inner.vue.vm",
            "codegen/vue3_vben5_antdv_next/general/views/modules/list_sub_inner.vue.vm",
            "codegen/vue3_vben5_antdv_next/schema/views/modules/form_sub_inner.vue.vm",
            "codegen/vue3_vben5_antdv_next/schema/views/modules/list_sub_inner.vue.vm");

    /**
     * 验证 execute 在 schemaMasterNormal 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_schemaMasterNormal() {
        Map<String, String> result = executeMaster(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_SCHEMA.getType(),
                CodegenTemplateTypeEnum.MASTER_NORMAL);

        assertGeneratedCodeCompatibleWithAntdvNext(result);
        assertSchemaRangePickerGenerated(result);
        assertTabsGenerated(result);
    }

    /**
     * 验证 execute 在 schemaMasterErp 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_schemaMasterErp() {
        Map<String, String> result = executeMaster(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_SCHEMA.getType(),
                CodegenTemplateTypeEnum.MASTER_ERP);

        assertGeneratedCodeCompatibleWithAntdvNext(result);
        assertSchemaRangePickerGenerated(result);
        assertTabsGenerated(result);
    }

    /**
     * 验证 execute 在 schemaMasterInner 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_schemaMasterInner() {
        Map<String, String> result = executeMaster(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_SCHEMA.getType(),
                CodegenTemplateTypeEnum.MASTER_INNER);

        assertGeneratedCodeCompatibleWithAntdvNext(result);
        assertSchemaRangePickerGenerated(result);
        assertTabsGenerated(result);
    }

    /**
     * 验证 execute 在 generalTree 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_generalTree() {
        Map<String, String> result = executeTree(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_GENERAL.getType());

        assertGeneratedCodeCompatibleWithAntdvNext(result);
        assertRuleGenerated(result);
        assertComponentGenerated(result, "FormItem");
        assertComponentGenerated(result, "TreeSelect");
    }

    /**
     * 验证 execute 在 generalMasterNormal 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_generalMasterNormal() {
        Map<String, String> result = executeMaster(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_GENERAL.getType(),
                CodegenTemplateTypeEnum.MASTER_NORMAL);

        assertGeneratedCodeCompatibleWithAntdvNext(result);
        assertRuleGenerated(result);
        assertGeneralCrudComponentsGenerated(result);
        assertTabsGenerated(result);
    }

    /**
     * 验证 execute 在 generalMasterNormal_oneToOneJoinColumnOnlySelect 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_generalMasterNormal_oneToOneJoinColumnOnlySelect() {
        Map<String, String> result = executeGeneralMasterNormalWithOneToOneJoinSelect();

        assertGeneratedCodeCompatibleWithAntdvNext(result);
        String content = result.get(STUDENT_TEACHER_FORM_PATH);
        assertNotNull(content, STUDENT_TEACHER_FORM_PATH + "：未生成一对一子表表单");
        assertTrue(content.contains("<Select v-model:value=\"formData.studentId\""),
                STUDENT_TEACHER_FORM_PATH + "：应渲染 join 列的 Select 组件");
        assertTrue(content.contains("<SelectOption"), STUDENT_TEACHER_FORM_PATH + "：应渲染 SelectOption 组件");
        assertRootValueImport(STUDENT_TEACHER_FORM_PATH, content, "\\bSelectOption\\b");
    }

    /**
     * 验证 execute 在 generalMasterNormal_oneToManyJoinColumnOnlySelect 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_generalMasterNormal_oneToManyJoinColumnOnlySelect() {
        Map<String, String> result = executeGeneralMasterNormalWithOneToManyJoinSelect();

        assertGeneratedCodeCompatibleWithAntdvNext(result);
        String content = result.get(STUDENT_CONTACT_FORM_PATH);
        assertNotNull(content, STUDENT_CONTACT_FORM_PATH + "：未生成一对多子表表单");
        assertTrue(content.contains("<VxeTable"), STUDENT_CONTACT_FORM_PATH + "：应生成一对多子表表格");
        assertFalse(content.contains("<VxeColumn field=\"studentId\""),
                STUDENT_CONTACT_FORM_PATH + "：不应生成 join 列");
        assertFalse(content.contains("<Select v-model:value=\"row.studentId\""),
                STUDENT_CONTACT_FORM_PATH + "：不应渲染 join 列的 Select 组件");
        assertFalse(content.contains("<SelectOption"), STUDENT_CONTACT_FORM_PATH + "：不应渲染 SelectOption 组件");
        assertFalse(createRootImportPattern("import\\s*\\{", "\\bSelectOption\\b").matcher(content).find(),
                STUDENT_CONTACT_FORM_PATH + "：不应导入 SelectOption 组件");
    }

    /**
     * 验证 execute 在 generalMasterInner 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_generalMasterInner() {
        Map<String, String> result = executeMaster(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_GENERAL.getType(),
                CodegenTemplateTypeEnum.MASTER_INNER);

        assertGeneratedCodeCompatibleWithAntdvNext(result);
        assertRuleGenerated(result);
        assertGeneralCrudComponentsGenerated(result);
        assertTabsGenerated(result);
    }

    /**
     * 验证 execute 在 generalMasterErp 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_generalMasterErp() {
        Map<String, String> result = executeMaster(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_GENERAL.getType(),
                CodegenTemplateTypeEnum.MASTER_ERP);

        assertGeneratedCodeCompatibleWithAntdvNext(result);
        assertRuleGenerated(result);
        assertGeneralCrudComponentsGenerated(result);
        assertTabsGenerated(result);
    }

    /**
     * 验证 execute 在 oneImportEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_oneImportEnable() {
        // 开启 import 开关
        codegenProperties.setImportEnable(true);
        codegenEngine.initGlobalBindingMap();

        // 调用并断言
        assertImportFormCompatibleWithAntdvNext(
                executeOne(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_SCHEMA.getType()));
        assertImportFormCompatibleWithAntdvNext(
                executeOne(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_GENERAL.getType()));
    }

    /**
     * 验证 innerTemplatesParseAntdvNext 的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testInnerTemplatesParseAntdvNext() {
        INNER_TEMPLATE_PATHS.forEach(path -> {
            String template = ResourceUtil.readUtf8Str(path);
            assertFalse(template.contains("codegen/vue3_vben5_antd/"), path + "：不应引用 Ant Design Vue 模板");
            assertTrue(template.contains("codegen/vue3_vben5_antdv_next/"), path + "：应引用 Antdv Next 模板");
        });
    }

    /**
     * 执行单表代码生成并核对结果。
     *
     * @param frontType 前端模板类型
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private Map<String, String> executeOne(Integer frontType) {
        CodegenTableDO table = getTable("student")
                .setFrontType(frontType)
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        return codegenEngine.execute(DbType.MYSQL, table, getColumnList("student"), null, null);
    }

    /**
     * 执行树。
     *
     * @param frontType 前端模板类型
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private Map<String, String> executeTree(Integer frontType) {
        CodegenTableDO table = getTable("category")
                .setFrontType(frontType)
                .setTemplateType(CodegenTemplateTypeEnum.TREE.getType());
        return codegenEngine.execute(DbType.MYSQL, table, getColumnList("category"), null, null);
    }

    /**
     * 验证一对一关联选择组件的生成结果。
     *
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private Map<String, String> executeGeneralMasterNormalWithOneToOneJoinSelect() {
        return executeGeneralMasterNormalWithJoinSelect("teacher", 200L, false);
    }

    /**
     * 验证一对多关联选择组件的生成结果。
     *
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private Map<String, String> executeGeneralMasterNormalWithOneToManyJoinSelect() {
        return executeGeneralMasterNormalWithJoinSelect("contact", 100L, true);
    }

    /**
     * 验证主子表关联选择组件的生成结果。
     *
     * @param subTableName 子表表名
     * @param subJoinColumnId 子表关联主表的字段编号
     * @param subJoinMany 主表与子表是否一对多
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private Map<String, String> executeGeneralMasterNormalWithJoinSelect(String subTableName,
                                                                         Long subJoinColumnId,
                                                                         boolean subJoinMany) {
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_GENERAL.getType())
                .setTemplateType(CodegenTemplateTypeEnum.MASTER_NORMAL.getType());
        CodegenTableDO subTable = getTable(subTableName)
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(CodegenFrontTypeEnum.VUE3_VBEN5_ANTDV_NEXT_GENERAL.getType())
                .setSubJoinColumnId(subJoinColumnId).setSubJoinMany(subJoinMany);
        List<CodegenColumnDO> subColumns = getColumnList(subTableName);
        // 稀疏场景：join 列是唯一的 select，避免其它 select 掩盖 join 列对导入判定的影响。
        subColumns.forEach(column -> {
            if (subJoinColumnId.equals(column.getCodegenColumnId())) {
                column.setHtmlType("select");
                column.setDictType("");
            } else if ("select".equals(column.getHtmlType())) {
                column.setHtmlType("input");
            }
        });
        return codegenEngine.execute(DbType.MYSQL, table, getColumnList("student"),
                Collections.singletonList(subTable), Collections.singletonList(subColumns));
    }

    /**
     * 执行主表。
     *
     * @param frontType 前端模板类型
     * @param templateType 模版类型
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private Map<String, String> executeMaster(Integer frontType, CodegenTemplateTypeEnum templateType) {
        CodegenTableDO table = getTable("student")
                .setFrontType(frontType)
                .setTemplateType(templateType.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        // 准备参数（子表）
        CodegenTableDO contactTable = getTable("contact")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(frontType)
                .setSubJoinColumnId(100L).setSubJoinMany(true);
        List<CodegenColumnDO> contactColumns = getColumnList("contact");
        // 准备参数（班主任）
        CodegenTableDO teacherTable = getTable("teacher")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(frontType)
                .setSubJoinColumnId(200L).setSubJoinMany(false);
        List<CodegenColumnDO> teacherColumns = getColumnList("teacher");

        return codegenEngine.execute(DbType.MYSQL, table, columns,
                Arrays.asList(contactTable, teacherTable), Arrays.asList(contactColumns, teacherColumns));
    }

    /**
     * 检查生成代码对AntdvNext组件接口的兼容性。
     *
     * @param result 处理结果
     * @since 1.0.0
     */
    private static void assertGeneratedCodeCompatibleWithAntdvNext(Map<String, String> result) {
        assertTrue(result.values().stream().anyMatch(content -> content.contains("from 'antdv-next")),
                "生成结果应使用 antdv-next");
        result.forEach((filePath, content) -> {
            assertFalse(content.contains("ant-design-vue"), filePath + "：不应使用 ant-design-vue");
            assertFalse(content.contains("antdv-next/es/"), filePath + "：不应使用未导出的 antdv-next 深层路径");
            assertFalse(content.contains("<Form.Item"), filePath + "：不应使用 Form.Item");
            assertFalse(content.contains("</Form.Item>"), filePath + "：不应使用 Form.Item");
            assertRootValueImportsSorted(filePath, content);
            assertRootValueImportMatchesUsage(filePath, content,
                    "\\bDateRangePicker\\s+as\\s+RangePicker\\b", "<RangePicker\\b", "RangePicker");
            assertRootValueImportMatchesUsage(filePath, content,
                    "\\bFormItem\\b", "<FormItem\\b", "FormItem");
            assertRootValueImportMatchesUsage(filePath, content,
                    "\\bSelectOption\\b", "<SelectOption\\b", "SelectOption");
            assertRootValueImportMatchesUsage(filePath, content,
                    "\\bTabPane\\b", "<TabPane\\b", "TabPane");
            assertRootValueImportMatchesUsage(filePath, content,
                    "\\bTabs\\b", "<Tabs\\b", "Tabs");
            assertRootTypeImportMatchesUsage(filePath, content,
                    "\\bRule\\b", "\\bRule\\b", "Rule");
            assertRangePickerHelperImportMatchesUsage(filePath, content);
            if (filePath.endsWith(".vue")) {
                assertRangePickerHelperBindingMatchesComponent(filePath, content);
            } else if (filePath.endsWith(".ts")) {
                assertSchemaRangePickerHelperMatchesComponent(filePath, content);
            }
        });
    }

    /**
     * 检查导入表单对AntdvNext组件接口的兼容性。
     *
     * @param result 处理结果
     * @since 1.0.0
     */
    private static void assertImportFormCompatibleWithAntdvNext(Map<String, String> result) {
        assertGeneratedCodeCompatibleWithAntdvNext(result);
        String content = result.get(IMPORT_FORM_PATH);
        assertNotNull(content, IMPORT_FORM_PATH + "：未生成导入表单");
        assertTrue(content.contains("<Upload"), IMPORT_FORM_PATH + "：应生成 Upload 组件");
        assertRootValueImport(IMPORT_FORM_PATH, content, "\\bUpload\\b");
        assertTrue(content.contains("beforeUpload(file: File)"), IMPORT_FORM_PATH + "：上传参数应使用原生 File 类型");
        assertFalse(content.contains("UploadFile"), IMPORT_FORM_PATH + "：不应使用上传列表项类型 UploadFile");
        assertFalse(content.contains("as unknown as File"), IMPORT_FORM_PATH + "：不应通过双重断言转换上传文件");
        assertFalse(content.contains("FileType"), IMPORT_FORM_PATH + "：不应继续使用旧 FileType");
    }

    /**
     * 检查是否生成预期的标签页。
     *
     * @param result 处理结果
     * @since 1.0.0
     */
    private static void assertTabsGenerated(Map<String, String> result) {
        assertComponentGenerated(result, "Tabs");
        assertComponentGenerated(result, "TabPane");
    }

    /**
     * 核对通用增删改查页面的组件产物。
     *
     * @param result 处理结果
     * @since 1.0.0
     */
    private static void assertGeneralCrudComponentsGenerated(Map<String, String> result) {
        assertComponentGenerated(result, "FormItem");
        assertComponentGenerated(result, "RangePicker");
        assertComponentGenerated(result, "SelectOption");
    }

    /**
     * 核对生成的表单校验规则。
     *
     * @param result 处理结果
     * @since 1.0.0
     */
    private static void assertRuleGenerated(Map<String, String> result) {
        assertTrue(result.values().stream().map(CodegenEngineVben5AntdvNextTest::removeAntdvNextRootImports)
                        .anyMatch(content -> Pattern.compile("\\bRule\\b").matcher(content).find()),
                "生成结果应包含 Rule 类型校验规则");
    }

    /**
     * 核对表单配置中生成的范围选择器。
     *
     * @param result 处理结果
     * @since 1.0.0
     */
    private static void assertSchemaRangePickerGenerated(Map<String, String> result) {
        String content = result.get(SCHEMA_DATA_PATH);
        assertNotNull(content, SCHEMA_DATA_PATH + "：未生成 Schema 配置");
        long componentCount = countMatches(SCHEMA_RANGE_PICKER_COMPONENT_PATTERN, content);
        assertTrue(componentCount > 0, SCHEMA_DATA_PATH + "：应生成 RangePicker 组件配置");
    }

    /**
     * 核对目标组件是否已生成。
     *
     * @param result 处理结果
     * @param component 组件
     * @since 1.0.0
     */
    private static void assertComponentGenerated(Map<String, String> result, String component) {
        assertTrue(result.values().stream().anyMatch(content -> content.contains("<" + component)),
                "生成结果应包含 " + component + " 组件");
    }

    /**
     * 核对根模块的值导入是否被使用。
     *
     * @param filePath 文件路径
     * @param content 内容
     * @param expectedImportRegex 预期导入正则表达式
     * @param usageRegex 匹配引用位置的正则表达式
     * @param bindingName 绑定变量名
     * @since 1.0.0
     */
    private static void assertRootValueImportMatchesUsage(String filePath, String content,
                                                           String expectedImportRegex, String usageRegex,
                                                           String bindingName) {
        assertRootImportMatchesUsage(filePath, content, "import\\s*\\{", expectedImportRegex,
                usageRegex, bindingName);
    }

    /**
     * 核对根模块的类型导入是否被使用。
     *
     * @param filePath 文件路径
     * @param content 内容
     * @param expectedImportRegex 预期导入正则表达式
     * @param usageRegex 匹配引用位置的正则表达式
     * @param bindingName 绑定变量名
     * @since 1.0.0
     */
    private static void assertRootTypeImportMatchesUsage(String filePath, String content,
                                                          String expectedImportRegex, String usageRegex,
                                                          String bindingName) {
        assertRootImportMatchesUsage(filePath, content, "import\\s+type\\s*\\{", expectedImportRegex,
                usageRegex, bindingName);
    }

    /**
     * 核对根模块导入与实际引用是否一致。
     *
     * @param filePath 文件路径
     * @param content 内容
     * @param importPrefix 导入前缀
     * @param expectedImportRegex 预期导入正则表达式
     * @param usageRegex 匹配引用位置的正则表达式
     * @param bindingName 绑定变量名
     * @since 1.0.0
     */
    private static void assertRootImportMatchesUsage(String filePath, String content, String importPrefix,
                                                      String expectedImportRegex, String usageRegex,
                                                      String bindingName) {
        boolean imported = createRootImportPattern(importPrefix, expectedImportRegex).matcher(content).find();
        boolean used = Pattern.compile(usageRegex).matcher(removeAntdvNextRootImports(content)).find();
        assertEquals(used, imported, filePath + "：" + bindingName + (used ? " 缺少合法根导入" : " 存在孤立根导入"));
    }

    /**
     * 移除AntdvNext根模块导入以检查剩余引用。
     *
     * @param content 内容
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String removeAntdvNextRootImports(String content) {
        Pattern pattern = Pattern.compile("import\\s+(?:type\\s+)?\\{[^}]*}\\s*from\\s*'antdv-next';?",
                Pattern.DOTALL);
        return pattern.matcher(content).replaceAll("");
    }

    /**
     * 核对根节点值导入。
     *
     * @param filePath 文件路径
     * @param content 内容
     * @param expectedRegex 预期正则表达式
     * @since 1.0.0
     */
    private static void assertRootValueImport(String filePath, String content, String expectedRegex) {
        assertRootImport(filePath, content, "import\\s*\\{", expectedRegex);
    }

    /**
     * 检查根模块导入值的排列顺序。
     *
     * @param filePath 文件路径
     * @param content 内容
     * @since 1.0.0
     */
    private static void assertRootValueImportsSorted(String filePath, String content) {
        Matcher matcher = ANTDV_NEXT_VALUE_IMPORT_PATTERN.matcher(content);
        while (matcher.find()) {
            List<String> actual = Arrays.stream(matcher.group(1).split(","))
                    .map(String::trim)
                    .filter(item -> !item.isEmpty())
                    .map(item -> item.replaceFirst("^.*\\s+as\\s+", ""))
                    .collect(Collectors.toList());
            List<String> expected = actual.stream().sorted(String.CASE_INSENSITIVE_ORDER).collect(Collectors.toList());
            assertEquals(expected, actual, filePath + "：antdv-next 命名导入未按 natural 顺序排列");
        }
    }

    /**
     * 检查范围选择器的辅助函数导入与使用是否匹配。
     *
     * @param filePath 文件路径
     * @param content 内容
     * @since 1.0.0
     */
    private static void assertRangePickerHelperImportMatchesUsage(String filePath, String content) {
        boolean imported = RANGE_PICKER_HELPER_IMPORT_PATTERN.matcher(content).find();
        boolean called = RANGE_PICKER_HELPER_CALL_PATTERN.matcher(content).find();
        assertEquals(called, imported,
                filePath + "：getRangePickerDefaultProps() 调用与导入不一致");
    }

    /**
     * 检查范围选择器辅助函数与组件绑定是否一致。
     *
     * @param filePath 文件路径
     * @param content 内容
     * @since 1.0.0
     */
    private static void assertRangePickerHelperBindingMatchesComponent(String filePath, String content) {
        long componentCount = countMatches(RANGE_PICKER_COMPONENT_PATTERN, content);
        long bindingCount = countMatches(RANGE_PICKER_HELPER_BINDING_PATTERN, content);
        assertEquals(componentCount, bindingCount,
                filePath + "：RangePicker 与 getRangePickerDefaultProps() 绑定数量不一致");
    }

    /**
     * 核对范围选择器配置使用的辅助函数。
     *
     * @param filePath 文件路径
     * @param content 内容
     * @since 1.0.0
     */
    private static void assertSchemaRangePickerHelperMatchesComponent(String filePath, String content) {
        long componentCount = countMatches(SCHEMA_RANGE_PICKER_COMPONENT_PATTERN, content);
        long helperSpreadCount = countMatches(SCHEMA_RANGE_PICKER_HELPER_SPREAD_PATTERN, content);
        assertEquals(componentCount, helperSpreadCount,
                filePath + "：Schema RangePicker 与 getRangePickerDefaultProps() 展开数量不一致");
    }

    /**
     * 统计目标文本的匹配次数。
     *
     * @param pattern 匹配模式
     * @param content 内容
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    private static long countMatches(Pattern pattern, String content) {
        Matcher matcher = pattern.matcher(content);
        long count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    /**
     * 核对根节点导入。
     *
     * @param filePath 文件路径
     * @param content 内容
     * @param importPrefix 导入前缀
     * @param expectedRegex 预期正则表达式
     * @since 1.0.0
     */
    private static void assertRootImport(String filePath, String content, String importPrefix, String expectedRegex) {
        Pattern pattern = createRootImportPattern(importPrefix, expectedRegex);
        assertTrue(pattern.matcher(content).find(), filePath + "：缺少合法的 antdv-next 根导入 " + expectedRegex);
    }

    /**
     * 创建根节点导入匹配模式。
     *
     * @param importPrefix 导入前缀
     * @param expectedRegex 预期正则表达式
     * @return 匹配根模块导入语句的正则表达式
     * @since 1.0.0
     */
    private static Pattern createRootImportPattern(String importPrefix, String expectedRegex) {
        return Pattern.compile(importPrefix + "[^}]*" + expectedRegex
                + "[^}]*}\\s*from\\s*'antdv-next';?", Pattern.DOTALL);
    }

}
