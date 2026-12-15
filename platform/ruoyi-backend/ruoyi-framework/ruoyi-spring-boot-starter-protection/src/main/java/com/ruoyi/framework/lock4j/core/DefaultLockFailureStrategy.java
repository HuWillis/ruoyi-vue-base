package com.ruoyi.framework.lock4j.core;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.baomidou.lock.LockFailureStrategy;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Method;

/**
 * 自定义获取锁失败策略，抛出 {@link ServiceException} 异常。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class DefaultLockFailureStrategy implements LockFailureStrategy {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void onLockFailure(String key, Method method, Object[] arguments) {
        log.debug("[onLockFailure][线程:{} 获取锁失败，key:{} 获取失败:{} ]", Thread.currentThread().getName(), key, arguments);
        throw new ServiceException(GlobalErrorCodeConstants.LOCKED);
    }
}
