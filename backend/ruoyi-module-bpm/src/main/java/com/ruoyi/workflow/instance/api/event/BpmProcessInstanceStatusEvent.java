package com.ruoyi.workflow.instance.api.event;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * 流程实例的状态（结果）发生变化的 Event。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@SuppressWarnings("ALL")
@Data
public class BpmProcessInstanceStatusEvent extends ApplicationEvent {

    /**
     * 流程实例的编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "流程实例的编号不能为空")
    private String id;
    /**
     * 流程实例的 key。
     *
     * @since 1.0.0
     */
    @NotNull(message = "流程实例的 key 不能为空")
    private String processDefinitionKey;
    /**
     * 流程实例的结果。
     *
     * @since 1.0.0
     */
    @NotNull(message = "流程实例的状态不能为空")
    private Integer status;
    /**
     * 流程实例结束的原因。
     *
     * @since 1.0.0
     */
    private String reason;

    /**
     * 流程实例对应的业务标识。
     * <p>
     * 例如，请假
     *
     * @since 1.0.0
     */
    private String businessKey;

    /**
     * 创建 BpmProcessInstanceStatusEvent 实例并初始化源数据。
     *
     * @param source 源数据
     * @since 1.0.0
     */
    public BpmProcessInstanceStatusEvent(Object source) {
        super(source);
    }

}
