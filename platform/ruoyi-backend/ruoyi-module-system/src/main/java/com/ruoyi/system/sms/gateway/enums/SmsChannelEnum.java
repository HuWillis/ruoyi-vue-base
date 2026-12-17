package com.ruoyi.system.sms.gateway.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import cn.hutool.core.util.ArrayUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 短信渠道枚举。
 * <p>
 * 上游版本记录为 2021/1/25 10:56。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "system_sms_channel_code", name = "短信渠道编码",
        code = "code", label = "name")
public enum SmsChannelEnum {

    /**
     * 调试(钉钉)。
     *
     * @since 1.0.0
     */
    @DictItem(color = "info", sort = 0)
    DEBUG_DING_TALK("DEBUG_DING_TALK", "调试(钉钉)"),
    /**
     * 阿里云。
     *
     * @since 1.0.0
     */
    @DictItem(color = "primary", sort = 1)
    ALIYUN("ALIYUN", "阿里云"),
    /**
     * 腾讯云。
     *
     * @since 1.0.0
     */
    @DictItem(sort = 2)
    TENCENT("TENCENT", "腾讯云"),
    /**
     * 华为云。
     *
     * @since 1.0.0
     */
    @DictItem(sort = 3)
    HUAWEI("HUAWEI", "华为云"),
    /**
     * 七牛云。
     *
     * @since 1.0.0
     */
    @DictItem(sort = 4)
    QINIU("QINIU", "七牛云"),
    ;

    /**
     * 编码。
     *
     * @since 1.0.0
     */
    private final String code;
    /**
     * 名字。
     *
     * @since 1.0.0
     */
    private final String name;

    /**
     * 按编码查找匹配项。
     *
     * @param code 编码
     * @return 编码匹配的记录
     * @since 1.0.0
     */
    public static SmsChannelEnum getByCode(String code) {
        return ArrayUtil.firstMatch(o -> o.getCode().equals(code), values());
    }

}

