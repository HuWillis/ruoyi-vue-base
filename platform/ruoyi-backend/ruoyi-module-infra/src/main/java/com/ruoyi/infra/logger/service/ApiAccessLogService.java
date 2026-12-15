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
     * 清理 exceedDay 天前的访问日志。
     *
     * @param exceedDay 超过多少天就进行清理
     * @param deleteLimit 清理的间隔条数
     * @return 本次清理的访问日志条数
     * @since 1.0.0
     */
    Integer cleanAccessLog(Integer exceedDay, Integer deleteLimit);

}
