package com.ruoyi.system.logger.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.logger.api.dto.LoginLogCreateReqDTO;
import com.ruoyi.system.logger.model.vo.loginlog.LoginLogPageReqVO;
import com.ruoyi.system.logger.model.entity.LoginLogDO;

import jakarta.validation.Valid;

/**
 * 登录日志服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface LoginLogService {

    /**
     * 获取登录日志。
     *
     * @param id 编号
     * @return 登录日志
     * @since 1.0.0
     */
    LoginLogDO getLoginLog(Long id);

    /**
     * 获取登录日志分页。
     *
     * @param pageReqVO 分页条件
     * @return 登录日志分页
     * @since 1.0.0
     */
    PageResult<LoginLogDO> getLoginLogPage(LoginLogPageReqVO pageReqVO);

    /**
     * 创建登录日志。
     *
     * @param reqDTO 日志信息
     * @since 1.0.0
     */
    void createLoginLog(@Valid LoginLogCreateReqDTO reqDTO);

}
