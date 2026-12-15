package com.ruoyi.infra.logger.service;

import com.ruoyi.framework.apilog.spi.ApiAccessLogCommonApi;
import com.ruoyi.framework.apilog.spi.dto.ApiAccessLogCreateReqDTO;
import com.ruoyi.infra.logger.service.ApiAccessLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * API 访问日志的跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class ApiAccessLogApiImpl implements ApiAccessLogCommonApi {

    /**
     * API 访问日志服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ApiAccessLogService apiAccessLogService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void createApiAccessLog(ApiAccessLogCreateReqDTO createDTO) {
        apiAccessLogService.createApiAccessLog(createDTO);
    }

}
