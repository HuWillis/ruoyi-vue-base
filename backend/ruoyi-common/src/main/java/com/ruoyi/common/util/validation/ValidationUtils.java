package com.ruoyi.common.util.validation;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import org.springframework.util.StringUtils;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 校验工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class ValidationUtils {

    /**
     * 用于匹配匹配模式手机号的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern PATTERN_MOBILE = Pattern.compile("^(?:(?:\\+|00)86)?1(?:(?:3[\\d])|(?:4[0,1,4-9])|(?:5[0-3,5-9])|(?:6[2,5-7])|(?:7[0-8])|(?:8[\\d])|(?:9[0-3,5-9]))\\d{8}$");

    /**
     * 用于匹配匹配模式地址的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern PATTERN_URL = Pattern.compile("^(https?|ftp|file)://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]");

    /**
     * 校验XML无冒号名称的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern PATTERN_XML_NCNAME = Pattern.compile("[a-zA-Z_][\\-_.0-9_a-zA-Z$]*");

    /**
     * 判断是否为手机号码。
     *
     * @param mobile 手机号码
     * @return 符合“手机号码”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isMobile(String mobile) {
        return StringUtils.hasText(mobile)
                && PATTERN_MOBILE.matcher(mobile).matches();
    }

    /**
     * 判断输入是否为合法的URL。
     *
     * @param url 访问地址
     * @return 符合“uRL”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isURL(String url) {
        return StringUtils.hasText(url)
                && PATTERN_URL.matcher(url).matches();
    }

    /**
     * 判断是否为XMLNC名称。
     *
     * @param str 字符串
     * @return 符合“XMLNC名称”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isXmlNCName(String str) {
        return StringUtils.hasText(str)
                && PATTERN_XML_NCNAME.matcher(str).matches();
    }

    /**
     * 校验输入是否满足约束。
     *
     * @param object 目标对象
     * @param groups 校验分组
     * @since 1.0.0
     */
    public static void validate(Object object, Class<?>... groups) {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        Assert.notNull(validator);
        validate(validator, object, groups);
    }

    /**
     * 校验输入是否满足约束。
     *
     * @param validator 校验器
     * @param object 目标对象
     * @param groups 校验分组
     * @since 1.0.0
     */
    public static void validate(Validator validator, Object object, Class<?>... groups) {
        Set<ConstraintViolation<Object>> constraintViolations = validator.validate(object, groups);
        if (CollUtil.isNotEmpty(constraintViolations)) {
            throw new ConstraintViolationException(constraintViolations);
        }
    }

}
