/*
 * Copyright 2002-2023 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.messaging.handler.invocation;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Arrays;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.MethodParameter;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.core.ResolvableType;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.messaging.Message;
import org.springframework.messaging.handler.HandlerMethod;
import org.springframework.util.ObjectUtils;

import static com.ruoyi.framework.web.core.util.WebFrameworkUtils.HEADER_TENANT_ID;

/**
 * 可解析参数并调用目标控制器的处理方法。
 * <p>
 * argument values resolved from the current HTTP request through a list of
 * {@link HandlerMethodArgumentResolver}.
 * <p>
 * 针对 rabbitmq-spring 和 kafka-spring，不存在合适的拓展点，可以实现 Consumer 消费前，读取 Header 中的 tenant-id 设置到 {@link TenantContextHolder} 中
 * TODO 芋艿：持续跟进，看看有没新的拓展点
 * <p>
 * 上游版本记录为 4.0。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class InvocableHandlerMethod extends HandlerMethod {

    /**
     * 无需传参时复用的空参数数组。
     *
     * @since 1.0.0
     */
    private static final Object[] EMPTY_ARGS = new Object[0];


    /**
     * 按策略选择的解析器集合。
     *
     * @since 1.0.0
     */
    private HandlerMethodArgumentResolverComposite resolvers = new HandlerMethodArgumentResolverComposite();

    /**
     * 参数名称解析器。
     *
     * @since 1.0.0
     */
    private ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();


    /**
     * 创建 InvocableHandlerMethod 实例并初始化处理器方法。
     *
     * @param handlerMethod 处理器方法
     * @since 1.0.0
     */
    public InvocableHandlerMethod(HandlerMethod handlerMethod) {
        super(handlerMethod);
    }

    /**
     * 创建 InvocableHandlerMethod 实例并初始化目标实例、目标方法。
     *
     * @param bean 目标实例
     * @param method 目标方法
     * @since 1.0.0
     */
    public InvocableHandlerMethod(Object bean, Method method) {
        super(bean, method);
    }

    /**
     * 创建 InvocableHandlerMethod 实例并初始化目标实例、方法名称。
     *
     * @param bean 目标实例
     * @param methodName 方法名称
     * @param parameterTypes 参数类型
     * @throws NoSuchMethodException when the method cannot be found
     * @since 1.0.0
     */
    public InvocableHandlerMethod(Object bean, String methodName, Class<?>... parameterTypes)
            throws NoSuchMethodException {

        super(bean, methodName, parameterTypes);
    }


    /**
     * 设置 MessageMethodArgumentResolvers。
     *
     * @param argumentResolvers 方法参数解析器集合
     * @since 1.0.0
     */
    public void setMessageMethodArgumentResolvers(HandlerMethodArgumentResolverComposite argumentResolvers) {
        this.resolvers = argumentResolvers;
    }

    /**
     * 设置参数名称解析器。
     * <p>
     * (e.g. default request attribute name).
     * <p>Default is a {@link org.springframework.core.DefaultParameterNameDiscoverer}.
     *
     * @param parameterNameDiscoverer 参数名称解析器
     * @since 1.0.0
     */
    public void setParameterNameDiscoverer(ParameterNameDiscoverer parameterNameDiscoverer) {
        this.parameterNameDiscoverer = parameterNameDiscoverer;
    }


    /**
     * 解析目标方法的调用参数并执行请求处理。
     *
     * <p>Argument values are commonly resolved through
     * {@link HandlerMethodArgumentResolver HandlerMethodArgumentResolvers}.
     * The {@code providedArgs} parameter however may supply argument values to be used directly,
     * i.e. without argument resolution.
     * <p>Delegates to {@link #getMethodArgumentValues} and calls {@link #doInvoke} with the
     * resolved arguments.
     *
     * @param message 消息内容
     * @param providedArgs 调用方已提供的参数
     * @return the raw value returned by the invoked method
     * @throws Exception raised if no suitable argument resolver can be found, or if the method raised an exception
     * @see #getMethodArgumentValues
     * @see #doInvoke
     * @since 1.0.0
     */
    @Nullable
    public Object invoke(Message<?> message, Object... providedArgs) throws Exception {
        Object[] args = getMethodArgumentValues(message, providedArgs);
        if (logger.isTraceEnabled()) {
            logger.trace("Arguments: " + Arrays.toString(args));
        }
        // 无租户消息也要清除线程上一次消费留下的上下文，调用后由 TenantUtils 还原。
        Long tenantId = parseTenantId(message);
        if (tenantId != null && tenantId <= 0) {
            throw new IllegalArgumentException("消息租户编号必须为正数");
        }
        return TenantUtils.execute(tenantId, () -> doInvoke(args));
    }

    /**
     * 解析租户编号。
     *
     * @param message 消息内容
     * @return 租户编号，未匹配时为 null
     * @since 1.0.0
     */
    private Long parseTenantId(Message<?> message) {
        Object tenantId = message.getHeaders().get(HEADER_TENANT_ID);
        if (tenantId == null) {
            return null;
        }
        if (tenantId instanceof Long) {
            return (Long) tenantId;
        }
        if (tenantId instanceof Number) {
            return ((Number) tenantId).longValue();
        }
        if (tenantId instanceof String) {
            return Long.parseLong((String) tenantId);
        }
        if (tenantId instanceof byte[]) {
            return Long.parseLong(new String((byte[]) tenantId));
        }
        throw new IllegalArgumentException("未知的数据类型：" + tenantId);
    }

    /**
     * 获取 MethodArgumentValues 的值。
     * <p>
     * argument values and falling back to the configured argument resolvers.
     * <p>The resulting array will be passed into {@link #doInvoke}.
     * <p>
     * 上游版本记录为 5.1.2。
     *
     * @param message 消息内容
     * @param providedArgs 调用方已提供的参数
     * @return MethodArgumentValues 的值
     * @throws Exception 底层调用失败时向调用方传递异常
     * @since 1.0.0
     */
    protected Object[] getMethodArgumentValues(Message<?> message, Object... providedArgs) throws Exception {
        MethodParameter[] parameters = getMethodParameters();
        if (ObjectUtils.isEmpty(parameters)) {
            return EMPTY_ARGS;
        }

        Object[] args = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            MethodParameter parameter = parameters[i];
            parameter.initParameterNameDiscovery(this.parameterNameDiscoverer);
            args[i] = findProvidedArgument(parameter, providedArgs);
            if (args[i] != null) {
                continue;
            }
            if (!this.resolvers.supportsParameter(parameter)) {
                throw new MethodArgumentResolutionException(
                        message, parameter, formatArgumentError(parameter, "No suitable resolver"));
            }
            try {
                args[i] = this.resolvers.resolveArgument(parameter, message);
            }
            catch (Exception ex) {
                // Leave stack trace for later, exception may actually be resolved and handled...
                if (logger.isDebugEnabled()) {
                    String exMsg = ex.getMessage();
                    if (exMsg != null && !exMsg.contains(parameter.getExecutable().toGenericString())) {
                        logger.debug(formatArgumentError(parameter, exMsg));
                    }
                }
                throw ex;
            }
        }
        return args;
    }

    /**
     * 使用准备好的参数调用目标方法。
     *
     * @param args 调用参数
     * @return 目标方法的返回值
     * @throws Exception 底层调用失败时向调用方传递异常
     * @since 1.0.0
     */
    @Nullable
    protected Object doInvoke(Object... args) throws Exception {
        try {
            return getBridgedMethod().invoke(getBean(), args);
        }
        catch (IllegalArgumentException ex) {
            assertTargetBean(getBridgedMethod(), getBean(), args);
            String text = (ex.getMessage() == null || ex.getCause() instanceof NullPointerException) ?
                    "Illegal argument": ex.getMessage();
            throw new IllegalStateException(formatInvokeError(text, args), ex);
        }
        catch (InvocationTargetException ex) {
            // Unwrap for HandlerExceptionResolvers ...
            Throwable targetException = ex.getTargetException();
            if (targetException instanceof RuntimeException) {
                throw (RuntimeException) targetException;
            }
            else if (targetException instanceof Error) {
                throw (Error) targetException;
            }
            else if (targetException instanceof Exception) {
                throw (Exception) targetException;
            }
            else {
                throw new IllegalStateException(formatInvokeError("Invocation failure", args), targetException);
            }
        }
    }

    /**
     * 获取异步退回值类型。
     *
     * @param returnValue 退回值
     * @return 异步退回值类型
     * @since 1.0.0
     */
    MethodParameter getAsyncReturnValueType(@Nullable Object returnValue) {
        return new AsyncResultMethodParameter(returnValue);
    }


    /**
     * 异步结果方法参数。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    private class AsyncResultMethodParameter extends AnnotatedMethodParameter {

        /**
         * 退回值。
         *
         * @since 1.0.0
         */
        @Nullable
        private final Object returnValue;

        /**
         * 退回类型。
         *
         * @since 1.0.0
         */
        private final ResolvableType returnType;

        /**
         * 创建 AsyncResultMethodParameter 实例并初始化退回值。
         *
         * @param returnValue 退回值
         * @since 1.0.0
         */
        public AsyncResultMethodParameter(@Nullable Object returnValue) {
            super(-1);
            this.returnValue = returnValue;
            this.returnType = ResolvableType.forType(super.getGenericParameterType()).getGeneric();
        }

        /**
         * 创建 AsyncResultMethodParameter 实例并初始化原始。
         *
         * @param original 原始
         * @since 1.0.0
         */
        protected AsyncResultMethodParameter(AsyncResultMethodParameter original) {
            super(original);
            this.returnValue = original.returnValue;
            this.returnType = original.returnType;
        }

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        @NonNull
        public Class<?> getParameterType() {
            if (this.returnValue != null) {
                return this.returnValue.getClass();
            }
            if (!ResolvableType.NONE.equals(this.returnType)) {
                return this.returnType.toClass();
            }
            return super.getParameterType();
        }

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        @NonNull
        public Type getGenericParameterType() {
            return this.returnType.getType();
        }

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        @NonNull
        public AsyncResultMethodParameter clone() {
            return new AsyncResultMethodParameter(this);
        }
    }

}
