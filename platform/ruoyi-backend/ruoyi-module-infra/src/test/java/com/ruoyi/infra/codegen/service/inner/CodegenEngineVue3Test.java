package com.ruoyi.infra.codegen.service.inner;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import com.ruoyi.infra.codegen.model.entity.CodegenTableDO;
import com.ruoyi.infra.codegen.model.enums.CodegenFrontTypeEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenTemplateTypeEnum;
import com.baomidou.mybatisplus.annotation.DbType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * {@link CodegenEngine} 的 Vue2 + Element Plus 单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CodegenEngineVue3Test extends CodegenEngineAbstractTest {

    /**
     * 验证业务主键在实体、接口、前端和 H2 建表脚本中的映射。
     *
     * @since 1.0.0
     */
    @Test
    public void testSnowflakePrimaryKey() {
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        CodegenColumnDO key = columns.stream().filter(CodegenColumnDO::getPrimaryKey).findFirst().orElseThrow(NoSuchElementException::new);
        key.setColumnName("student_id").setJavaField("studentId");
        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        String code = String.join("\n", result.values());
        assertTrue(code.contains("@TableId(value = \"student_id\", type = IdType.ASSIGN_ID)"));
        assertTrue(code.contains("private Long studentId;"));
        assertTrue(code.contains("student.getStudentId()"));
        assertTrue(code.contains("InfraStudentDO::getStudentId"));
        assertTrue(code.contains("\"student_id\" bigint NOT NULL,"));
        assertTrue(code.contains("id: EntityId"));
        assertTrue(code.contains("menu_id, name, permission"));
        assertFalse(code.contains("LAST_INSERT_ID"));
        assertTrue("studentId".equals(key.getJavaField()));
    }

    /**
     * 验证 execute 在 vue3_one 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_vue3_one() {
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        // 生成测试文件
        assertResult(result, "/vue3_one");
    }

    /**
     * 验证 execute 在 vue3_one_importEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_vue3_one_importEnable() {
        // 开启 import 开关
        codegenProperties.setImportEnable(true);
        codegenEngine.initGlobalBindingMap();
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertResult(result, "/vue3_one_importEnable");
    }

    /**
     * 验证 execute 在 vue3_tree 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_vue3_tree() {
        CodegenTableDO table = getTable("category")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.TREE.getType());
        List<CodegenColumnDO> columns = getColumnList("category");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        // 生成测试文件
        assertResult(result, "/vue3_tree");
    }

    /**
     * 验证 execute 在 vue3_master_normal 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_vue3_master_normal() {
        testExecute_vue3_master(CodegenTemplateTypeEnum.MASTER_NORMAL, "/vue3_master_normal");
    }

    /**
     * 验证 execute 在 vue3_master_erp 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_vue3_master_erp() {
        testExecute_vue3_master(CodegenTemplateTypeEnum.MASTER_ERP, "/vue3_master_erp");
    }

    /**
     * 验证 execute 在 vue3_master_inner 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_vue3_master_inner() {
        testExecute_vue3_master(CodegenTemplateTypeEnum.MASTER_INNER, "/vue3_master_inner");
    }

    /**
     * 验证 execute 在 vue3_master 场景下的处理行为。
     *
     * @param templateType 模版类型
     * @param path 路径
     * @since 1.0.0
     */
    private void testExecute_vue3_master(CodegenTemplateTypeEnum templateType,
                                         String path) {
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(templateType.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        // 准备参数（子表）
        CodegenTableDO contactTable = getTable("contact")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setSubJoinColumnId(100L).setSubJoinMany(true);
        List<CodegenColumnDO> contactColumns = getColumnList("contact");
        // 准备参数（班主任）
        CodegenTableDO teacherTable = getTable("teacher")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setSubJoinColumnId(200L).setSubJoinMany(false);
        List<CodegenColumnDO> teacherColumns = getColumnList("teacher");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns,
                Arrays.asList(contactTable, teacherTable), Arrays.asList(contactColumns, teacherColumns));
        // 生成测试文件
        assertResult(result, path);
    }


    /**
     * 租户列由父类承载，不能再生成一份可被业务赋值的同名字段。
     *
     * @since 1.0.0
     */
    @Test
    void generateTenantEntity() {
        CodegenTableDO table = getTable("student")
                .setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        columns.add(new CodegenColumnDO().setColumnName("tenant_id").setJavaField("tenantId")
                .setJavaType("Long").setPrimaryKey(false).setNullable(false).setColumnComment("租户编号")
                .setCreateOperation(false).setUpdateOperation(false).setListOperation(false).setListOperationResult(false));
        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        String entity = result.entrySet().stream().filter(item -> item.getKey().endsWith("/InfraStudentDO.java"))
                .findFirst().orElseThrow(NoSuchElementException::new).getValue();
        assertTrue(entity.contains("import com.ruoyi.framework.tenant.core.db.TenantBaseDO;"));
        assertTrue(entity.contains("extends TenantBaseDO"));
        assertFalse(entity.contains("private Long tenantId"));
    }

    /**
     * 自定义类型无需向前端添加同名常量，表单和列表都使用原编码。
     *
     * @since 1.0.0
     */
    @Test
    public void testDynamicDictType() {
        CodegenTableDO table = getTable("student").setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        columns.stream().filter(column -> "sex".equals(column.getJavaField()))
                .forEach(column -> column.setDictType("custom-Grade.v2"));
        String code = String.join("\n", codegenEngine.execute(DbType.MYSQL, table, columns, null, null).values());
        assertTrue(code.contains("getIntDictOptions('custom-Grade.v2', true, 'Integer')"));
        assertTrue(code.contains("getIntDictOptions('custom-Grade.v2', false, 'Integer')"));
        assertTrue(code.contains("<dict-tag :type=\"'custom-Grade.v2'\""));
        assertTrue(code.contains("import { getIntDictOptions, getBoolDictOptions } from '@/utils/dict'"));
        assertFalse(code.contains("DICT_TYPE."));
    }

    /**
     * 未绑定字典的字段不能沿用前一列的类型或残留未解析的模板引用。
     *
     * @since 1.0.0
     */
    @Test
    public void testEmptyDictType() {
        CodegenTableDO table = getTable("student").setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        columns.forEach(column -> column.setDictType(null));
        String code = String.join("\n", codegenEngine.execute(DbType.MYSQL, table, columns, null, null).values());
        assertFalse(code.contains("from '@/utils/dict'"));
        assertFalse(code.contains("$codegenHelper"));
        assertFalse(code.contains("getIntDictOptions("));
        assertTrue(code.contains("请选择字典生成"));
    }

    /**
     * Long 单选字段回显和查询都使用字符串，避免大于安全整数的编码被取整。
     *
     * @since 1.0.0
     */
    @Test
    public void testLongDictScalar() {
        CodegenTableDO table = getTable("student").setFrontType(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        columns.stream().filter(column -> "sex".equals(column.getJavaField()))
                .forEach(column -> column.setJavaType("Long").setDictType("delivery_zone"));
        String code = String.join("\n", codegenEngine.execute(DbType.MYSQL, table, columns, null, null).values());
        assertTrue(code.contains("getLongDictOptions('delivery_zone')"));
        assertTrue(code.contains("LongDictDeserializer.class"));
        assertTrue(code.contains("getLongDictOptions('delivery_zone', true)"));
        assertFalse(code.contains("getIntDictOptions('delivery_zone'"));
        assertTrue(code.contains("if (formData.value.sex != null) formData.value.sex = String(formData.value.sex)"));
        assertTrue(code.matches("(?s).*sex\\??: number \\| string;.*"));
    }

}
