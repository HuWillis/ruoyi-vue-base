package com.ruoyi.workflow.listener.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.workflow.listener.model.enums.BpmProcessListenerTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * BPM 流程监听器持久化对象，映射表 {@code bpm_process_listener}。
 * <p>
 * 目的：本质上它是流程监听器的模版，用于 BPMN 在设计时，直接选择这些模版
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "bpm_process_listener")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmProcessListenerDO extends TenantBaseDO {

    /**
     * 主键 ID，自增。
     *
     * @since 1.0.0
     */
    @TableId(value = "process_listener_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long processListenerId;
    /**
     * 监听器名字。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 状态。
     * <p>
     * 枚举 {@link com.ruoyi.common.enums.CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 监听类型。
     * <p>
     * 枚举 {@link BpmProcessListenerTypeEnum}
     * <p>
     * 1. execution：ExecutionListener <a href="https://tkjohn.github.io/flowable-userguide/#executionListeners">执行监听器</a>
     * 2. task：TaskListener <a href="https://tkjohn.github.io/flowable-userguide/#taskListeners">任务监听器</a>
     *
     * @since 1.0.0
     */
    private String type;
    /**
     * 监听事件。
     * <p>
     * execution 时：start、end
     * task 时：create 创建、assignment 指派、complete 完成、delete 删除、update 更新、timeout 超时
     *
     * @since 1.0.0
     */
    private String event;

    /**
     * 值类型。
     * <p>
     * 1. class：Java 类，ExecutionListener 需要 {@link org.flowable.engine.delegate.JavaDelegate}，TaskListener 需要 {@link org.flowable.engine.delegate.TaskListener}
     * 2. delegateExpression：委托表达式，在 class 的基础上，需要注册到 Spring 容器里，后续表达式通过 Spring Bean 名称即可
     * 3. expression：表达式，一个普通类的普通方法，将这个普通类注册到 Spring 容器中，然后表达式中还可以执行这个类中的方法
     *
     * @since 1.0.0
     */
    private String valueType;
    /**
     * 值。
     *
     * @since 1.0.0
     */
    private String value;

}
