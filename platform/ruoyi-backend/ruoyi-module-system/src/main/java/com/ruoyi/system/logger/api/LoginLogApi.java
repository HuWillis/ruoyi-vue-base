package com.ruoyi.system.logger.api;

import com.ruoyi.system.logger.api.dto.LoginLogCreateReqDTO;

import jakarta.validation.Valid;

/**
 * 登录日志的跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface LoginLogApi {

    /**
     * 创建登录日志。
     *
     * @param reqDTO 日志信息
     * @since 1.0.0
     */
    void createLoginLog(@Valid LoginLogCreateReqDTO reqDTO);

}
