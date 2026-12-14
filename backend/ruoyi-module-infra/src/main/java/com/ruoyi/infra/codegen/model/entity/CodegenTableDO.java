package com.ruoyi.infra.codegen.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.infra.db.model.entity.DataSourceConfigDO;
import com.ruoyi.infra.codegen.model.enums.CodegenFrontTypeEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenSceneEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenTemplateTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import lombok.Data;

/**
 * 代码生成 table 表定义，映射表 {@code infra_codegen_table}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "infra_codegen_table", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class CodegenTableDO extends TenantBaseDO {

    /**
     * ID 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "codegen_table_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long codegenTableId;

    /**
     * 数据源编号。
     * <p>
     * 关联 {@link DataSourceConfigDO#getDataSourceConfigId()}
     *
     * @since 1.0.0
     */
    private Long dataSourceConfigId;
    /**
     * 生成场景。
     * <p>
     * 枚举 {@link CodegenSceneEnum}
     *
     * @since 1.0.0
     */
    private Integer scene;

    // ========== 表相关字段 ==========

    /**
     * 表名称。
     * <p>
     * 关联 {@link TableInfo#getName()}
     *
     * @since 1.0.0
     */
    private String tableName;
    /**
     * 表描述。
     * <p>
     * 关联 {@link TableInfo#getComment()}
     *
     * @since 1.0.0
     */
    private String tableComment;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;

    // ========== 类相关字段 ==========

    /**
     * 模块名，即一级目录。
     * <p>
     * 例如，system、infra、tool 等等
     *
     * @since 1.0.0
     */
    private String moduleName;
    /**
     * 业务名，即二级目录。
     * <p>
     * 例如，user、permission、dict 等等
     *
     * @since 1.0.0
     */
    private String businessName;
    /**
     * 类名称（首字母大写）
     * <p>
     * 例如，SysUser、SysMenu、SysDictData 等等
     *
     * @since 1.0.0
     */
    private String className;
    /**
     * 类描述。
     *
     * @since 1.0.0
     */
    private String classComment;
    /**
     * 作者。
     *
     * @since 1.0.0
     */
    private String author;

    // ========== 生成相关字段 ==========

    /**
     * 模板类型。
     * <p>
     * 枚举 {@link CodegenTemplateTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer templateType;
    /**
     * 代码生成的前端类型。
     * <p>
     * 枚举 {@link CodegenFrontTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer frontType;

    // ========== 菜单相关字段 ==========

    /**
     * 父菜单编号。
     * <p>
     * 关联 MenuDO 的 id 属性
     *
     * @since 1.0.0
     */
    private Long parentMenuId;

    // ========== 主子表相关字段 ==========

    /**
     * 主表的编号。
     * <p>
     * 关联 {@link CodegenTableDO#getCodegenTableId()}
     *
     * @since 1.0.0
     */
    private Long masterTableId;
    /**
     * 【自己】子表关联主表的字段编号。
     * <p>
     * 关联 {@link CodegenColumnDO#getCodegenColumnId()}
     *
     * @since 1.0.0
     */
    private Long subJoinColumnId;
    /**
     * 主表与子表是否一对多。
     * <p>
     * true：一对多
     * false：一对一
     *
     * @since 1.0.0
     */
    private Boolean subJoinMany;

    // ========== 树表相关字段 ==========

    /**
     * 树表的父字段编号。
     * <p>
     * 关联 {@link CodegenColumnDO#getCodegenColumnId()}
     *
     * @since 1.0.0
     */
    private Long treeParentColumnId;
    /**
     * 树表的名字字段编号。
     * <p>
     * 名字的用途：新增或修改时，select 框展示的字段
     * <p>
     * 关联 {@link CodegenColumnDO#getCodegenColumnId()}
     *
     * @since 1.0.0
     */
    private Long treeNameColumnId;

}
