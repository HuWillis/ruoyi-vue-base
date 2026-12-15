package com.ruoyi.system.mail.messaging.consumer;

import com.ruoyi.system.mail.messaging.message.MailSendMessage;
import com.ruoyi.system.mail.service.MailSendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 针对 {@link MailSendMessage} 的消费者。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class MailSendConsumer {

    /**
     * 邮件发送服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private MailSendService mailSendService;

    /**
     * 接收并处理推送的消息。
     *
     * @param message 消息内容
     * @since 1.0.0
     */
    @EventListener
    @Async // Spring Event 默认在 Producer 发送的线程，通过 @Async 实现异步
    public void onMessage(MailSendMessage message) {
        log.info("[onMessage][消息内容({})]", message);
        mailSendService.doSendMail(message);
    }

}
