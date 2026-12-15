package com.ruoyi.workflow.instance.model.enums;

import cn.hutool.core.util.ArrayUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 流程实例的表单字段查询方式枚举。
 * <p>
 * 用于流程实例分页的 formFieldsParams 参数，值为 {op, value} 格式；值为标量时，按全等匹配，不使用该枚举
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmProcessInstanceFormFieldQueryTypeEnum {

    /**
     * 模糊匹配。
     *
     * @since 1.0.0
     */
    LIKE("like", "模糊匹配"),
    /**
     * 数字范围，值为 [最小值, 最大值]。
     *
     * @since 1.0.0
     */
    NUMBER_RANGE("numberRange", "数字范围"),
    /**
     * 日期区间，值为 [开始日期, 结束日期]，格式为 yyyy-MM-dd。
     *
     * @since 1.0.0
     */
    DATE_RANGE("dateRange", "日期区间");

    /**
     * 查询方式，对应 op 参数。
     *
     * @since 1.0.0
     */
    private final String type;
    /**
     * 名字。
     *
     * @since 1.0.0
     */
    private final String name;

    /**
     * 根据给定参数创建实例。
     *
     * @param type 类型
     * @return 流程实例的表单字段查询方式枚举
     * @since 1.0.0
     */
    public static BpmProcessInstanceFormFieldQueryTypeEnum of(String type) {
        return ArrayUtil.firstMatch(value -> value.getType().equals(type), values());
    }

}
