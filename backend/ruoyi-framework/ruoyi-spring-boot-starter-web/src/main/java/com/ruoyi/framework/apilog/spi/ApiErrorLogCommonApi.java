package com.ruoyi.framework.apilog.spi;

import com.ruoyi.framework.apilog.spi.dto.ApiErrorLogCreateReqDTO;

import jakarta.validation.Valid;
import org.springframework.scheduling.annotation.Async;

/**
 * API 错误日志的跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface ApiErrorLogCommonApi {

    /**
     * 创建 API 错误日志。
     *
     * @param createDTO 创建信息
     * @since 1.0.0
     */
    void createApiErrorLog(@Valid ApiErrorLogCreateReqDTO createDTO);

    /**
     * 【异步】创建 API 异常日志。
     *
     * @param createDTO 异常日志 DTO
     * @since 1.0.0
     */
    @Async
    default void createApiErrorLogAsync(ApiErrorLogCreateReqDTO createDTO) {
        createApiErrorLog(createDTO);
    }

}
