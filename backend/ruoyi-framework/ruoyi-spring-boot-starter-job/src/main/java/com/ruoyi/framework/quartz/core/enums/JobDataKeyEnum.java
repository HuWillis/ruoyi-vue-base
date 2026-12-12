package com.ruoyi.framework.quartz.core.enums;

/**
 * Quartz Job Data 的 key 枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public enum JobDataKeyEnum {

    /**
     * 定时任务编号。
     *
     * @since 1.0.0
     */
    JOB_ID,
    /**
     * 任务处理器名称。
     *
     * @since 1.0.0
     */
    JOB_HANDLER_NAME,
    /**
     * 任务处理参数。
     *
     * @since 1.0.0
     */
    JOB_HANDLER_PARAM,
    /**
     * 最大重试次数。
     *
     * @since 1.0.0
     */
    JOB_RETRY_COUNT,
    /**
     * 每次重试间隔。
     *
     * @since 1.0.0
     */
    JOB_RETRY_INTERVAL,

}
