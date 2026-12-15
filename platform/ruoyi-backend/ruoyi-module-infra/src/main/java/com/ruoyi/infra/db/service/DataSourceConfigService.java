package com.ruoyi.infra.db.service;

import com.ruoyi.infra.db.model.vo.DataSourceConfigSaveReqVO;
import com.ruoyi.infra.db.model.entity.DataSourceConfigDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 数据源配置服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DataSourceConfigService {

    /**
     * 创建数据源配置。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createDataSourceConfig(@Valid DataSourceConfigSaveReqVO createReqVO);

    /**
     * 更新数据源配置。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateDataSourceConfig(@Valid DataSourceConfigSaveReqVO updateReqVO);

    /**
     * 删除数据源配置。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteDataSourceConfig(Long id);

    /**
     * 批量删除数据源配置。
     *
     * @param ids 编号列表
     * @since 1.0.0
     */
    void deleteDataSourceConfigList(List<Long> ids);

    /**
     * 获取数据源配置。
     *
     * @param id 编号
     * @return 数据源配置
     * @since 1.0.0
     */
    DataSourceConfigDO getDataSourceConfig(Long id);

    /**
     * 获取数据源配置列表。
     *
     * @return 数据源配置列表
     * @since 1.0.0
     */
    List<DataSourceConfigDO> getDataSourceConfigList();

}
