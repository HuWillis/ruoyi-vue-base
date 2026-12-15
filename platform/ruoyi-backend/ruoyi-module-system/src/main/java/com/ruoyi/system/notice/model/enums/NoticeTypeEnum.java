package com.ruoyi.system.notice.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通知类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum NoticeTypeEnum {

    /**
     * 通知。
     *
     * @since 1.0.0
     */
    NOTICE(1),
    /**
     * 公告。
     *
     * @since 1.0.0
     */
    ANNOUNCEMENT(2);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
