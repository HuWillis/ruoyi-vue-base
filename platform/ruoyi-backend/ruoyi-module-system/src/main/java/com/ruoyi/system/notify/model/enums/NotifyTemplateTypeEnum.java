package com.ruoyi.system.notify.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通知模板类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum NotifyTemplateTypeEnum {

    /**
     * 系统消息。
     *
     * @since 1.0.0
     */
    SYSTEM_MESSAGE(2),
    /**
     * 通知消息。
     *
     * @since 1.0.0
     */
    NOTIFICATION_MESSAGE(1);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
