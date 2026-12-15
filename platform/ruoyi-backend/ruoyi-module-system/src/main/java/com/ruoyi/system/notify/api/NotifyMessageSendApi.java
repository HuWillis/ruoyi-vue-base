package com.ruoyi.system.notify.api;

import com.ruoyi.system.notify.api.dto.NotifySendSingleToUserReqDTO;

import jakarta.validation.Valid;

/**
 * 站内信发送跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface NotifyMessageSendApi {

    /**
     * 发送单条站内信给 后台用户。
     *
     * @param reqDTO 发送请求
     * @return 发送消息 ID
     * @since 1.0.0
     */
    Long sendSingleMessageToAdmin(@Valid NotifySendSingleToUserReqDTO reqDTO);

    /**
     * 发送单条站内信给 Member 用户。
     *
     * @param reqDTO 发送请求
     * @return 发送消息 ID
     * @since 1.0.0
     */
    Long sendSingleMessageToMember(@Valid NotifySendSingleToUserReqDTO reqDTO);

}
