package com.ruoyi.system.sms.gateway.client.impl;

import com.ruoyi.system.sms.gateway.client.SmsClient;
import com.ruoyi.system.sms.gateway.property.SmsChannelProperties;
import lombok.extern.slf4j.Slf4j;

/**
 * 短信客户端的抽象类，提供模板方法，减少子类的冗余代码。
 * <p>
 * 上游版本记录为 2021/2/1 9:28。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public abstract class AbstractSmsClient implements SmsClient {

    /**
     * 短信渠道配置。
     *
     * @since 1.0.0
     */
    protected volatile SmsChannelProperties properties;

    /**
     * 创建 AbstractSmsClient 实例并初始化配置属性。
     *
     * @param properties 短信渠道配置类
     * @since 1.0.0
     */
    public AbstractSmsClient(SmsChannelProperties properties) {
        this.properties = properties;
    }

    /**
     * 初始化。
     *
     * @since 1.0.0
     */
    public final void init() {
        log.debug("[init][配置({}) 初始化完成]", properties);
    }

    /**
     * 刷新当前组件的状态。
     *
     * @param properties 短信渠道配置类
     * @since 1.0.0
     */
    public final void refresh(SmsChannelProperties properties) {
        // 判断是否更新
        if (properties.equals(this.properties)) {
            return;
        }
        log.info("[refresh][配置({})发生变化，重新初始化]", properties);
        this.properties = properties;
        this.init();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long getId() {
        return properties.getId();
    }

}
