package com.ruoyi.framework.desensitize.core.regex.handler;

import com.ruoyi.framework.desensitize.core.regex.annotation.EmailDesensitize;

/**
 * {@link EmailDesensitize} 的脱敏处理器
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class EmailDesensitizationHandler extends AbstractRegexDesensitizationHandler<EmailDesensitize> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    String getRegex(EmailDesensitize annotation) {
        return annotation.regex();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    String getReplacer(EmailDesensitize annotation) {
        return annotation.replacer();
    }

}
