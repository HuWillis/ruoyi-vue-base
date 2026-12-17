package com.ruoyi.system.sms.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 短信的接收状态枚举。
 * <p>
 * 创建时间为 2021/2/1 13:39。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "system_sms_receive_status", name = "短信接收状态",
        category = DictEnum.Category.BUSINESS, code = "status")
public enum SmsReceiveStatusEnum {

    /**
     * 初始状态。
     *
     * @since 1.0.0
     */
    @DictItem(label = "等待结果", color = "primary", sort = 0)
    INIT(0),
    /**
     * 接收成功。
     *
     * @since 1.0.0
     */
    @DictItem(label = "接收成功", color = "success", sort = 1)
    SUCCESS(10),
    /**
     * 接收失败。
     *
     * @since 1.0.0
     */
    @DictItem(label = "接收失败", color = "danger", sort = 2)
    FAILURE(20),
    ;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final int status;

}
