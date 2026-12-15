package com.ruoyi.infra.codegen.model.vo.column;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端代码生成字段定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 代码生成字段定义 Response VO")
@Data
public class CodegenColumnRespVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    /**
     * 表编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "表编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long tableId;

    /**
     * 列名。
     *
     * @since 1.0.0
     */
    @Schema(description = "字段名", requiredMode = Schema.RequiredMode.REQUIRED, example = "user_age")
    private String columnName;

    /**
     * 字段类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "字段类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "int(11)")
    private String dataType;

    /**
     * 字段描述。
     *
     * @since 1.0.0
     */
    @Schema(description = "字段描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "年龄")
    private String columnComment;

    /**
     * 是否允许为空。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否允许为空", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean nullable;

    /**
     * 是否主键。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean primaryKey;

    /**
     * 排序。
     *
     * @since 1.0.0
     */
    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer ordinalPosition;

    /**
     * Java 属性类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "Java 属性类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "userAge")
    private String javaType;

    /**
     * Java 属性名。
     *
     * @since 1.0.0
     */
    @Schema(description = "Java 属性名", requiredMode = Schema.RequiredMode.REQUIRED, example = "Integer")
    private String javaField;

    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典类型", example = "sys_gender")
    private String dictType;

    /**
     * 数据示例。
     *
     * @since 1.0.0
     */
    @Schema(description = "数据示例", example = "1024")
    private String example;

    /**
     * 是否为 Create 创建操作的字段。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否为 Create 创建操作的字段", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean createOperation;

    /**
     * 是否为 Update 更新操作的字段。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否为 Update 更新操作的字段", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean updateOperation;

    /**
     * 是否为 List 查询操作的字段。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否为 List 查询操作的字段", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean listOperation;

    /**
     * List 查询操作的条件类型，参见 CodegenColumnListConditionEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "List 查询操作的条件类型，参见 CodegenColumnListConditionEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "LIKE")
    private String listOperationCondition;

    /**
     * 是否为 List 查询操作的返回字段。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否为 List 查询操作的返回字段", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean listOperationResult;

    /**
     * 显示类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "显示类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "input")
    private String htmlType;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
