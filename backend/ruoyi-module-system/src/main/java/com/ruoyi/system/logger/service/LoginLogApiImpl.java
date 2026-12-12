package com.ruoyi.system.logger.service;

import com.ruoyi.system.logger.api.LoginLogApi;

import com.ruoyi.system.logger.api.dto.LoginLogCreateReqDTO;
import com.ruoyi.system.logger.service.LoginLogService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * 登录日志的跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class LoginLogApiImpl implements LoginLogApi {

    /**
     * 登录日志服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private LoginLogService loginLogService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void createLoginLog(LoginLogCreateReqDTO reqDTO) {
        loginLogService.createLoginLog(reqDTO);
    }

}
