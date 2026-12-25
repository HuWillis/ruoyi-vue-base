package com.ruoyi.infra.logger.service;

import com.ruoyi.framework.apilog.spi.dto.ApiAccessLogCreateReqDTO;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.infra.logger.model.vo.apiaccesslog.ApiAccessLogPageReqVO;
import com.ruoyi.infra.logger.model.entity.ApiAccessLogDO;

/**
 * API 访问日志服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface ApiAccessLogService {

    /**
     * 创建 API 访问日志。
     *
     * @param createReqDTO API 访问日志
     * @since 1.0.0
     */
    void createApiAccessLog(ApiAccessLogCreateReqDTO createReqDTO);

    /**
     * 获取 API 访问日志。
     *
     * @param id 编号
     * @return API 访问日志
     * @since 1.0.0
     */
    ApiAccessLogDO getApiAccessLog(Long id);

    /**
     * 获取 API 访问日志分页。
     *
     * @param pageReqVO 分页查询
     * @return API 访问日志分页
     * @since 1.0.0
     */
    PageResult<ApiAccessLogDO> getApiAccessLogPage(ApiAccessLogPageReqVO pageReqVO);

    /**
     * 分批清理过期访问日志，所有批次共用本轮开始时计算的截止时间。
     *
     * @param exceedDay 保留天数，0 表示清理本轮开始前的日志
     * @param deleteLimit 每批最多删除的条数，必须大于 0
     * @return 本轮实际删除的访问日志总数，无过期记录时为 0
     * @throws IllegalArgumentException 保留天数为负数或每批条数不为正数
     * @throws ArithmeticException 累计删除条数超出整数范围
     * @since 1.0.0
     */
    Integer cleanAccessLog(Integer exceedDay, Integer deleteLimit);

}
