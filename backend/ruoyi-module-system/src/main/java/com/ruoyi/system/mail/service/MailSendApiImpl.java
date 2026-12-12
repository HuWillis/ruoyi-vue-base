package com.ruoyi.system.mail.service;

import com.ruoyi.system.mail.api.MailSendApi;

import com.ruoyi.system.mail.api.dto.MailSendSingleToUserReqDTO;
import com.ruoyi.system.mail.service.MailSendService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * 邮件发送跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class MailSendApiImpl implements MailSendApi {

    /**
     * 邮件发送服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private MailSendService mailSendService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long sendSingleMailToAdmin(MailSendSingleToUserReqDTO reqDTO) {
        return mailSendService.sendSingleMailToAdmin(reqDTO.getUserId(),
                reqDTO.getToMails(), reqDTO.getCcMails(), reqDTO.getBccMails(),
                reqDTO.getTemplateCode(), reqDTO.getTemplateParams(), reqDTO.getAttachments());
    }

}
