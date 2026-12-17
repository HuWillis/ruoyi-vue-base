package com.ruoyi.workflow.instance.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import com.ruoyi.common.util.object.ObjectUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 流程实例 ProcessInstance 的状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "bpm_process_instance_status", name = "流程实例的状态",
        category = DictEnum.Category.BUSINESS, code = "status", label = "desc")
public enum BpmProcessInstanceStatusEnum implements ArrayValuable<Integer> {

    /**
     * 未开始。
     *
     * @since 1.0.0
     */
    @DictItem(selectable = false)
    NOT_START(-1, "未开始"),
    /**
     * 审批中。
     *
     * @since 1.0.0
     */
    @DictItem(color = "default", sort = 1)
    RUNNING(1, "审批中"),
    /**
     * 审批通过。
     *
     * @since 1.0.0
     */
    @DictItem(color = "success", sort = 2)
    APPROVE(2, "审批通过"),
    /**
     * 审批不通过。
     *
     * @since 1.0.0
     */
    @DictItem(color = "danger", sort = 3)
    REJECT(3, "审批不通过"),
    /**
     * 已取消。
     *
     * @since 1.0.0
     */
    @DictItem(color = "warning", sort = 4)
    CANCEL(4, "已取消");

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(BpmProcessInstanceStatusEnum::getStatus).toArray(Integer[]::new);

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final Integer status;
    /**
     * 描述。
     *
     * @since 1.0.0
     */
    private final String desc;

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
     * 判断是否为流程结束状态。
     *
     * @param status 状态
     * @return 符合“流程结束状态”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isProcessEndStatus(Integer status) {
        return ObjectUtils.equalsAny(status,
                APPROVE.getStatus(), REJECT.getStatus(), CANCEL.getStatus());
    }

    /**
     * 查找与给定值对应的枚举项。
     *
     * @param status 状态
     * @return 流程实例 ProcessInstance 的状态
     * @since 1.0.0
     */
    public static BpmProcessInstanceStatusEnum valueOf(Integer status) {
        return ArrayUtil.firstMatch(item -> item.getStatus().equals(status), values());
    }

}
