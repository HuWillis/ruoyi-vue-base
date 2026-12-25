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
     * 分批清理过期错误日志，所有批次共用本轮开始时计算的截止时间。
     *
     * @param exceedDay 保留天数，0 表示清理本轮开始前的日志
     * @param deleteLimit 每批最多删除的条数，必须大于 0
     * @return 本轮实际删除的错误日志总数，无过期记录时为 0
     * @throws IllegalArgumentException 保留天数为负数或每批条数不为正数
     * @throws ArithmeticException 累计删除条数超出整数范围
     * @since 1.0.0
     */
    Integer cleanErrorLog(Integer exceedDay, Integer deleteLimit);

}
