package com.ruoyi.framework.operatelog.spi;

import com.ruoyi.framework.operatelog.spi.dto.OperateLogCreateReqDTO;
import jakarta.validation.Valid;
import org.springframework.scheduling.annotation.Async;

/**
 * 操作日志跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface OperateLogCommonApi {

    /**
     * 创建操作日志。
     *
     * @param createReqDTO 请求
     * @since 1.0.0
     */
    void createOperateLog(@Valid OperateLogCreateReqDTO createReqDTO);

    /**
     * 【异步】创建操作日志。
     *
     * @param createReqDTO 请求
     * @since 1.0.0
     */
    @Async
    default void createOperateLogAsync(OperateLogCreateReqDTO createReqDTO) {
        createOperateLog(createReqDTO);
    }

}
