package com.ruoyi.infra.codegen.model.vo.table;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端代码生成表定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 代码生成表定义 Response VO")
@Data
public class CodegenTableRespVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    /**
     * 生成场景，参见 CodegenSceneEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "生成场景，参见 CodegenSceneEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer scene;

    /**
     * 表名。
     *
     * @since 1.0.0
     */
    @Schema(description = "表名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    private String tableName;

    /**
     * 表描述。
     *
     * @since 1.0.0
     */
    @Schema(description = "表描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String tableComment;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "我是备注")
    private String remark;

    /**
     * 模块名。
     *
     * @since 1.0.0
     */
    @Schema(description = "模块名", requiredMode = Schema.RequiredMode.REQUIRED, example = "system")
    private String moduleName;

    /**
     * 业务名。
     *
     * @since 1.0.0
     */
    @Schema(description = "业务名", requiredMode = Schema.RequiredMode.REQUIRED, example = "codegen")
    private String businessName;

    /**
     * 类名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "CodegenTable")
    private String className;

    /**
     * 类描述。
     *
     * @since 1.0.0
     */
    @Schema(description = "类描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "代码生成器的表定义")
    private String classComment;

    /**
     * 作者。
     *
     * @since 1.0.0
     */
    @Schema(description = "作者", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道源码")
    private String author;

    /**
     * 模板类型，参见 CodegenTemplateTypeEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板类型，参见 CodegenTemplateTypeEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer templateType;

    /**
     * 前端模板类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "前端类型，参见 CodegenFrontTypeEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "20")
    private Integer frontType;

    /**
     * 父菜单编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "父菜单编号", example = "1024")
    private Long parentMenuId;

    /**
     * 主表的编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "主表的编号", example = "2048")
    private Long masterTableId;
    /**
     * 子表关联主表的字段编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "子表关联主表的字段编号", example = "4096")
    private Long subJoinColumnId;
    /**
     * 主表与子表是否一对多。
     *
     * @since 1.0.0
     */
    @Schema(description = "主表与子表是否一对多", example = "4096")
    private Boolean subJoinMany;

    /**
     * 树表的父字段编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "树表的父字段编号", example = "8192")
    private Long treeParentColumnId;
    /**
     * 树表的名字字段编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "树表的名字字段编号", example = "16384")
    private Long treeNameColumnId;

    /**
     * 主键编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "主键编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Integer dataSourceConfigId;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    /**
     * 更新时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updateTime;

}
