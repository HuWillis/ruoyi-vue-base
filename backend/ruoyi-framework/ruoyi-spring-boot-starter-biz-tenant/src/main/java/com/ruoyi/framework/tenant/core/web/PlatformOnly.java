package com.ruoyi.framework.tenant.core.web;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 限制平台管理接口只能由系统租户在自身上下文中访问，仍需原有的功能权限。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface PlatformOnly {
}
