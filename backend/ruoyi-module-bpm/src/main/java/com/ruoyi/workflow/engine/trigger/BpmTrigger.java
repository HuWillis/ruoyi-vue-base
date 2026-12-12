package com.ruoyi.workflow.engine.trigger;

import com.ruoyi.workflow.model.enums.BpmTriggerTypeEnum;

/**
 * BPM 触发器接口。
 *
 * <p>
 * 处理不同的动作
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmTrigger {

    /**
     * 对应触发器类型。
     *
     * @return 触发器类型
     * @since 1.0.0
     */
    BpmTriggerTypeEnum getType();

    /**
     * 触发器执行。
     *
     * @param processInstanceId 流程实例编号
     * @param param 触发器参数
     * @since 1.0.0
     */
    void execute(String processInstanceId, String param);

}
