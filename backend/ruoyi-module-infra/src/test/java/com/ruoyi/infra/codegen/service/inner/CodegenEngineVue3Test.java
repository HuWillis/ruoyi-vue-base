package com.ruoyi.infra.codegen.service.inner;

import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import com.ruoyi.infra.codegen.model.entity.CodegenTableDO;
import com.ruoyi.infra.codegen.model.enums.CodegenFrontTypeEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenTemplateTypeEnum;
import com.baomidou.mybatisplus.annotation.DbType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * {@link CodegenEngine} 的 Vue2 + Element Plus 单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CodegenEngineVue3Test extends CodegenEngineAbstractTest {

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

}
