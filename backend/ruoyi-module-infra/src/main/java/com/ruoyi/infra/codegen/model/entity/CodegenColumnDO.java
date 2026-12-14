package com.ruoyi.infra.codegen.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.infra.codegen.model.enums.CodegenColumnHtmlTypeEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenColumnListConditionEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import lombok.Data;

/**
 * 代码生成 column 字段定义，映射表 {@code infra_codegen_column}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "infra_codegen_column", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class CodegenColumnDO extends TenantBaseDO {

    /**
     * ID 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "codegen_column_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long codegenColumnId;
    /**
     * 表编号。
     *
     * <p>
     * 关联 {@link CodegenTableDO#getCodegenTableId()}
     *
     * @since 1.0.0
     */
    private Long tableId;

    // ========== 表相关字段 ==========

    /**
     * 字段名。
     * <p>
     * 关联 {@link TableField#getName()}
     *
     * @since 1.0.0
     */
    private String columnName;
    /**
     * 数据库字段类型。
     * <p>
     * 关联 {@link TableField.MetaInfo#getJdbcType()}
     *
     * @since 1.0.0
     */
    private String dataType;
    /**
     * 字段描述。
     * <p>
     * 关联 {@link TableField#getComment()}
     *
     * @since 1.0.0
     */
    private String columnComment;
    /**
     * 是否允许为空。
     * <p>
     * 关联 {@link TableField.MetaInfo#isNullable()}
     *
     * @since 1.0.0
     */
    private Boolean nullable;
    /**
     * 是否主键。
     * <p>
     * 关联 {@link TableField#isKeyFlag()}
     *
     * @since 1.0.0
     */
    private Boolean primaryKey;
    /**
     * 排序。
     *
     * @since 1.0.0
     */
    private Integer ordinalPosition;

    // ========== Java 相关字段 ==========

    /**
     * Java 属性类型。
     * <p>
     * 例如 String、Boolean 等等
     * <p>
     * 关联 {@link TableField#getColumnType()}
     *
     * @since 1.0.0
     */
    private String javaType;
    /**
     * Java 属性名。
     * <p>
     * 关联 {@link TableField#getPropertyName()}
     *
     * @since 1.0.0
     */
    private String javaField;
    /**
     * 字典类型。
     *
     * <p>
     * 关联 DictTypeDO 的 type 属性
     *
     * @since 1.0.0
     */
    private String dictType;
    /**
     * 数据示例，主要用于生成 Swagger 注解的 example 字段。
     *
     * @since 1.0.0
     */
    private String example;

    // ========== CRUD 相关字段 ==========

    /**
     * 是否为 Create 创建操作的字段。
     *
     * @since 1.0.0
     */
    private Boolean createOperation;
    /**
     * 是否为 Update 更新操作的字段。
     *
     * @since 1.0.0
     */
    private Boolean updateOperation;
    /**
     * 是否为 List 查询操作的字段。
     *
     * @since 1.0.0
     */
    private Boolean listOperation;
    /**
     * List 查询操作的条件类型。
     *
     * <p>
     * 枚举 {@link CodegenColumnListConditionEnum}
     *
     * @since 1.0.0
     */
    private String listOperationCondition;
    /**
     * 是否为 List 查询操作的返回字段。
     *
     * @since 1.0.0
     */
    private Boolean listOperationResult;

    // ========== UI 相关字段 ==========

    /**
     * 显示类型。
     *
     * <p>
     * 枚举 {@link CodegenColumnHtmlTypeEnum}
     *
     * @since 1.0.0
     */
    private String htmlType;

}
