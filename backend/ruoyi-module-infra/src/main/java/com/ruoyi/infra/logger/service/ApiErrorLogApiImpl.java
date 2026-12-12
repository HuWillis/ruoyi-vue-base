package com.ruoyi.infra.logger.service;

import com.ruoyi.framework.apilog.spi.ApiErrorLogCommonApi;
import com.ruoyi.framework.apilog.spi.dto.ApiErrorLogCreateReqDTO;
import com.ruoyi.infra.logger.service.ApiErrorLogService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * API 访问日志的跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class ApiErrorLogApiImpl implements ApiErrorLogCommonApi {

    /**
     * API 错误日志服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ApiErrorLogService apiErrorLogService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void createApiErrorLog(ApiErrorLogCreateReqDTO createDTO) {
        apiErrorLogService.createApiErrorLog(createDTO);
    }

}
