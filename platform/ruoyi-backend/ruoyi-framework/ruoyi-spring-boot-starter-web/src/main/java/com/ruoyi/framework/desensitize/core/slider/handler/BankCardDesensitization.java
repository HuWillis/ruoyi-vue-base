package com.ruoyi.framework.desensitize.core.slider.handler;

import com.ruoyi.framework.desensitize.core.slider.annotation.BankCardDesensitize;

/**
 * {@link BankCardDesensitize} 的脱敏处理器
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BankCardDesensitization extends AbstractSliderDesensitizationHandler<BankCardDesensitize> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    Integer getPrefixKeep(BankCardDesensitize annotation) {
        return annotation.prefixKeep();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    Integer getSuffixKeep(BankCardDesensitize annotation) {
        return annotation.suffixKeep();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    String getReplacer(BankCardDesensitize annotation) {
        return annotation.replacer();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String getDisable(BankCardDesensitize annotation) {
        return "";
    }

}
