package com.ruoyi.infra.logger.service;

import com.ruoyi.framework.apilog.spi.ApiErrorLogCommonApi;
import com.ruoyi.framework.apilog.spi.dto.ApiErrorLogCreateReqDTO;
import com.ruoyi.infra.logger.service.ApiErrorLogService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * API 访问日志的 API 接口
 *
 * @author 芋道源码
 */
@Service
@Validated
public class ApiErrorLogApiImpl implements ApiErrorLogCommonApi {

    @Resource
    private ApiErrorLogService apiErrorLogService;

    @Override
    public void createApiErrorLog(ApiErrorLogCreateReqDTO createDTO) {
        apiErrorLogService.createApiErrorLog(createDTO);
    }

}
