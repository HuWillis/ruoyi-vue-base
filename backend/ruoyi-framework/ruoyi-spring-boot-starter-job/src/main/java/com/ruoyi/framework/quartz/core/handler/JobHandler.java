package com.ruoyi.framework.quartz.core.handler;

/**
 * 任务处理器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface JobHandler {

    /**
     * 执行任务。
     *
     * @param param 参数
     * @return 处理后的字符串
     * @throws Exception 异常
     * @since 1.0.0
     */
    String execute(String param) throws Exception;

}
