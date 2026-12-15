package com.ruoyi.framework.desensitize.core.regex.handler;

import com.ruoyi.common.util.spring.SpringExpressionUtils;
import com.ruoyi.framework.desensitize.core.base.handler.DesensitizationHandler;

import java.lang.annotation.Annotation;

/**
 * 正则表达式脱敏处理器抽象类，已实现通用的方法。
 *
 * @param <T> 数据类型
 * @author HuWillis
 * @since 1.0.0
 */
public abstract class AbstractRegexDesensitizationHandler<T extends Annotation>
        implements DesensitizationHandler<T> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String desensitize(String origin, T annotation) {
        // 1. 判断是否禁用脱敏
        Object disable = SpringExpressionUtils.parseExpression(getDisable(annotation));
        if (Boolean.TRUE.equals(disable)) {
            return origin;
        }

        // 2. 执行脱敏
        String regex = getRegex(annotation);
        String replacer = getReplacer(annotation);
        return origin.replaceAll(regex, replacer);
    }

    /**
     * 获取注解上的 regex 参数。
     *
     * @param annotation 注解信息
     * @return 正则表达式
     * @since 1.0.0
     */
    abstract String getRegex(T annotation);

    /**
     * 获取注解上的 replacer 参数。
     *
     * @param annotation 注解信息
     * @return 待替换的字符串
     * @since 1.0.0
     */
    abstract String getReplacer(T annotation);

}
