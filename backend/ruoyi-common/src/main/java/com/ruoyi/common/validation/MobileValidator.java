package com.ruoyi.common.validation;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.util.validation.ValidationUtils;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 校验手机号的取值。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class MobileValidator implements ConstraintValidator<Mobile, String> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void initialize(Mobile annotation) {
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 如果手机号为空，默认不校验，即校验通过
        if (StrUtil.isEmpty(value)) {
            return true;
        }
        // 校验手机
        return ValidationUtils.isMobile(value);
    }

}
