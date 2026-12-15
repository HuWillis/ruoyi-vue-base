package com.ruoyi.infra.codegen.model.vo.table;

import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.infra.codegen.model.enums.CodegenSceneEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenTemplateTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 管理端代码生成表定义创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 代码生成表定义创建/修改 Response VO")
@Data
public class CodegenTableSaveReqVO {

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
    @NotNull(message = "导入类型不能为空")
    private Integer scene;

    /**
     * 表名。
     *
     * @since 1.0.0
     */
    @Schema(description = "表名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    @NotNull(message = "表名称不能为空")
    private String tableName;

    /**
     * 表描述。
     *
     * @since 1.0.0
     */
    @Schema(description = "表描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    @NotNull(message = "表描述不能为空")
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
    @NotNull(message = "模块名不能为空")
    @Pattern(regexp = "^[a-z][a-z0-9]*$", message = "模块名只能由小写字母和数字组成，且不能以数字开头")
    private String moduleName;

    /**
     * 业务名。
     *
     * @since 1.0.0
     */
    @Schema(description = "业务名", requiredMode = Schema.RequiredMode.REQUIRED, example = "codegen")
    @NotNull(message = "业务名不能为空")
    @Pattern(regexp = "^[a-z][a-z0-9]*$", message = "业务名只能由小写字母和数字组成，且不能以数字开头")
    private String businessName;

    /**
     * 类名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "类名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "CodegenTable")
    @NotNull(message = "类名称不能为空")
    @Pattern(regexp = "^[A-Z][A-Za-z0-9]*$", message = "类名称必须以大写字母开头，且只能由字母和数字组成")
    private String className;

    /**
     * 类描述。
     *
     * @since 1.0.0
     */
    @Schema(description = "类描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "代码生成器的表定义")
    @NotNull(message = "类描述不能为空")
    private String classComment;

    /**
     * 作者。
     *
     * @since 1.0.0
     */
    @Schema(description = "作者", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道源码")
    @NotNull(message = "作者不能为空")
    private String author;

    /**
     * 模板类型，参见 CodegenTemplateTypeEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板类型，参见 CodegenTemplateTypeEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "模板类型不能为空")
    private Integer templateType;

    /**
     * 前端模板类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "前端类型，参见 CodegenFrontTypeEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "20")
    @NotNull(message = "前端类型不能为空")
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
     * 判断父级菜单编号是否有效。
     *
     * @return 父级菜单编号有效时为 true，否则为 false
     * @since 1.0.0
     */
    @AssertTrue(message = "上级菜单不能为空，请前往 [修改生成配置 -> 生成信息] 界面，设置“上级菜单”字段")
    @JsonIgnore
    public boolean isParentMenuIdValid() {
        // 生成场景为管理后台时，必须设置上级菜单，不然生成的菜单 SQL 是无父级菜单的
        return ObjectUtil.notEqual(getScene(), CodegenSceneEnum.ADMIN.getScene())
                || getParentMenuId() != null;
    }

    /**
     * 判断子表是否有效。
     *
     * @return 子表有效时为 true，否则为 false
     * @since 1.0.0
     */
    @AssertTrue(message = "关联的父表信息不全")
    @JsonIgnore
    public boolean isSubValid() {
        return ObjectUtil.notEqual(getTemplateType(), CodegenTemplateTypeEnum.SUB)
                || (ObjectUtil.isAllNotEmpty(masterTableId, subJoinColumnId, subJoinMany));
    }

    /**
     * 判断树是否有效。
     *
     * @return 树有效时为 true，否则为 false
     * @since 1.0.0
     */
    @AssertTrue(message = "关联的树表信息不全")
    @JsonIgnore
    public boolean isTreeValid() {
        return ObjectUtil.notEqual(templateType, CodegenTemplateTypeEnum.TREE)
                || (ObjectUtil.isAllNotEmpty(treeParentColumnId, treeNameColumnId));
    }

}
