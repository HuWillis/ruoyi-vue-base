package com.ruoyi.system.logger.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.operatelog.spi.dto.OperateLogCreateReqDTO;
import com.ruoyi.system.logger.api.dto.OperateLogPageReqDTO;
import com.ruoyi.system.logger.model.vo.operatelog.OperateLogPageReqVO;
import com.ruoyi.system.logger.model.entity.OperateLogDO;

/**
 * 操作日志服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface OperateLogService {

    /**
     * 记录操作日志。
     *
     * @param createReqDTO 创建请求
     * @since 1.0.0
     */
    void createOperateLog(OperateLogCreateReqDTO createReqDTO);

    /**
     * 获取操作日志。
     *
     * @param id 编号
     * @return 操作日志
     * @since 1.0.0
     */
    OperateLogDO getOperateLog(Long id);

    /**
     * 获取操作日志分页列表。
     *
     * @param pageReqVO 分页条件
     * @return 操作日志分页列表
     * @since 1.0.0
     */
    PageResult<OperateLogDO> getOperateLogPage(OperateLogPageReqVO pageReqVO);

    /**
     * 获取操作日志分页列表。
     *
     * @param pageReqVO 分页条件
     * @return 操作日志分页列表
     * @since 1.0.0
     */
    PageResult<OperateLogDO> getOperateLogPage(OperateLogPageReqDTO pageReqVO);

}
