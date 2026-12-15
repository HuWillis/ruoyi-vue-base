package com.ruoyi.system.notify.api.dto;

import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

/**
 * 站内信发送给 Admin 或者 Member 用户。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class NotifySendSingleToUserReqDTO {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "用户编号不能为空")
    private Long userId;

    /**
     * 站内信模板编号。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "站内信模板编号不能为空")
    private String templateCode;

    /**
     * 站内信模板参数。
     *
     * @since 1.0.0
     */
    private Map<String, Object> templateParams;
}
