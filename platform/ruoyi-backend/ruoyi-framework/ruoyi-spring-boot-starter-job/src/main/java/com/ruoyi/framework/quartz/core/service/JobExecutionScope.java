package com.ruoyi.framework.quartz.core.service;

import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * 在任务和执行日志写入之前确定本次调度的执行范围。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface JobExecutionScope {

    /**
     * 包裹单次任务及其日志，调度失败由 Quartz 按原有策略处理。
     *
     * @param context 本次 Quartz 调用
     * @param action 单次执行逻辑
     * @throws JobExecutionException 执行失败或调度归属无效
     * @since 1.0.0
     */
    void execute(JobExecutionContext context, Execution action) throws JobExecutionException;

    /**
     * 已选定执行范围内的任务。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @FunctionalInterface
    interface Execution {

        /**
         * 执行处理器并记录本次结果。
         *
         * @throws JobExecutionException 失败时携带重试信息
         * @since 1.0.0
         */
        void run() throws JobExecutionException;
    }
}
