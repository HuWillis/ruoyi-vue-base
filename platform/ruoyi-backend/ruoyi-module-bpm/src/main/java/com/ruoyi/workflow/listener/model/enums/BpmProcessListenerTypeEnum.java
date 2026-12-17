package com.ruoyi.workflow.listener.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * BPM 流程监听器的类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "bpm_process_listener_type", name = "BPM 监听器类型",
        category = DictEnum.Category.BUSINESS, code = "type", label = "name")
public enum BpmProcessListenerTypeEnum {

    /**
     * 执行监听器。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 1)
    EXECUTION("execution", "执行监听器"),
    /**
     * 任务执行器。
     *
     * @since 1.0.0
     */
    @DictItem(label = "任务监听器", color = "success", sort = 1)
    TASK("task", "任务执行器");

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final String type;
    /**
     * 名称。
     *
     * @since 1.0.0
     */
    private final String name;

}
