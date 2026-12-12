package com.ruoyi.framework.desensitize.core.regex.handler;

import com.ruoyi.framework.desensitize.core.regex.annotation.RegexDesensitize;

/**
 * {@link RegexDesensitize} 的正则脱敏处理器
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class DefaultRegexDesensitizationHandler extends AbstractRegexDesensitizationHandler<RegexDesensitize> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    String getRegex(RegexDesensitize annotation) {
        return annotation.regex();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    String getReplacer(RegexDesensitize annotation) {
        return annotation.replacer();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String getDisable(RegexDesensitize annotation) {
        return annotation.disable();
    }

}
