package com.ruoyi.system.user.messaging.producer;

import com.ruoyi.system.user.api.event.AdminUserProfileUpdateMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * 管理员用户 Producer。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@Component
public class AdminUserProducer {

    /**
     * Spring应用上下文。
     *
     * @since 1.0.0
     */
    @Resource
    private ApplicationContext applicationContext;

    /**
     * 发送 {@link AdminUserProfileUpdateMessage} 消息。
     *
     * @param userId 用户编号
     * @param nickname 变更后的昵称（无变更传 null）
     * @param avatar 变更后的头像（无变更传 null）
     * @since 1.0.0
     */
    public void sendUserProfileUpdateMessage(Long userId, String nickname, String avatar) {
        applicationContext.publishEvent(new AdminUserProfileUpdateMessage()
                .setUserId(userId).setNickname(nickname).setAvatar(avatar));
    }

}
