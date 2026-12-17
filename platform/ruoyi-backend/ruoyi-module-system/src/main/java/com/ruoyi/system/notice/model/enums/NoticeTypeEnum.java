package com.ruoyi.system.notice.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "system_notice_type", name = "通知类型",
        category = DictEnum.Category.BUSINESS, code = "type")
public enum NoticeTypeEnum {

    /**
     * 通知。
     *
     * @since 1.0.0
     */
    @DictItem(label = "通知", color = "success", sort = 1)
    NOTICE(1),
    /**
     * 公告。
     *
     * @since 1.0.0
     */
    @DictItem(label = "公告", color = "info", sort = 2)
    ANNOUNCEMENT(2);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
