package com.ruoyi.framework.desensitize.core.slider.handler;

import com.ruoyi.framework.desensitize.core.slider.annotation.MobileDesensitize;

/**
 * {@link MobileDesensitize} 的脱敏处理器
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class MobileDesensitization extends AbstractSliderDesensitizationHandler<MobileDesensitize> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    Integer getPrefixKeep(MobileDesensitize annotation) {
        return annotation.prefixKeep();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    Integer getSuffixKeep(MobileDesensitize annotation) {
        return annotation.suffixKeep();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    String getReplacer(MobileDesensitize annotation) {
        return annotation.replacer();
    }

}
