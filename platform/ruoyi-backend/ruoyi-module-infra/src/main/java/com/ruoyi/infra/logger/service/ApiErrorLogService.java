package com.ruoyi.infra.logger.service;

import com.ruoyi.framework.apilog.spi.dto.ApiErrorLogCreateReqDTO;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.infra.logger.model.vo.apierrorlog.ApiErrorLogPageReqVO;
import com.ruoyi.infra.logger.model.entity.ApiErrorLogDO;

/**
 * API 错误日志服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface ApiErrorLogService {

    /**
     * 创建 API 错误日志。
     *
     * @param createReqDTO API 错误日志
     * @since 1.0.0
     */
    void createApiErrorLog(ApiErrorLogCreateReqDTO createReqDTO);

    /**
     * 获取 API 错误日志。
     *
     * @param id 编号
     * @return API 错误日志
     * @since 1.0.0
     */
    ApiErrorLogDO getApiErrorLog(Long id);

    /**
     * 获取 API 错误日志分页。
     *
     * @param pageReqVO 分页查询
     * @return API 错误日志分页
     * @since 1.0.0
     */
    PageResult<ApiErrorLogDO> getApiErrorLogPage(ApiErrorLogPageReqVO pageReqVO);

    /**
     * 更新 API 错误日志已处理。
     *
     * @param id API 日志编号
     * @param processStatus 处理结果
     * @param processUserId 处理人
     * @since 1.0.0
     */
    void updateApiErrorLogProcess(Long id, Integer processStatus, Long processUserId);

    /**
     * 清理 exceedDay 天前的错误日志。
     *
     * @param exceedDay 超过多少天就进行清理
     * @param deleteLimit 清理的间隔条数
     * @return 本次清理的错误日志条数
     * @since 1.0.0
     */
    Integer cleanErrorLog(Integer exceedDay, Integer deleteLimit);

}
