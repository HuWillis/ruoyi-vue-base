package com.ruoyi.infra.config.service;

import com.ruoyi.infra.config.api.ConfigApi;

import com.ruoyi.infra.config.model.entity.ConfigDO;
import com.ruoyi.infra.config.service.ConfigService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 参数配置跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class ConfigApiImpl implements ConfigApi {

    /**
     * 参数配置服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ConfigService configService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String getConfigValueByKey(String key) {
        ConfigDO config = configService.getConfigByKey(key);
        return config != null ? config.getValue() : null;
    }

}
