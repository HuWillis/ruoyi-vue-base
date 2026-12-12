package com.ruoyi.framework.idempotent.core.aop;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.framework.idempotent.core.annotation.Idempotent;
import com.ruoyi.framework.idempotent.core.keyresolver.IdempotentKeyResolver;
import com.ruoyi.framework.idempotent.core.redis.IdempotentRedisDAO;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Map;

/**
 * 拦截声明了 {@link Idempotent} 注解的方法，实现幂等操作。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Aspect
@Slf4j
public class IdempotentAspect {

    /**
     * IdempotentKeyResolver 集合。
     *
     * @since 1.0.0
     */
    private final Map<Class<? extends IdempotentKeyResolver>, IdempotentKeyResolver> keyResolvers;

    /**
     * 幂等的Redis读写操作。
     *
     * @since 1.0.0
     */
    private final IdempotentRedisDAO idempotentRedisDAO;

    /**
     * 创建 IdempotentAspect 实例并初始化键Resolvers、幂等RedisDAO。
     *
     * @param keyResolvers 参与处理的元素集合
     * @param idempotentRedisDAO 幂等 Redis DAO
     * @since 1.0.0
     */
    public IdempotentAspect(List<IdempotentKeyResolver> keyResolvers, IdempotentRedisDAO idempotentRedisDAO) {
        this.keyResolvers = CollectionUtils.convertMap(keyResolvers, IdempotentKeyResolver::getClass);
        this.idempotentRedisDAO = idempotentRedisDAO;
    }

    /**
     * 在切点命中的方法执行前后应用拦截逻辑。
     *
     * @param joinPoint 切面连接点
     * @param idempotent 幂等注解
     * @return 被拦截方法的执行结果
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @Around(value = "@annotation(idempotent)")
    public Object aroundPointCut(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        // 获得 IdempotentKeyResolver
        IdempotentKeyResolver keyResolver = keyResolvers.get(idempotent.keyResolver());
        Assert.notNull(keyResolver, "找不到对应的 IdempotentKeyResolver");
        // 解析 Key
        String key = keyResolver.resolver(joinPoint, idempotent);

        // 1. 锁定 Key
        boolean success = idempotentRedisDAO.setIfAbsent(key, idempotent.timeout(), idempotent.timeUnit());
        // 锁定失败，抛出异常
        if (!success) {
            log.info("[aroundPointCut][方法({}) 参数({}) 存在重复请求]", joinPoint.getSignature().toString(), joinPoint.getArgs());
            throw new ServiceException(GlobalErrorCodeConstants.REPEATED_REQUESTS.getCode(), idempotent.message());
        }

        // 2. 执行逻辑
        try {
            return joinPoint.proceed();
        } catch (Throwable throwable) {
            // 3. 异常时，删除 Key
            // 参考美团 GTIS 思路：https://tech.meituan.com/2016/09/29/distributed-system-mutually-exclusive-idempotence-cerberus-gtis.html
            if (idempotent.deleteKeyWhenException()) {
                idempotentRedisDAO.delete(key);
            }
            throw throwable;
        }
    }

}
