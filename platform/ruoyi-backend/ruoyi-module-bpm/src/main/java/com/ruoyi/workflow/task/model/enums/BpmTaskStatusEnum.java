package com.ruoyi.workflow.task.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjUtil;
import com.ruoyi.common.core.ArrayValuable;
import com.ruoyi.common.util.object.ObjectUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 流程任务 Task 的状态枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "bpm_task_status", name = "流程任务状态",
        category = DictEnum.Category.BUSINESS, code = "status", label = "name",
        history = @DictItem(color = "primary", code = "6", label = "委派中", sort = 6))
public enum BpmTaskStatusEnum implements ArrayValuable<Integer> {

    /**
     * 跳过。
     * <p>
     * 使用场景：
     * 1. 节点因为跳过表达式等原因未执行，审批详情中展示为跳过（不会记录到任务上）
     * 2. 审批超时【自动跳转】到其它节点时，当前节点未处理的任务，会被标记为跳过
     *
     * @since 1.0.0
     */
    @DictItem(color = "info", sort = 8)
    SKIP(-2, "跳过"),
    /**
     * 未开始。
     * <p>
     * 使用场景：
     * 1. 审批详情中，预测的未来节点尚未执行，展示为未开始（不会记录到任务上）
     *
     * @since 1.0.0
     */
    @DictItem(selectable = false)
    NOT_START(-1, "未开始"),
    /**
     * 审批中。
     * <p>
     * 使用场景：
     * 1. 任务创建后，等待审批人处理
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 1)
    RUNNING(1, "审批中"),
    /**
     * 审批通过。
     * <p>
     * 使用场景：
     * 1. 审批人审批通过，或者系统自动通过（例如，审批超时自动同意）
     *
     * @since 1.0.0
     */
    @DictItem(color = "success", sort = 2)
    APPROVE(2, "审批通过"),
    /**
     * 审批不通过。
     * <p>
     * 使用场景：
     * 1. 审批人审批不通过，或者系统自动不通过（例如，审批超时自动拒绝）
     *
     * @since 1.0.0
     */
    @DictItem(color = "danger", sort = 3)
    REJECT(3, "审批不通过"),
    /**
     * 已取消。
     * <p>
     * 使用场景：
     * 1. 流程实例被取消，或者多人审批已经满足条件等，无需审批的任务被系统取消
     *
     * @since 1.0.0
     */
    @DictItem(color = "info", sort = 4)
    CANCEL(4, "已取消"),

    /**
     * 已退回。
     * <p>
     * 使用场景：
     * 1. 任务被退回到之前的节点，当前节点的任务结束
     *
     * @since 1.0.0
     */
    @DictItem(color = "warning", sort = 5)
    RETURN(5, "已退回"),

    /**
     * 已退回，等待修改。
     * <p>
     * 使用场景：
     * 1. 节点的退回后审批方式为【从当前节点审批】时，任务退回后不跳转，变成 WAIT_REVISION 这个状态，
     *    等到退回节点的处理人修改表单、重新提交后，再变回 RUNNING 审批中，由原审批人继续审批
     *
     * @since 1.0.0
     */
    WAIT_REVISION(8, "已退回，等待修改"),

    /**
     * 审批通过中。
     * <p>
     * 使用场景：
     * 1. 任务被向后【加签】时，它在审批通过后，会变成 APPROVING 这个状态，然后等到【加签】出来的任务都被审批后，才会变成 APPROVE 审批通过
     *
     * @since 1.0.0
     */
    @DictItem(color = "success", sort = 7)
    APPROVING(7, "审批通过中"),
    /**
     * 待审批。
     * <p>
     * 使用场景：
     * 1. 任务被向前【加签】时，它会变成 WAIT 状态，需要等待【加签】出来的任务被审批后，它才能继续变为 RUNNING 继续审批
     * 2. 任务被向后【加签】时，【加签】出来的任务处于 WAIT 状态，它们需要等待该任务被审批后，它们才能继续变为 RUNNING 继续审批
     *
     * @since 1.0.0
     */
    @DictItem(color = "info", sort = 0)
    WAIT(0, "待审批");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmTaskStatusEnum::getStatus).toArray(Integer[]::new);

    /**
     * 状态。
     *
     * <p>
     * 如果新增时，注意 {@link #isEndStatus(Integer)} 是否需要变更
     *
     * @since 1.0.0
     */
    private final Integer status;
    /**
     * 名字。
     *
     * @since 1.0.0
     */
    private final String name;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    /**
     * 判断是否为驳回状态。
     *
     * @param status 状态
     * @return 符合“驳回状态”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isRejectStatus(Integer status) {
        return REJECT.getStatus().equals(status);
    }

    /**
     * 判断该状态是否已经处于 End 最终状态。
     *
     * <p>
     * 主要用于一些状态更新的逻辑，如果已经是最终状态，就不再进行更新
     *
     * @param status 状态
     * @return 是否
     * @since 1.0.0
     */
    public static boolean isEndStatus(Integer status) {
        return ObjectUtils.equalsAny(status,
                APPROVE.getStatus(), REJECT.getStatus(), CANCEL.getStatus(),
                RETURN.getStatus(), APPROVING.getStatus(), SKIP.getStatus());
    }

    /**
     * 判断是否为取消状态。
     *
     * @param status 状态
     * @return 符合“取消状态”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isCancelStatus(Integer status) {
        return ObjUtil.equal(status, CANCEL.getStatus());
    }

    /**
     * 查找与给定值对应的枚举项。
     *
     * @param status 状态
     * @return 流程任务 Task 的状态枚举
     * @since 1.0.0
     */
    public static BpmTaskStatusEnum valueOf(Integer status) {
        return ArrayUtil.firstMatch(item -> item.getStatus().equals(status), values());
    }

}
