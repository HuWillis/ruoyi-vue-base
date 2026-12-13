package com.ruoyi.system.sms.api;

import com.ruoyi.system.sms.api.dto.send.SmsSendSingleToUserReqDTO;

import jakarta.validation.Valid;

/**
 * 短信发送跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SmsSendApi {

    /**
     * 发送单条短信给 后台用户。
     * <p>
     * 在 mobile 为空时，使用 userId 加载对应 Admin 的手机号
     *
     * @param reqDTO 发送请求
     * @return 发送日志编号
     * @since 1.0.0
     */
    Long sendSingleSmsToAdmin(@Valid SmsSendSingleToUserReqDTO reqDTO);

}
