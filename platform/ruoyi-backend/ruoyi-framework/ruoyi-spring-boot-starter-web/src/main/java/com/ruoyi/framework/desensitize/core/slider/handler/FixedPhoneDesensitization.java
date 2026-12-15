package com.ruoyi.framework.desensitize.core.slider.handler;

import com.ruoyi.framework.desensitize.core.slider.annotation.FixedPhoneDesensitize;

/**
 * {@link FixedPhoneDesensitize} 的脱敏处理器
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class FixedPhoneDesensitization extends AbstractSliderDesensitizationHandler<FixedPhoneDesensitize> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    Integer getPrefixKeep(FixedPhoneDesensitize annotation) {
        return annotation.prefixKeep();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    Integer getSuffixKeep(FixedPhoneDesensitize annotation) {
        return annotation.suffixKeep();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    String getReplacer(FixedPhoneDesensitize annotation) {
        return annotation.replacer();
    }

}
