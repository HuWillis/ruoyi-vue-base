package com.ruoyi.framework.idempotent.core.keyresolver;

import com.ruoyi.framework.idempotent.core.annotation.Idempotent;
import org.aspectj.lang.JoinPoint;

/**
 * 幂等 Key 解析器接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface IdempotentKeyResolver {

    /**
     * 解析一个 Key。
     *
     * @param joinPoint AOP 切面
     * @param idempotent 幂等注解
     * @return Key
     * @since 1.0.0
     */
    String resolver(JoinPoint joinPoint, Idempotent idempotent);

}
