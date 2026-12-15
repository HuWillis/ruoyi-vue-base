package com.ruoyi.workflow.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * BPM 条件表达式操作符枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RequiredArgsConstructor
@Getter
public enum BpmConditionOpCodeEnum {

    /**
     * 等于。
     *
     * @since 1.0.0
     */
    EQ("==", "等于", " var:getOrDefault(%s, null) == %s "),
    /**
     * 不等于。
     *
     * @since 1.0.0
     */
    NE("!=", "不等于", " var:getOrDefault(%s, null) != %s "),
    /**
     * 大于。
     *
     * @since 1.0.0
     */
    GT(">", "大于", " var:getOrDefault(%s, null) > %s "),
    /**
     * 大于等于。
     *
     * @since 1.0.0
     */
    GE(">=", "大于等于", " var:getOrDefault(%s, null) >= %s "),
    /**
     * 小于。
     *
     * @since 1.0.0
     */
    LT("<", "小于", " var:getOrDefault(%s, null) < %s "),
    /**
     * 小于等于。
     *
     * @since 1.0.0
     */
    LE("<=", "小于等于", " var:getOrDefault(%s, null) <= %s "),

    /**
     * 包含。
     *
     * @since 1.0.0
     */
    CONTAINS("contain", "包含", " var:contains(%s, %s) "),
    /**
     * 不包含。
     *
     * @since 1.0.0
     */
    NOT_CONTAINS("!contain", "不包含", " !var:contains(%s, %s) ");

    /**
     * 编码。
     *
     * @since 1.0.0
     */
    private final String code;
    /**
     * DES加解密工具。
     *
     * @since 1.0.0
     */
    private final String des;
    /**
     * 用于替换敏感字符的符号。
     *
     * @since 1.0.0
     */
    private final String symbol;

    /**
     * 按编码查找对应值。
     *
     * @param code 编码
     * @return BPM 条件表达式操作符枚举
     * @since 1.0.0
     */
    public static BpmConditionOpCodeEnum fromCode(String code) {
        for (BpmConditionOpCodeEnum op : BpmConditionOpCodeEnum.values()) {
            if (op.code.equalsIgnoreCase(code)) {
                return op;
            }
        }
        throw new IllegalArgumentException("未知操作符: " + code);
    }

}
