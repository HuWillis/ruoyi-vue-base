package com.ruoyi.system.sms.messaging.consumer;

import com.ruoyi.system.sms.messaging.message.SmsSendMessage;
import com.ruoyi.system.sms.service.SmsSendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 针对 {@link SmsSendMessage} 的消费者。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class SmsSendConsumer {

    /**
     * 短信发送服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsSendService smsSendService;

    /**
     * 接收并处理推送的消息。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    @EventListener
    @Async // Spring Event 默认在 Producer 发送的线程，通过 @Async 实现异步
    public void onMessage(SmsSendMessage message) {
        log.info("[onMessage][消息内容({})]", message);
        smsSendService.doSendSms(message);
    }

}
