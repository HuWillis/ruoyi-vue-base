package com.ruoyi.system.sms.service;

import com.ruoyi.system.sms.api.SmsSendApi;

import com.ruoyi.system.sms.api.dto.send.SmsSendSingleToUserReqDTO;
import com.ruoyi.system.sms.service.SmsSendService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * 短信发送跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class SmsSendApiImpl implements SmsSendApi {

    /**
     * 短信发送服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsSendService smsSendService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long sendSingleSmsToAdmin(SmsSendSingleToUserReqDTO reqDTO) {
        return smsSendService.sendSingleSmsToAdmin(reqDTO.getMobile(), reqDTO.getUserId(),
                reqDTO.getTemplateCode(), reqDTO.getTemplateParams());
    }

}
