package com.ruoyi.framework.datapermission.core.aop;

import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.aopalliance.aop.Advice;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractPointcutAdvisor;
import org.springframework.aop.support.ComposablePointcut;
import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;

/**
 * {@link com.ruoyi.framework.datapermission.core.annotation.DataPermission} 注解的 Advisor 实现类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@EqualsAndHashCode(callSuper = true)
public class DataPermissionAnnotationAdvisor extends AbstractPointcutAdvisor {

    /**
     * 切点匹配时执行的增强逻辑。
     *
     * @since 1.0.0
     */
    private final Advice advice;

    /**
     * 切点。
     *
     * @since 1.0.0
     */
    private final Pointcut pointcut;

    /**
     * 创建 DataPermissionAnnotationAdvisor 实例。
     *
     * @since 1.0.0
     */
    public DataPermissionAnnotationAdvisor() {
        this.advice = new DataPermissionAnnotationInterceptor();
        this.pointcut = this.buildPointcut();
    }

    /**
     * 构建切点。
     *
     * @return 切点
     * @since 1.0.0
     */
    protected Pointcut buildPointcut() {
        Pointcut classPointcut = new AnnotationMatchingPointcut(DataPermission.class, true);
        Pointcut methodPointcut = new AnnotationMatchingPointcut(null, DataPermission.class, true);
        return new ComposablePointcut(classPointcut).union(methodPointcut);
    }

}
