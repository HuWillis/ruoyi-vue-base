package com.ruoyi.system.sms.messaging.message;

import com.ruoyi.common.core.KeyValue;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 短信发送消息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class SmsSendMessage {

    /**
     * 短信日志编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "短信日志编号不能为空")
    private Long logId;
    /**
     * 手机号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "手机号不能为空")
    private String mobile;
    /**
     * 短信渠道编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "短信渠道编号不能为空")
    private Long channelId;
    /**
     * 短信 API 的模板编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "短信 API 的模板编号不能为空")
    private String apiTemplateId;
    /**
     * 短信模板参数。
     *
     * @since 1.0.0
     */
    private List<KeyValue<String, Object>> templateParams;

}
