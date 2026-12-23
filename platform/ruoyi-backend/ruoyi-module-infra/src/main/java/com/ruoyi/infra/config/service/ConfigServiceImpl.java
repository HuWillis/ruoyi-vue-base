package com.ruoyi.infra.config.service;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.infra.config.model.vo.ConfigPageReqVO;
import com.ruoyi.infra.config.model.vo.ConfigSaveReqVO;
import com.ruoyi.infra.config.convert.ConfigConvert;
import com.ruoyi.infra.config.model.entity.ConfigDO;
import com.ruoyi.infra.config.mapper.ConfigMapper;
import com.ruoyi.infra.config.model.enums.ConfigTypeEnum;
import com.google.common.annotations.VisibleForTesting;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.*;

/**
 * 参数配置服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Slf4j
@Validated
public class ConfigServiceImpl implements ConfigService {

    /**
     * 配置数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ConfigMapper configMapper;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createConfig(ConfigSaveReqVO createReqVO) {
        // 校验参数配置 key 的唯一性
        validateConfigKeyUnique(null, createReqVO.getKey());

        // 插入参数配置
        ConfigDO config = ConfigConvert.INSTANCE.convert(createReqVO);
        config.setType(ConfigTypeEnum.CUSTOM.getType());
        configMapper.insert(config.setConfigId(null));
        return config.getConfigId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateConfig(ConfigSaveReqVO updateReqVO) {
        // 校验自己存在
        validateConfigExists(updateReqVO.getId());
        // 校验参数配置 key 的唯一性
        validateConfigKeyUnique(updateReqVO.getId(), updateReqVO.getKey());

        // 更新参数配置
        ConfigDO updateObj = ConfigConvert.INSTANCE.convert(updateReqVO);
        if (configMapper.updateById(updateObj) == 0) {
            throw exception(CONFIG_NOT_EXISTS);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteConfig(Long id) {
        // 校验配置存在
        ConfigDO config = validateConfigExists(id);
        // 内置配置，不允许删除
        if (ConfigTypeEnum.SYSTEM.getType().equals(config.getType())) {
            throw exception(CONFIG_CAN_NOT_DELETE_SYSTEM_TYPE);
        }
        configMapper.deleteById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteConfigList(List<Long> ids) {
        // 校验是否有内置配置
        List<ConfigDO> configs = configMapper.selectByIds(ids);
        configs.forEach(config -> {
            if (ConfigTypeEnum.SYSTEM.getType().equals(config.getType())) {
                throw exception(CONFIG_CAN_NOT_DELETE_SYSTEM_TYPE);
            }
        });

        // 批量删除
        configMapper.deleteByIds(ids);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public ConfigDO getConfig(Long id) {
        return configMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public ConfigDO getConfigByKey(String key) {
        ConfigDO config = configMapper.selectByKey(key);
        Long tenantId = TenantContextHolder.getTenantId();
        if (config != null || tenantId == null || tenantId <= 0) {
            return config;
        }
        // 仅按键读取时回退到平台默认值，管理端编辑、删除和唯一性校验只针对本租户。
        return TenantUtils.execute(TenantUtils.GLOBAL_TENANT_ID, () -> configMapper.selectByKey(key));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<ConfigDO> getConfigPage(ConfigPageReqVO pageReqVO) {
        return configMapper.selectPage(pageReqVO);
    }

    /**
     * 校验配置是否存在。
     *
     * @param id 编号
     * @return 现存的配置，编号缺失或记录不存在时拒绝操作
     * @since 1.0.0
     */
    @VisibleForTesting
    public ConfigDO validateConfigExists(Long id) {
        if (id == null) {
            throw exception(CONFIG_NOT_EXISTS);
        }
        ConfigDO config = configMapper.selectById(id);
        if (config == null) {
            throw exception(CONFIG_NOT_EXISTS);
        }
        return config;
    }

    /**
     * 校验配置键是否唯一。
     *
     * @param id 编号
     * @param key 键
     * @since 1.0.0
     */
    @VisibleForTesting
    public void validateConfigKeyUnique(Long id, String key) {
        ConfigDO config = configMapper.selectByKey(key);
        if (config == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的参数配置
        if (id == null) {
            throw exception(CONFIG_KEY_DUPLICATE);
        }
        if (!config.getConfigId().equals(id)) {
            throw exception(CONFIG_KEY_DUPLICATE);
        }
    }

}
