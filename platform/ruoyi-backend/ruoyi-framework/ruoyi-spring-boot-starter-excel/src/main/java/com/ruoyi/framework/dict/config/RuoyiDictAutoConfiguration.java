package com.ruoyi.framework.dict.config;

import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * 为字典工具绑定字典数据查询接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration
public class RuoyiDictAutoConfiguration {

    /**
     * 为字典工具绑定字典数据查询服务。
     *
     * @param dictDataApi 字典数据跨模块接口
     * @return 交由 Spring 管理的 DictFrameworkUtils 实例
     * @since 1.0.0
     */
    @Bean
    @SuppressWarnings("InstantiationOfUtilityClass")
    public DictFrameworkUtils dictUtils(DictDataCommonApi dictDataApi) {
        DictFrameworkUtils.init(dictDataApi);
        return new DictFrameworkUtils();
    }

}
