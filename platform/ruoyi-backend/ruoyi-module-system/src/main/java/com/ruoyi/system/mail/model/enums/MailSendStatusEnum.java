package com.ruoyi.system.mail.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 邮件的发送状态枚举。
 * <p>
 * 上游版本记录为 2022/4/10 13:39。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "system_mail_send_status", name = "邮件发送状态",
        category = DictEnum.Category.BUSINESS, code = "status")
public enum MailSendStatusEnum {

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
    @DictItem(label = "发送成功", color = "success", sort = 10)
    SUCCESS(10),
    /**
     * 发送失败。
     *
     * @since 1.0.0
     */
    @DictItem(label = "发送失败", color = "danger", sort = 20)
    FAILURE(20),
    /**
     * 忽略，即不发送。
     *
     * @since 1.0.0
     */
    @DictItem(label = "不发送", color = "info", sort = 30)
    IGNORE(30),
    ;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final int status;

}
