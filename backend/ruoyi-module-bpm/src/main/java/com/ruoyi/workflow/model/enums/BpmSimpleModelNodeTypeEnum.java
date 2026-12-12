package com.ruoyi.workflow.model.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 仿钉钉的流程器设计器的模型节点类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum BpmSimpleModelNodeTypeEnum implements ArrayValuable<Integer> {

    // 0 ~ 1 开始和结束
    /**
     * 开始。
     *
     * @since 1.0.0
     */
    START_NODE(0, "开始", "startEvent"),
    /**
     * 结束。
     *
     * @since 1.0.0
     */
    END_NODE(1, "结束", "endEvent"),

    // 10 ~ 49 各种节点
    /**
     * 发起人节点。前端的开始节点，Id 固定。
     *
     * @since 1.0.0
     */
    START_USER_NODE(10, "发起人", "userTask"),
    /**
     * 审批人。
     *
     * @since 1.0.0
     */
    APPROVE_NODE(11, "审批人", "userTask"),
    /**
     * 抄送人。
     *
     * @since 1.0.0
     */
    COPY_NODE(12, "抄送人", "serviceTask"),
    /**
     * 办理人。
     *
     * @since 1.0.0
     */
    TRANSACTOR_NODE(13, "办理人", "userTask"),

    /**
     * 延迟器。
     *
     * @since 1.0.0
     */
    DELAY_TIMER_NODE(14, "延迟器", "receiveTask"),
    /**
     * 触发器。
     *
     * @since 1.0.0
     */
    TRIGGER_NODE(15, "触发器", "serviceTask"),

    /**
     * 子流程。
     *
     * @since 1.0.0
     */
    CHILD_PROCESS(20, "子流程", "callActivity"),

    // 50 ~ 条件分支
    /**
     * 用于构建流转条件的表达式。
     *
     * @since 1.0.0
     */
    CONDITION_NODE(50, "条件", "sequenceFlow"),
    /**
     * 条件分支。
     *
     * @since 1.0.0
     */
    CONDITION_BRANCH_NODE(51, "条件分支", "exclusiveGateway"),
    /**
     * 并行分支使用包容网关实现，条件表达式结果设置为 true。
     *
     * @since 1.0.0
     */
    PARALLEL_BRANCH_NODE(52, "并行分支", "inclusiveGateway"),
    /**
     * 包容分支。
     *
     * @since 1.0.0
     */
    INCLUSIVE_BRANCH_NODE(53, "包容分支", "inclusiveGateway"),
    /**
     * 路由分支。
     *
     * @since 1.0.0
     */
    ROUTER_BRANCH_NODE(54, "路由分支", "exclusiveGateway")
    ;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmSimpleModelNodeTypeEnum::getType).toArray(Integer[]::new);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;
    /**
     * 名称。
     *
     * @since 1.0.0
     */
    private final String name;
    /**
     * BPMN类型。
     *
     * @since 1.0.0
     */
    private final String bpmnType;

    /**
     * 判断是否为分支节点。
     *
     * @param type 节点类型
     * @return 符合“分支节点”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isBranchNode(Integer type) {
        return Objects.equals(CONDITION_BRANCH_NODE.getType(), type)
                || Objects.equals(PARALLEL_BRANCH_NODE.getType(), type)
                || Objects.equals(INCLUSIVE_BRANCH_NODE.getType(), type)
                || Objects.equals(ROUTER_BRANCH_NODE.getType(), type);
    }

    /**
     * 查找与给定值对应的枚举项。
     *
     * @param type 类型
     * @return 仿钉钉的流程器设计器的模型节点类型
     * @since 1.0.0
     */
    public static BpmSimpleModelNodeTypeEnum valueOf(Integer type) {
        return ArrayUtil.firstMatch(nodeType -> nodeType.getType().equals(type), values());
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
