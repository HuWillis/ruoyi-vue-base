package com.ruoyi.system.sms.messaging.producer;

import com.ruoyi.common.core.KeyValue;
import com.ruoyi.system.sms.messaging.message.SmsSendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * Sms 短信相关消息的 Producer。
 * <p>
 * 上游版本记录为 2021/3/9 16:35。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@Component
public class SmsProducer {

    /**
     * Spring应用上下文。
     *
     * @since 1.0.0
     */
    @Resource
    private ApplicationContext applicationContext;

    /**
     * 发送 {@link SmsSendMessage} 消息。
     *
     * @param logId 短信日志编号
     * @param mobile 手机号
     * @param channelId 渠道编号
     * @param apiTemplateId 短信模板编号
     * @param templateParams 短信模板参数
     * @since 1.0.0
     */
    public void sendSmsSendMessage(Long logId, String mobile,
                                   Long channelId, String apiTemplateId, List<KeyValue<String, Object>> templateParams) {
        SmsSendMessage message = new SmsSendMessage().setLogId(logId).setMobile(mobile);
        message.setChannelId(channelId).setApiTemplateId(apiTemplateId).setTemplateParams(templateParams);
        applicationContext.publishEvent(message);
    }

}
