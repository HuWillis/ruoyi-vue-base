package com.ruoyi.framework.apilog.spi;

import com.ruoyi.framework.apilog.spi.dto.ApiAccessLogCreateReqDTO;
import jakarta.validation.Valid;
import org.springframework.scheduling.annotation.Async;

/**
 * API 访问日志的跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface ApiAccessLogCommonApi {

    /**
     * 创建 API 访问日志。
     *
     * @param createDTO 创建信息
     * @since 1.0.0
     */
    void createApiAccessLog(@Valid ApiAccessLogCreateReqDTO createDTO);

    /**
     * 【异步】创建 API 访问日志。
     *
     * @param createDTO 访问日志 DTO
     * @since 1.0.0
     */
    @Async
    default void createApiAccessLogAsync(ApiAccessLogCreateReqDTO createDTO) {
        createApiAccessLog(createDTO);
    }

}
