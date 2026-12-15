package com.ruoyi.workflow.engine.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * BPM 任务的候选人策略枚举。
 * <p>
 * 例如说：分配给指定人审批
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmTaskCandidateStrategyEnum implements ArrayValuable<Integer> {

    /**
     * 角色。
     *
     * @since 1.0.0
     */
    ROLE(10, "角色"),
    /**
     * 包括负责人。
     *
     * @since 1.0.0
     */
    DEPT_MEMBER(20, "部门的成员"),
    /**
     * 部门的负责人。
     *
     * @since 1.0.0
     */
    DEPT_LEADER(21, "部门的负责人"),
    /**
     * 连续多级部门的负责人。
     *
     * @since 1.0.0
     */
    MULTI_DEPT_LEADER_MULTI(23, "连续多级部门的负责人"),
    /**
     * 岗位。
     *
     * @since 1.0.0
     */
    POST(22, "岗位"),
    /**
     * 用户。
     *
     * @since 1.0.0
     */
    USER(30, "用户"),
    /**
     * 当前审批人，可在审批时，选择下一个节点的审批人。
     *
     * @since 1.0.0
     */
    APPROVE_USER_SELECT(34, "审批人自选"),
    /**
     * 申请人自己，可在提交申请时，选择此节点的审批人。
     *
     * @since 1.0.0
     */
    START_USER_SELECT(35, "发起人自选"),
    /**
     * 申请人自己, 一般紧挨开始节点，常用于发起人信息审核场景。
     *
     * @since 1.0.0
     */
    START_USER(36, "发起人自己"),
    /**
     * 发起人部门负责人。
     *
     * @since 1.0.0
     */
    START_USER_DEPT_LEADER(37, "发起人部门负责人"),
    /**
     * 发起人连续多级部门的负责人。
     *
     * @since 1.0.0
     */
    START_USER_DEPT_LEADER_MULTI(38, "发起人连续多级部门的负责人"),
    /**
     * 用户组。
     *
     * @since 1.0.0
     */
    USER_GROUP(40, "用户组"),
    /**
     * 表单内用户字段。
     *
     * @since 1.0.0
     */
    FORM_USER(50, "表单内用户字段"),
    /**
     * 表单内部门负责人。
     *
     * @since 1.0.0
     */
    FORM_DEPT_LEADER(51, "表单内部门负责人"),
    /**
     * 表达式 ExpressionManager。
     *
     * @since 1.0.0
     */
    EXPRESSION(60, "流程表达式"),
    /**
     * 审批人为空。
     *
     * @since 1.0.0
     */
    ASSIGN_EMPTY(1, "审批人为空"),
    ;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmTaskCandidateStrategyEnum::getStrategy).toArray(Integer[]::new);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer strategy;
    /**
     * 描述。
     *
     * @since 1.0.0
     */
    private final String description;

    /**
     * 查找与给定值对应的枚举项。
     *
     * @param strategy 处理策略
     * @return BPM 任务的候选人策略枚举
     * @since 1.0.0
     */
    public static BpmTaskCandidateStrategyEnum valueOf(Integer strategy) {
        return ArrayUtil.firstMatch(o -> o.getStrategy().equals(strategy), values());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
