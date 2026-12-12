package com.ruoyi.framework.datapermission.core.aop;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import org.aopalliance.intercept.MethodInvocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * {@link DataPermissionAnnotationInterceptor} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class DataPermissionAnnotationInterceptorTest extends BaseMockitoUnitTest {

    /**
     * 拦截器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private DataPermissionAnnotationInterceptor interceptor;

    /**
     * 被拦截的方法调用。
     *
     * @since 1.0.0
     */
    @Mock
    private MethodInvocation methodInvocation;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        interceptor.getDataPermissionCache().clear();
    }

    /**
     * 验证 invoke 在 none 场景下的成立条件。
     *
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test // 无 @DataPermission 注解
    public void testInvoke_none() throws Throwable {
        // 参数
        mockMethodInvocation(TestNone.class);

        Object result = interceptor.invoke(methodInvocation);
        assertEquals("none", result);
        assertEquals(1, interceptor.getDataPermissionCache().size());
        assertTrue(CollUtil.getFirst(interceptor.getDataPermissionCache().values()).enable());
    }

    /**
     * 验证 invoke 在 method 场景下的否定判断。
     *
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test // 在 Method 上有 @DataPermission 注解
    public void testInvoke_method() throws Throwable {
        // 参数
        mockMethodInvocation(TestMethod.class);

        Object result = interceptor.invoke(methodInvocation);
        assertEquals("method", result);
        assertEquals(1, interceptor.getDataPermissionCache().size());
        assertFalse(CollUtil.getFirst(interceptor.getDataPermissionCache().values()).enable());
    }

    /**
     * 验证 invoke 在 class 场景下的否定判断。
     *
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test // 在 Class 上有 @DataPermission 注解
    public void testInvoke_class() throws Throwable {
        // 参数
        mockMethodInvocation(TestClass.class);

        Object result = interceptor.invoke(methodInvocation);
        assertEquals("class", result);
        assertEquals(1, interceptor.getDataPermissionCache().size());
        assertFalse(CollUtil.getFirst(interceptor.getDataPermissionCache().values()).enable());
    }

    /**
     * 模拟切面拦截的方法调用。
     *
     * @param clazz 目标类型
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    private void mockMethodInvocation(Class<?> clazz) throws Throwable {
        Object targetObject = clazz.newInstance();
        Method method = targetObject.getClass().getMethod("echo");
        when(methodInvocation.getThis()).thenReturn(targetObject);
        when(methodInvocation.getMethod()).thenReturn(method);
        when(methodInvocation.proceed()).then(invocationOnMock -> method.invoke(targetObject));
    }

    /**
     * 供 DataPermissionAnnotationInterceptorTest 验证方法行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    static class TestMethod {

        /**
         * 回传请求内容。
         *
         * @return 处理后的字符串
         * @since 1.0.0
         */
        @DataPermission(enable = false)
        public String echo() {
            return "method";
        }

    }

    /**
     * 供 DataPermissionAnnotationInterceptorTest 验证类行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @DataPermission(enable = false)
    static class TestClass {

        /**
         * 回传请求内容。
         *
         * @return 处理后的字符串
         * @since 1.0.0
         */
        public String echo() {
            return "class";
        }

    }

    /**
     * 供 DataPermissionAnnotationInterceptorTest 验证None行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    static class TestNone {

        /**
         * 回传请求内容。
         *
         * @return 处理后的字符串
         * @since 1.0.0
         */
        public String echo() {
            return "none";
        }

    }

}
