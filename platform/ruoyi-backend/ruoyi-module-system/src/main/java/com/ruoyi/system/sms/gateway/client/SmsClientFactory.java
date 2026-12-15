package com.ruoyi.system.sms.gateway.client;

import com.ruoyi.system.sms.gateway.property.SmsChannelProperties;

/**
 * 短信客户端的工厂接口。
 * <p>
 * 上游版本记录为 2021/1/28 14:01。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SmsClientFactory {

    /**
     * 获取短信 Client。
     *
     * @param channelId 渠道编号
     * @return 短信 Client
     * @since 1.0.0
     */
    SmsClient getSmsClient(Long channelId);

    /**
     * 获取短信 Client。
     *
     * @param channelCode 渠道编码
     * @return 短信 Client
     * @since 1.0.0
     */
    SmsClient getSmsClient(String channelCode);

    /**
     * 创建短信 Client。
     *
     * @param properties 配置对象
     * @return 短信 Client
     * @since 1.0.0
     */
    SmsClient createOrUpdateSmsClient(SmsChannelProperties properties);

}
