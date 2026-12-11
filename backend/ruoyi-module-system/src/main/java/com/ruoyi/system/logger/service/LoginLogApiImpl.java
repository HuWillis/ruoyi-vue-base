package com.ruoyi.system.logger.service;

import com.ruoyi.system.logger.api.LoginLogApi;

import com.ruoyi.system.logger.api.dto.LoginLogCreateReqDTO;
import com.ruoyi.system.logger.service.LoginLogService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * 登录日志的 API 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LoginLogApiImpl implements LoginLogApi {

    @Resource
    private LoginLogService loginLogService;

    @Override
    public void createLoginLog(LoginLogCreateReqDTO reqDTO) {
        loginLogService.createLoginLog(reqDTO);
    }

}
