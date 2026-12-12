package com.ruoyi.framework.translate.config;

import com.ruoyi.framework.translate.core.TranslateUtils;
import org.dromara.trans.config.EasyTransMybatisPlusConfig;
import org.dromara.trans.config.TransServiceConfig;
import org.dromara.trans.service.impl.TransService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;

// 解决 Easy-Trans 自动配置顺序问题，详见 https://t.zsxq.com/nX3vi
/**
 * 配置响应字段的翻译组件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AutoConfiguration(after = {
        EasyTransMybatisPlusConfig.class,
        TransServiceConfig.class
})
public class RuoyiTranslateAutoConfiguration {

    /**
     * 绑定字段翻译服务供通用工具调用。
     *
     * @param transService 字段翻译服务
     * @return 交由 Spring 管理的 TranslateUtils 实例
     * @since 1.0.0
     */
    @Bean
    @ConditionalOnBean(TransService.class)
    @SuppressWarnings("InstantiationOfUtilityClass")
    public TranslateUtils translateUtils(TransService transService) {
        TranslateUtils.init(transService);
        return new TranslateUtils();
    }

}
