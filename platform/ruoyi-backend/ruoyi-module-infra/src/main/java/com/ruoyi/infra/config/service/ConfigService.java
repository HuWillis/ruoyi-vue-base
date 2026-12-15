package com.ruoyi.infra.config.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.infra.config.model.vo.ConfigPageReqVO;
import com.ruoyi.infra.config.model.vo.ConfigSaveReqVO;
import com.ruoyi.infra.config.model.entity.ConfigDO;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 参数配置服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface ConfigService {

    /**
     * 创建参数配置。
     *
     * @param createReqVO 创建信息
     * @return 配置编号
     * @since 1.0.0
     */
    Long createConfig(@Valid ConfigSaveReqVO createReqVO);

    /**
     * 更新参数配置。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateConfig(@Valid ConfigSaveReqVO updateReqVO);

    /**
     * 删除参数配置。
     *
     * @param id 配置编号
     * @since 1.0.0
     */
    void deleteConfig(Long id);

    /**
     * 批量删除参数配置。
     *
     * @param ids 配置编号列表
     * @since 1.0.0
     */
    void deleteConfigList(List<Long> ids);

    /**
     * 获取参数配置。
     *
     * @param id 配置编号
     * @return 参数配置
     * @since 1.0.0
     */
    ConfigDO getConfig(Long id);

    /**
     * 根据参数键，获取参数配置。
     *
     * @param key 配置键
     * @return 参数配置
     * @since 1.0.0
     */
    ConfigDO getConfigByKey(String key);

    /**
     * 获取参数配置分页列表。
     *
     * @param reqVO 分页条件
     * @return 分页列表
     * @since 1.0.0
     */
    PageResult<ConfigDO> getConfigPage(ConfigPageReqVO reqVO);

}
