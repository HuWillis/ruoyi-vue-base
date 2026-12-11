package com.ruoyi.infra.logger.service;

import com.ruoyi.framework.apilog.spi.ApiAccessLogCommonApi;
import com.ruoyi.framework.apilog.spi.dto.ApiAccessLogCreateReqDTO;
import com.ruoyi.infra.logger.service.ApiAccessLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * API 访问日志的 API 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class ApiAccessLogApiImpl implements ApiAccessLogCommonApi {

    @Resource
    private ApiAccessLogService apiAccessLogService;

    @Override
    public void createApiAccessLog(ApiAccessLogCreateReqDTO createDTO) {
        apiAccessLogService.createApiAccessLog(createDTO);
    }

}
