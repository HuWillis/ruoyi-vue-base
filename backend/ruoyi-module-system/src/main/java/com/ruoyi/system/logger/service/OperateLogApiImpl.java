package com.ruoyi.system.logger.service;

import com.ruoyi.system.logger.api.OperateLogApi;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.operatelog.spi.dto.OperateLogCreateReqDTO;
import com.ruoyi.system.logger.api.dto.OperateLogPageReqDTO;
import com.ruoyi.system.logger.api.dto.OperateLogRespDTO;
import com.ruoyi.system.logger.model.entity.OperateLogDO;
import com.ruoyi.system.logger.service.OperateLogService;
import org.dromara.core.trans.anno.TransMethodResult;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 操作日志跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class OperateLogApiImpl implements OperateLogApi {

    /**
     * 操作日志服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OperateLogService operateLogService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void createOperateLog(OperateLogCreateReqDTO createReqDTO) {
        operateLogService.createOperateLog(createReqDTO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @TransMethodResult
    public PageResult<OperateLogRespDTO> getOperateLogPage(OperateLogPageReqDTO pageReqDTO) {
        PageResult<OperateLogDO> operateLogPage = operateLogService.getOperateLogPage(pageReqDTO);
        return BeanUtils.toBean(operateLogPage, OperateLogRespDTO.class);
    }

}
