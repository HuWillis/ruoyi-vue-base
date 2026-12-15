package com.ruoyi.system.sms.service;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.sms.api.dto.code.SmsCodeValidateReqDTO;
import com.ruoyi.system.sms.api.dto.code.SmsCodeSendReqDTO;
import com.ruoyi.system.sms.api.dto.code.SmsCodeUseReqDTO;

import jakarta.validation.Valid;

/**
 * 短信验证码服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SmsCodeService {

    /**
     * 创建短信验证码，并进行发送。
     *
     * @param reqDTO 发送请求
     * @since 1.0.0
     */
    void sendSmsCode(@Valid SmsCodeSendReqDTO reqDTO);

    /**
     * 验证短信验证码，并进行使用。
     * <p>
     * 如果正确，则将验证码标记成已使用
     * 如果错误，则抛出 {@link ServiceException} 异常
     *
     * @param reqDTO 使用请求
     * @since 1.0.0
     */
    void useSmsCode(@Valid SmsCodeUseReqDTO reqDTO);

    /**
     * 检查验证码是否有效。
     *
     * @param reqDTO 校验请求
     * @since 1.0.0
     */
    void validateSmsCode(@Valid SmsCodeValidateReqDTO reqDTO);

}
