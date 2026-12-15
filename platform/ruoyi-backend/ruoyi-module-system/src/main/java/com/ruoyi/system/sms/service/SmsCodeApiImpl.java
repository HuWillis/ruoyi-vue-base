package com.ruoyi.system.sms.service;

import com.ruoyi.system.sms.api.SmsCodeApi;

import com.ruoyi.system.sms.api.dto.code.SmsCodeValidateReqDTO;
import com.ruoyi.system.sms.api.dto.code.SmsCodeSendReqDTO;
import com.ruoyi.system.sms.api.dto.code.SmsCodeUseReqDTO;
import com.ruoyi.system.sms.service.SmsCodeService;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;

/**
 * 短信验证码跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class SmsCodeApiImpl implements SmsCodeApi {

    /**
     * 短信验证码服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsCodeService smsCodeService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void sendSmsCode(SmsCodeSendReqDTO reqDTO) {
        smsCodeService.sendSmsCode(reqDTO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void useSmsCode(SmsCodeUseReqDTO reqDTO) {
        smsCodeService.useSmsCode(reqDTO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateSmsCode(SmsCodeValidateReqDTO reqDTO) {
        smsCodeService.validateSmsCode(reqDTO);
    }

}
