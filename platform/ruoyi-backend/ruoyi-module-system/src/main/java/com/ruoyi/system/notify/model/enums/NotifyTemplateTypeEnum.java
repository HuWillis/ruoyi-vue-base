package com.ruoyi.system.notify.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
@DictEnum(type = "system_notify_template_type", name = "站内信模版的类型",
        category = DictEnum.Category.BUSINESS, code = "type")
public enum NotifyTemplateTypeEnum {

    /**
     * 系统消息。
     *
     * @since 1.0.0
     */
    @DictItem(label = "系统消息", color = "success", sort = 2)
    SYSTEM_MESSAGE(2),
    /**
     * 通知消息。
     *
     * @since 1.0.0
     */
    @DictItem(label = "通知公告", color = "primary", sort = 1)
    NOTIFICATION_MESSAGE(1);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
