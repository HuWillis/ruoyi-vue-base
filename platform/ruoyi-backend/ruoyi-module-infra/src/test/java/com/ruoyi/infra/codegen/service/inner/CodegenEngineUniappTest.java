package com.ruoyi.infra.codegen.service.inner;

import com.google.common.collect.ImmutableList;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import com.ruoyi.infra.codegen.model.entity.CodegenTableDO;
import com.ruoyi.infra.codegen.model.enums.CodegenFrontTypeEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenTemplateTypeEnum;
import com.baomidou.mybatisplus.annotation.DbType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link CodegenEngine} 的 Vue3 Admin Uniapp + Wot UI 单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CodegenEngineUniappTest extends CodegenEngineAbstractTest {

    /**
     * 验证 execute 生成的单表结构。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_one() {
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertResult(result, "/vue3_admin_uniapp_one");
    }

    /**
     * 验证 execute 在 dictSearch 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_dictSearch() {
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");

        // 调用并断言数字、布尔字典
        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        String searchForm = result.get("ruoyi-ui-admin-uniapp/src/pages-infra/demo/components/search-form.vue");
        assertFalse(searchForm.contains("<wd-radio"));
        assertTrue(searchForm.contains("all-option"));
        assertTrue(searchForm.contains(":columns=\"getIntDictOptions(DICT_TYPE.SYSTEM_USER_SEX)\""));
        assertTrue(searchForm.contains(":columns=\"getBoolDictOptions(DICT_TYPE.INFRA_BOOLEAN_STRING)\""));

        // 调用并断言字符串字典
        columns.stream().filter(column -> "sex".equals(column.getJavaField())).findFirst().orElseThrow(NoSuchElementException::new)
                .setJavaType("String");
        result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        searchForm = result.get("ruoyi-ui-admin-uniapp/src/pages-infra/demo/components/search-form.vue");
        assertTrue(searchForm.contains(":columns=\"getStrDictOptions(DICT_TYPE.SYSTEM_USER_SEX)\""));
        assertTrue(searchForm.contains("sex: undefined as string | undefined,"));
    }

    /**
     * 验证 execute 生成的树形结构。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_tree() {
        CodegenTableDO table = getTable("category")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setTemplateType(CodegenTemplateTypeEnum.TREE.getType());
        List<CodegenColumnDO> columns = getColumnList("category");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertResult(result, "/vue3_admin_uniapp_tree");
    }

    /**
     * 验证 execute 在 semantics 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_semantics() {
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        columns.stream().filter(column -> "memo".equals(column.getJavaField())).findFirst().orElseThrow(NoSuchElementException::new)
                .setJavaType("Float").setHtmlType("input");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        String api = result.get("ruoyi-ui-admin-uniapp/src/api/infra/demo/index.ts");
        assertTrue(api.contains("birthday: number"));
        assertTrue(api.contains("createTime?: number"));
        assertTrue(api.contains("memo: number"));
        assertFalse(api.contains("createTime?: Date"));
        String form = result.get("ruoyi-ui-admin-uniapp/src/pages-infra/demo/form/index.vue");
        assertTrue(form.contains("v-model=\"formData.memo\""));
        assertTrue(form.contains(":precision=\"2\""));
        String detail = result.get("ruoyi-ui-admin-uniapp/src/pages-infra/demo/detail/index.vue");
        assertTrue(detail.contains("type=\"danger\""));
        assertFalse(detail.contains("type=\"error\""));
    }

    /**
     * 验证 execute 在 stringPrimaryKey 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_stringPrimaryKey() {
        // 准备主表
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setTemplateType(CodegenTemplateTypeEnum.MASTER_ERP.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        columns.stream().filter(CodegenColumnDO::getPrimaryKey).findFirst().orElseThrow(NoSuchElementException::new).setJavaType("String");
        // 准备子表
        CodegenTableDO contactTable = getTable("contact")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setSubJoinColumnId(100L).setSubJoinMany(true);
        List<CodegenColumnDO> contactColumns = getColumnList("contact");
        contactColumns.stream().filter(CodegenColumnDO::getPrimaryKey).findFirst().orElseThrow(NoSuchElementException::new).setJavaType("String");
        contactColumns.stream().filter(column -> Objects.equals(column.getCodegenColumnId(), 100L))
                .findFirst().orElseThrow(NoSuchElementException::new).setJavaType("String");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns,
                Collections.singletonList(contactTable), Collections.singletonList(contactColumns));
        String api = result.get("ruoyi-ui-admin-uniapp/src/api/infra/demo/index.ts");
        assertTrue(api.contains("return http.post<string>('/infra/student/create', data)"));
        assertTrue(api.contains("studentId: string"));
        assertTrue(api.contains("getStudentContact(id: string)"));
        assertTrue(api.contains("deleteStudentContact(id: string)"));
        String detail = result.get("ruoyi-ui-admin-uniapp/src/pages-infra/demo/detail/index.vue");
        assertFalse(detail.contains("Number(props.id)"));
        String subForm = result.get("ruoyi-ui-admin-uniapp/src/pages-infra/demo/student-contact/form/index.vue");
        assertTrue(subForm.contains("id?: string"));
        assertTrue(subForm.contains("studentId: string"));
    }

    /**
     * 验证 execute 在 treeSearch 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_treeSearch() {
        CodegenTableDO table = getTable("category")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setTemplateType(CodegenTemplateTypeEnum.TREE.getType());
        List<CodegenColumnDO> columns = getColumnList("category");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        String index = result.get("ruoyi-ui-admin-uniapp/src/pages-infra/demo/index.vue");
        assertTrue(index.contains("currentParentId.value === 0\n  ? list.value"));
        assertFalse(index.contains("list.value.filter"));
        String breadcrumb = result.get("ruoyi-ui-admin-uniapp/src/pages-infra/demo/components/breadcrumb.vue");
        assertTrue(breadcrumb.contains("modelValue: number"));
        assertFalse(breadcrumb.contains("TreeValue"));
    }

    /**
     * 验证 execute 在异常分支抛出 ServiceException。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_duplicateErpSymbol() {
        // 准备主表
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setTemplateType(CodegenTemplateTypeEnum.MASTER_ERP.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        // 准备两个归一化名称相同的子表
        CodegenTableDO crmItemTable = getTable("contact").setModuleName("crm").setClassName("CrmOrderItem")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setSubJoinColumnId(100L).setSubJoinMany(true);
        CodegenTableDO erpItemTable = getTable("contact").setModuleName("erp").setClassName("ErpOrderItem")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setSubJoinColumnId(100L).setSubJoinMany(true);
        List<CodegenColumnDO> crmItemColumns = getColumnList("contact");
        List<CodegenColumnDO> erpItemColumns = getColumnList("contact");

        ServiceException exception = assertThrows(ServiceException.class,
                () -> codegenEngine.execute(DbType.MYSQL, table, columns,
                        Arrays.asList(crmItemTable, erpItemTable), Arrays.asList(crmItemColumns, erpItemColumns)));
        assertTrue(exception.getMessage().contains("主子表规范化类名(OrderItem)重复"));
    }

    /**
     * 验证 execute 在异常分支抛出 ServiceException。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_duplicateMasterSymbol() {
        // 准备主表
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.MASTER_NORMAL.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        // 准备两个规范化名称相同的子表
        CodegenTableDO crmItemTable = getTable("contact").setModuleName("crm").setClassName("CrmOrderItem")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()).setSubJoinColumnId(100L).setSubJoinMany(true);
        CodegenTableDO erpItemTable = getTable("contact").setModuleName("erp").setClassName("ErpOrderItem")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()).setSubJoinColumnId(100L).setSubJoinMany(true);
        List<CodegenColumnDO> crmItemColumns = getColumnList("contact");
        List<CodegenColumnDO> erpItemColumns = getColumnList("contact");

        // 调用并断言
        ServiceException exception = assertThrows(ServiceException.class,
                () -> codegenEngine.execute(DbType.MYSQL, table, columns,
                        Arrays.asList(crmItemTable, erpItemTable), Arrays.asList(crmItemColumns, erpItemColumns)));
        assertTrue(exception.getMessage().contains("主子表规范化类名(OrderItem)重复"));
    }

    /**
     * 验证 execute 在 duplicateMasterFieldNormal 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_duplicateMasterFieldNormal() {
        testExecute_duplicateMasterField(CodegenTemplateTypeEnum.MASTER_NORMAL);
    }

    /**
     * 验证 execute 在 duplicateMasterFieldInner 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_duplicateMasterFieldInner() {
        testExecute_duplicateMasterField(CodegenTemplateTypeEnum.MASTER_INNER);
    }

    /**
     * 验证 execute 在 duplicateMasterFieldWithMainNormal 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_duplicateMasterFieldWithMainNormal() {
        testExecute_duplicateMasterFieldWithMain(CodegenTemplateTypeEnum.MASTER_NORMAL);
    }

    /**
     * 验证 execute 在 duplicateMasterFieldWithMainInner 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_duplicateMasterFieldWithMainInner() {
        testExecute_duplicateMasterFieldWithMain(CodegenTemplateTypeEnum.MASTER_INNER);
    }

    /**
     * 验证 execute 在 duplicateMasterFieldErp 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_duplicateMasterFieldErp() {
        // 准备主表
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setTemplateType(CodegenTemplateTypeEnum.MASTER_ERP.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        // 准备属性名同为 items 的子表：Item 一对多、Items 一对一
        CodegenTableDO crmItemTable = getTable("contact").setModuleName("crm").setClassName("CrmItem")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()).setSubJoinColumnId(100L).setSubJoinMany(true);
        CodegenTableDO erpItemsTable = getTable("contact").setModuleName("erp").setClassName("ErpItems")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()).setSubJoinColumnId(100L).setSubJoinMany(false);

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns,
                Arrays.asList(crmItemTable, erpItemsTable),
                Arrays.asList(getColumnList("contact"), getColumnList("contact")));
        assertTrue(result.containsKey("ruoyi-ui-admin-uniapp/src/pages-infra/demo/item/form/index.vue"));
        assertTrue(result.containsKey("ruoyi-ui-admin-uniapp/src/pages-infra/demo/items/form/index.vue"));
    }

    /**
     * 验证 registerGeneratedSource 在异常分支抛出 IllegalStateException。
     *
     * @since 1.0.0
     */
    @Test
    public void testRegisterGeneratedSource_duplicatePath() {
        Map<String, String> generatedSources = new HashMap<>();
        Map<String, Object> bindingMap = new HashMap<>();
        bindingMap.put("subIndex", 0);
        CodegenEngine.registerGeneratedSource(generatedSources, "same.vue", "form_sub.vm", bindingMap);
        bindingMap.put("subIndex", 1);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> CodegenEngine.registerGeneratedSource(generatedSources, "same.vue", "form_sub.vm", bindingMap));
        assertTrue(exception.getMessage().contains("生成文件路径重复：same.vue"));
        assertTrue(exception.getMessage().contains("form_sub.vm[subIndex=0]"));
        assertTrue(exception.getMessage().contains("form_sub.vm[subIndex=1]"));
    }

    /**
     * 验证 execute 在 masterNormal 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_masterNormal() {
        testExecute_master(CodegenTemplateTypeEnum.MASTER_NORMAL, "/vue3_admin_uniapp_master_normal");
    }

    /**
     * 验证 execute 在 masterInner 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_masterInner() {
        testExecute_master(CodegenTemplateTypeEnum.MASTER_INNER, "/vue3_admin_uniapp_master_inner");
    }

    /**
     * 验证 execute 在 masterErp 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_masterErp() {
        testExecute_master(CodegenTemplateTypeEnum.MASTER_ERP, "/vue3_admin_uniapp_master_erp");
    }

    /**
     * 验证 execute 在异常分支抛出 ServiceException。
     *
     * @param templateType 模版类型
     * @since 1.0.0
     */
    private void testExecute_duplicateMasterField(CodegenTemplateTypeEnum templateType) {
        // 准备主表
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(templateType.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        // 准备属性名同为 items 的子表：Item 一对多、Items 一对一
        CodegenTableDO crmItemTable = getTable("contact").setModuleName("crm").setClassName("CrmItem")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()).setSubJoinColumnId(100L).setSubJoinMany(true);
        CodegenTableDO erpItemsTable = getTable("contact").setModuleName("erp").setClassName("ErpItems")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()).setSubJoinColumnId(100L).setSubJoinMany(false);
        List<CodegenColumnDO> crmItemColumns = getColumnList("contact");
        List<CodegenColumnDO> erpItemsColumns = getColumnList("contact");

        // 调用并断言
        ServiceException exception = assertThrows(ServiceException.class,
                () -> codegenEngine.execute(DbType.MYSQL, table, columns,
                        Arrays.asList(crmItemTable, erpItemsTable), Arrays.asList(crmItemColumns, erpItemsColumns)));
        assertTrue(exception.getMessage().contains("主子表属性名(items)重复"));
    }

    /**
     * 验证 execute 在异常分支抛出 ServiceException。
     *
     * @param templateType 模版类型
     * @since 1.0.0
     */
    private void testExecute_duplicateMasterFieldWithMain(CodegenTemplateTypeEnum templateType) {
        // 准备主表
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(templateType.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        columns.stream().filter(column -> "memo".equals(column.getJavaField())).findFirst().orElseThrow(NoSuchElementException::new)
                .setJavaField("items");
        // 准备一对多子表 Item，生成属性名 items
        CodegenTableDO itemTable = getTable("contact").setModuleName("crm").setClassName("CrmItem")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()).setSubJoinColumnId(100L).setSubJoinMany(true);

        // 调用并断言
        ServiceException exception = assertThrows(ServiceException.class,
                () -> codegenEngine.execute(DbType.MYSQL, table, columns,
                        Collections.singletonList(itemTable), ImmutableList.of(getColumnList("contact"))));
        assertTrue(exception.getMessage().contains("主子表属性名(items)重复"));
    }

    /**
     * 验证 execute 在 master 场景下的成立条件。
     *
     * @param templateType 模版类型
     * @param path 路径
     * @since 1.0.0
     */
    private void testExecute_master(CodegenTemplateTypeEnum templateType, String path) {
        // 准备主表
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setTemplateType(templateType.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        // 准备一对多子表
        CodegenTableDO contactTable = getTable("contact")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setSubJoinColumnId(100L).setSubJoinMany(true);
        List<CodegenColumnDO> contactColumns = getColumnList("contact");
        // 准备一对一子表
        CodegenTableDO teacherTable = getTable("teacher")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(CodegenFrontTypeEnum.VUE3_ADMIN_UNIAPP_WOT.getType())
                .setSubJoinColumnId(200L).setSubJoinMany(false);
        List<CodegenColumnDO> teacherColumns = getColumnList("teacher");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns,
                Arrays.asList(contactTable, teacherTable), Arrays.asList(contactColumns, teacherColumns));
        assertResult(result, path);
        if (templateType != CodegenTemplateTypeEnum.MASTER_ERP) {
            String api = result.get("ruoyi-ui-admin-uniapp/src/api/infra/demo/index.ts");
            assertTrue(api.contains("studentTeacher?: StudentTeacher | null"));
            String form = result.get("ruoyi-ui-admin-uniapp/src/pages-infra/demo/form/index.vue");
            assertTrue(form.contains("ref<Partial<StudentTeacher> | null>(null)"));
            assertTrue(form.contains("studentTeacher.value = studentTeacherData || null"));
            assertTrue(form.contains(":model-value=\"item.birthday || Date.now()\""));
            assertTrue(form.contains("v-model=\"item.sex\""));
            assertTrue(form.contains("<yd-upload-img v-model=\"item.avatar\""));
            assertTrue(form.contains("<yd-upload-file v-model=\"item.video\""));
            assertTrue(form.contains("<yd-upload-file v-model=\"item.video\" :limit=\"1\""));
            assertTrue(form.contains("v-model=\"item.description\""));
            assertTrue(form.contains("v-model=\"item.memo\""));
            assertTrue(form.contains("birthday: undefined"));
            assertTrue(form.contains("function validateSubTables()"));
        } else {
            String contactForm = result.get(
                    "ruoyi-ui-admin-uniapp/src/pages-infra/demo/student-contact/form/index.vue");
            assertTrue(contactForm.contains(":model-value=\"formData.birthday || Date.now()\""));
            assertTrue(contactForm.contains("v-model=\"formData.sex\""));
            assertTrue(contactForm.contains("<yd-upload-img v-model=\"formData.avatar\""));
            assertTrue(contactForm.contains("<yd-upload-file v-model=\"formData.video\""));
            assertTrue(contactForm.contains("<yd-upload-file v-model=\"formData.video\" :limit=\"1\""));
            assertTrue(contactForm.contains("v-model=\"formData.description\""));
            assertTrue(contactForm.contains("v-model=\"formData.memo\""));
            assertTrue(contactForm.contains("birthday: undefined"));
            assertTrue(contactForm.contains(":columns=\"getBoolDictOptions"));
        }
    }

}
