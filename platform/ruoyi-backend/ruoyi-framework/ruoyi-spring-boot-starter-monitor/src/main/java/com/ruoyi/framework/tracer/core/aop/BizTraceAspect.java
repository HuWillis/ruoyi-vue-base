package com.ruoyi.framework.tracer.core.aop;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.util.monitor.TracerUtils;
import com.ruoyi.common.util.spring.SpringExpressionUtils;
import com.ruoyi.framework.tracer.core.annotation.BizTrace;
import com.ruoyi.framework.tracer.core.util.TracerFrameworkUtils;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.util.Map;

import static java.util.Arrays.asList;

/**
 * {@link BizTrace} 切面，记录业务链路
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Aspect
@AllArgsConstructor
@Slf4j
public class BizTraceAspect {

    /**
     * 业务操作名称前缀。
     *
     * @since 1.0.0
     */
    private static final String BIZ_OPERATION_NAME_PREFIX = "Biz/";

    /**
     * 链路跟踪器。
     *
     * @since 1.0.0
     */
    private final Tracer tracer;

    /**
     * 在目标方法执行前后应用切面逻辑。
     *
     * @param joinPoint 切面连接点
     * @param trace 打印业务编号 / 业务类型注解
     * @return 目标方法的返回值
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @Around(value = "@annotation(trace)")
    public Object around(ProceedingJoinPoint joinPoint, BizTrace trace) throws Throwable {
        // 创建 span
        String operationName = getOperationName(joinPoint, trace);
        Span span = tracer.spanBuilder(operationName)
                .setAttribute("component", "biz")
                .startSpan();
        try (Scope ignored = TracerUtils.makeCurrent(Context.current().with(span))) {
            // 执行原有方法
            return joinPoint.proceed();
        } catch (Throwable throwable) {
            TracerFrameworkUtils.onError(throwable, span);
            throw throwable;
        } finally {
            // 设置 Span 的 biz 属性
            setBizTag(span, joinPoint, trace);
            // 完成 Span
            span.end();
        }
    }

    /**
     * 获取操作名称。
     *
     * @param joinPoint 切面连接点
     * @param trace 打印业务编号 / 业务类型注解
     * @return 操作名称
     * @since 1.0.0
     */
    private String getOperationName(ProceedingJoinPoint joinPoint, BizTrace trace) {
        // 自定义操作名
        if (StrUtil.isNotEmpty(trace.operationName())) {
            return BIZ_OPERATION_NAME_PREFIX + trace.operationName();
        }
        // 默认操作名，使用方法名
        return BIZ_OPERATION_NAME_PREFIX
                + joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "/" + joinPoint.getSignature().getName();
    }

    /**
     * 向当前链路写入业务标签。
     *
     * @param span 链路中的跟踪片段
     * @param joinPoint 切面连接点
     * @param trace 打印业务编号 / 业务类型注解
     * @since 1.0.0
     */
    private void setBizTag(Span span, ProceedingJoinPoint joinPoint, BizTrace trace) {
        try {
            Map<String, Object> result = SpringExpressionUtils.parseExpressions(joinPoint, asList(trace.type(), trace.id()));
            span.setAttribute(BizTrace.TYPE_TAG, MapUtil.getStr(result, trace.type()));
            span.setAttribute(BizTrace.ID_TAG, MapUtil.getStr(result, trace.id()));
        } catch (Exception ex) {
            log.error("[setBizTag][解析 bizType 与 bizId 发生异常]", ex);
        }
    }

}
