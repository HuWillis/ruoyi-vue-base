package com.ruoyi.system.sms.api.dto.send;

import com.ruoyi.common.validation.Mobile;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.util.Map;

/**
 * 短信发送给 Admin 或者 Member 用户。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SmsSendSingleToUserReqDTO {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 手机号。
     *
     * @since 1.0.0
     */
    @Mobile
    private String mobile;
    /**
     * 短信模板编号。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "短信模板编号不能为空")
    private String templateCode;
    /**
     * 短信模板参数。
     *
     * @since 1.0.0
     */
    private Map<String, Object> templateParams;

}
