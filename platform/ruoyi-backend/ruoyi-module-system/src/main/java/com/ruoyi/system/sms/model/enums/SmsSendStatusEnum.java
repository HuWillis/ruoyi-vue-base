package com.ruoyi.system.sms.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 短信的发送状态枚举。
 * <p>
 * 创建时间为 2021/2/1 13:39。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "system_sms_send_status", name = "短信发送状态",
        category = DictEnum.Category.BUSINESS, code = "status")
public enum SmsSendStatusEnum {

    /**
     * 初始状态。
     *
     * @since 1.0.0
     */
    @DictItem(label = "初始化", color = "primary", sort = 0)
    INIT(0),
    /**
     * 发送成功。
     *
     * @since 1.0.0
     */
    @DictItem(label = "发送成功", color = "success", sort = 1)
    SUCCESS(10),
    /**
     * 发送失败。
     *
     * @since 1.0.0
     */
    @DictItem(label = "发送失败", color = "danger", sort = 2)
    FAILURE(20),
    /**
     * 忽略，即不发送。
     *
     * @since 1.0.0
     */
    @DictItem(label = "不发送", color = "info", sort = 3)
    IGNORE(30),
    ;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final int status;

}
