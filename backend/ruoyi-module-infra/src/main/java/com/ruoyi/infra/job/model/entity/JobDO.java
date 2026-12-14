package com.ruoyi.infra.job.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.infra.job.model.enums.JobStatusEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 定时任务持久化对象，映射表 {@code infra_job}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("infra_job")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDO extends TenantBaseDO {

    /**
     * 系统租户执行一次。
     *
     * @since 1.0.0
     */
    public static final Integer PLATFORM = 1;

    /**
     * 按有效租户逐个执行。
     *
     * @since 1.0.0
     */
    public static final Integer EACH_TENANT = 2;

    /**
     * 仅配置所属租户执行。
     *
     * @since 1.0.0
     */
    public static final Integer OWN_TENANT = 3;

    /**
     * 任务编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "job_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long jobId;
    /**
     * 任务名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 任务状态。
     * <p>
     * 枚举 {@link JobStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 处理器的名字。
     *
     * @since 1.0.0
     */
    private String handlerName;
    /**
     * 处理器的参数。
     *
     * @since 1.0.0
     */
    private String handlerParam;
    /**
     * CRON 表达式。
     *
     * @since 1.0.0
     */
    private String cronExpression;

    // ========== 重试相关字段 ==========
    /**
     * 重试次数。
     * <p>
     * 如果不重试，则设置为 0
     *
     * @since 1.0.0
     */
    private Integer retryCount;
    /**
     * 重试间隔，单位：毫秒。
     * <p>
     * 如果没有间隔，则设置为 0
     *
     * @since 1.0.0
     */
    private Integer retryInterval;

    // ========== 监控相关字段 ==========
    /**
     * 监控超时时间，单位：毫秒。
     * <p>
     * 为空时，表示不监控
     * <p>
     * 注意，这里的超时的目的，不是进行任务的取消，而是告警任务的执行时间过长
     *
     * @since 1.0.0
     */
    private Integer monitorTimeout;

    /**
     * 调度范围，1 为平台，2 为逐租户，3 为本租户。
     *
     * @since 1.0.0
     */
    private Integer jobType;

}
