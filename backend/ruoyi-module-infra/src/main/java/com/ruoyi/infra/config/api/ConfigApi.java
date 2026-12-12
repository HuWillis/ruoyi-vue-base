package com.ruoyi.infra.config.api;

/**
 * 参数配置跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface ConfigApi {


    /**
     * 根据参数键查询参数值。
     *
     * @param key 参数键
     * @return 参数值
     * @since 1.0.0
     */
    String getConfigValueByKey(String key);

}
