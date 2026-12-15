package com.ruoyi.system.logger.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.logger.api.dto.LoginLogCreateReqDTO;
import com.ruoyi.system.logger.model.vo.loginlog.LoginLogPageReqVO;
import com.ruoyi.system.logger.model.entity.LoginLogDO;
import com.ruoyi.system.logger.mapper.LoginLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * 登录日志服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class LoginLogServiceImpl implements LoginLogService {

    /**
     * 登录日志数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private LoginLogMapper loginLogMapper;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LoginLogDO getLoginLog(Long id) {
        return loginLogMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<LoginLogDO> getLoginLogPage(LoginLogPageReqVO pageReqVO) {
        return loginLogMapper.selectPage(pageReqVO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void createLoginLog(LoginLogCreateReqDTO reqDTO) {
        LoginLogDO loginLog = BeanUtils.toBean(reqDTO, LoginLogDO.class);
        loginLogMapper.insert(loginLog);
    }

}
