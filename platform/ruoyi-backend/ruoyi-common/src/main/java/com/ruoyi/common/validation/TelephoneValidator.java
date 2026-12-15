package com.ruoyi.common.validation;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.PhoneUtil;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 校验固定电话的取值。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TelephoneValidator implements ConstraintValidator<Telephone, String> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void initialize(Telephone annotation) {
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 如果手机号为空，默认不校验，即校验通过
        if (CharSequenceUtil.isEmpty(value)) {
            return true;
        }
        // 校验手机
        return PhoneUtil.isTel(value) || PhoneUtil.isPhone(value);
    }

}
