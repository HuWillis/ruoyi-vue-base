package com.ruoyi.framework.desensitize.core.slider.handler;

import com.ruoyi.framework.desensitize.core.slider.annotation.PasswordDesensitize;

/**
 * {@link PasswordDesensitize} 的码脱敏处理器
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class PasswordDesensitization extends AbstractSliderDesensitizationHandler<PasswordDesensitize> {
    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    Integer getPrefixKeep(PasswordDesensitize annotation) {
        return annotation.prefixKeep();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    Integer getSuffixKeep(PasswordDesensitize annotation) {
        return annotation.suffixKeep();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    String getReplacer(PasswordDesensitize annotation) {
        return annotation.replacer();
    }

}
