package com.ruoyi.infra.job.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.framework.quartz.core.handler.JobHandler;
import com.ruoyi.infra.job.model.enums.JobLogStatusEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 定时任务的执行日志，映射表 {@code infra_job_log}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("infra_job_log")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobLogDO extends TenantBaseDO {

    /**
     * 日志编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "job_log_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long jobLogId;
    /**
     * 任务编号。
     * <p>
     * 关联 {@link JobDO#getJobId()}
     *
     * @since 1.0.0
     */
    private Long jobId;
    /**
     * 处理器的名字。
     * <p>
     * 冗余字段 {@link JobDO#getHandlerName()}
     *
     * @since 1.0.0
     */
    private String handlerName;
    /**
     * 处理器的参数。
     * <p>
     * 冗余字段 {@link JobDO#getHandlerParam()}
     *
     * @since 1.0.0
     */
    private String handlerParam;
    /**
     * 第几次执行。
     * <p>
     * 用于区分是不是重试执行。如果是重试执行，则 index 大于 1
     *
     * @since 1.0.0
     */
    private Integer executeIndex;

    /**
     * 开始执行时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime beginTime;
    /**
     * 结束执行时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime endTime;
    /**
     * 执行时长，单位：毫秒。
     *
     * @since 1.0.0
     */
    private Integer duration;
    /**
     * 状态。
     * <p>
     * 枚举 {@link JobLogStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 结果数据。
     * <p>
     * 成功时，使用 {@link JobHandler#execute(String)} 的结果
     * 失败时，使用 {@link JobHandler#execute(String)} 的异常堆栈
     *
     * @since 1.0.0
     */
    private String result;

}
