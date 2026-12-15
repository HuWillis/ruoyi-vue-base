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
 * {@link CodegenEngine} 的 Vue3 + Vben5 + AntD + General 单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CodegenEngineVben5AntdGeneralTest extends CodegenEngineAbstractTest {

    /**
     * 生成测试所使用的前端模板类型。
     *
     * @since 1.0.0
     */
    private static final Integer FRONT_TYPE = CodegenFrontTypeEnum.VUE3_VBEN5_ANTD_GENERAL.getType();

    /**
     * 验证 execute 生成的单表结构。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_one() {
        CodegenTableDO table = getTable("student")
                .setFrontType(FRONT_TYPE)
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertResult(result, "/vben5_antd_general_one");
    }

    /**
     * 验证 execute 在单表启用导入时的生成结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_one_importEnable() {
        // 开启 import 开关
        codegenProperties.setImportEnable(true);
        codegenEngine.initGlobalBindingMap();
        CodegenTableDO table = getTable("student")
                .setFrontType(FRONT_TYPE)
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType());
        List<CodegenColumnDO> columns = getColumnList("student");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertResult(result, "/vben5_antd_general_one_importEnable");
    }

    /**
     * 验证 execute 生成的树形结构。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_tree() {
        CodegenTableDO table = getTable("category")
                .setFrontType(FRONT_TYPE)
                .setTemplateType(CodegenTemplateTypeEnum.TREE.getType());
        List<CodegenColumnDO> columns = getColumnList("category");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns, null, null);
        assertResult(result, "/vben5_antd_general_tree");
    }

    /**
     * 验证 execute 在主子表普通模式的生成结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_master_normal() {
        testExecute_master(CodegenTemplateTypeEnum.MASTER_NORMAL, "/vben5_antd_general_master_normal");
    }

    /**
     * 验证 execute 在主子表ERP模式的生成结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_master_erp() {
        testExecute_master(CodegenTemplateTypeEnum.MASTER_ERP, "/vben5_antd_general_master_erp");
    }

    /**
     * 验证 execute 在主子表内嵌模式的生成结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_master_inner() {
        testExecute_master(CodegenTemplateTypeEnum.MASTER_INNER, "/vben5_antd_general_master_inner");
    }

    /**
     * 验证 execute 在 master 场景下的处理行为。
     *
     * @param templateType 模版类型
     * @param path 路径
     * @since 1.0.0
     */
    private void testExecute_master(CodegenTemplateTypeEnum templateType, String path) {
        CodegenTableDO table = getTable("student")
                .setFrontType(FRONT_TYPE)
                .setTemplateType(templateType.getType());
        List<CodegenColumnDO> columns = getColumnList("student");
        // 准备参数（子表）
        CodegenTableDO contactTable = getTable("contact")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(FRONT_TYPE)
                .setSubJoinColumnId(100L).setSubJoinMany(true);
        List<CodegenColumnDO> contactColumns = getColumnList("contact");
        // 准备参数（班主任）
        CodegenTableDO teacherTable = getTable("teacher")
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setFrontType(FRONT_TYPE)
                .setSubJoinColumnId(200L).setSubJoinMany(false);
        List<CodegenColumnDO> teacherColumns = getColumnList("teacher");

        Map<String, String> result = codegenEngine.execute(DbType.MYSQL, table, columns,
                Arrays.asList(contactTable, teacherTable), Arrays.asList(contactColumns, teacherColumns));
        assertResult(result, path);
    }

}
