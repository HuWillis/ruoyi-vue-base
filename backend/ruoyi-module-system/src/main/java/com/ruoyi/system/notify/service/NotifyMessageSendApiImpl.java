package com.ruoyi.system.notify.service;

import com.ruoyi.system.notify.api.NotifyMessageSendApi;

import com.ruoyi.system.notify.api.dto.NotifySendSingleToUserReqDTO;
import com.ruoyi.system.notify.service.NotifySendService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * 站内信发送跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class NotifyMessageSendApiImpl implements NotifyMessageSendApi {

    /**
     * 站内信发送服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private NotifySendService notifySendService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long sendSingleMessageToAdmin(NotifySendSingleToUserReqDTO reqDTO) {
        return notifySendService.sendSingleNotifyToAdmin(reqDTO.getUserId(),
                reqDTO.getTemplateCode(), reqDTO.getTemplateParams());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long sendSingleMessageToMember(NotifySendSingleToUserReqDTO reqDTO) {
        return notifySendService.sendSingleNotifyToMember(reqDTO.getUserId(),
                reqDTO.getTemplateCode(), reqDTO.getTemplateParams());
    }

}
