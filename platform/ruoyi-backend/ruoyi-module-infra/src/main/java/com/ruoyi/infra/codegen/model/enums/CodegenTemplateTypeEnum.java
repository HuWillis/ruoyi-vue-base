package com.ruoyi.infra.codegen.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import com.ruoyi.common.util.object.ObjectUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * 代码生成模板类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
@DictEnum(type = "infra_codegen_template_type", name = "代码生成模板类型",
        code = "type")
public enum CodegenTemplateTypeEnum {

    /**
     * 单表（增删改查）。
     *
     * @since 1.0.0
     */
    @DictItem(label = "单表（增删改查）", sort = 1)
    ONE(1),
    /**
     * 树表（增删改查）。
     *
     * @since 1.0.0
     */
    @DictItem(label = "树表（增删改查）", sort = 2)
    TREE(2),

    /**
     * 主子表 - 主表 - 普通模式。
     *
     * @since 1.0.0
     */
    @DictItem(label = "主表（标准模式）", color = "default", sort = 10)
    MASTER_NORMAL(10),
    /**
     * 主子表 - 主表 - ERP 模式。
     *
     * @since 1.0.0
     */
    @DictItem(label = "主表（ERP 模式）", color = "default", sort = 11)
    MASTER_ERP(11),
    /**
     * 主子表 - 主表 - 内嵌模式。
     *
     * @since 1.0.0
     */
    @DictItem(label = "主表（内嵌模式）", sort = 12)
    MASTER_INNER(12),
    /**
     * 主子表 - 子表。
     *
     * @since 1.0.0
     */
    @DictItem(label = "子表", color = "default", sort = 15)
    SUB(15),
    ;

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

    /**
     * 是否为主表。
     *
     * @param type 类型
     * @return 是否主表
     * @since 1.0.0
     */
    public static boolean isMaster(Integer type) {
        return ObjectUtils.equalsAny(type,
                MASTER_NORMAL.type, MASTER_ERP.type, MASTER_INNER.type);
    }

    /**
     * 是否为树表。
     *
     * @param type 类型
     * @return 是否树表
     * @since 1.0.0
     */
    public static boolean isTree(Integer type) {
        return Objects.equals(type, TREE.type);
    }

}
