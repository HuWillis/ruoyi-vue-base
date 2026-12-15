package com.ruoyi.system.tenant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.ImmutableSet;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.apilog.core.filter.ApiAccessLogFilter;
import com.ruoyi.framework.apilog.spi.dto.ApiAccessLogCreateReqDTO;
import com.ruoyi.framework.tenant.config.TenantProperties;
import com.ruoyi.framework.tenant.config.RuoyiTenantAutoConfiguration;
import com.ruoyi.framework.tenant.core.web.TenantContextWebFilter;
import com.ruoyi.framework.tenant.core.security.TenantSecurityWebFilter;
import com.ruoyi.framework.tenant.core.service.TenantFrameworkService;
import com.ruoyi.framework.web.config.WebProperties;
import com.ruoyi.framework.web.core.handler.GlobalExceptionHandler;
import com.ruoyi.framework.web.core.util.WebFrameworkUtils;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.mq.redis.core.message.AbstractRedisMessage;
import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.security.core.service.SecurityFrameworkService;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.mq.redis.TenantRedisMessageInterceptor;
import com.ruoyi.framework.tenant.core.redis.TenantRedisCacheManager;
import com.ruoyi.framework.tenant.core.web.TenantVisitContextInterceptor;
import com.ruoyi.framework.tenant.spi.TenantCommonApi;
import com.ruoyi.system.tenant.controller.admin.AdminTenantController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.support.NoOpCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.method.HandlerMethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 租户身份在接口授权、缓存选择和消息线程中的边界。
 *
 * @author HuWillis
 * @since 1.0.0
 */
class TenantBoundaryTest {

    /**
     * 清理测试认证与租户上下文。
     *
     * @since 1.0.0
     */
    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
        TenantContextHolder.clear();
    }

    /**
     * 即使拥有访问权限，普通租户也不能管理平台或切换身份；平台切换后还原原身份。
     *
     * @throws NoSuchMethodException 控制器签名变更时抛出
     * @since 1.0.0
     */
    @Test
    void restrictPlatformAndVisit() throws NoSuchMethodException {
        TenantCommonApi tenants = mock(TenantCommonApi.class);
        SecurityFrameworkService permissions = mock(SecurityFrameworkService.class);
        when(permissions.hasAnyPermissions("system:tenant:visit")).thenReturn(true);
        TenantVisitContextInterceptor interceptor = new TenantVisitContextInterceptor(tenants, permissions);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        HandlerMethod handler = new HandlerMethod(new AdminTenantController(), "getTenant", Long.class);
        LoginUser user = new LoginUser().setId(8L).setUserType(2).setTenantId(11L);
        TenantContextHolder.setTenantId(11L);
        SecurityFrameworkUtils.setLoginUser(user, request);
        assertThrows(ServiceException.class, () -> interceptor.preHandle(request, response, handler));
        request.addHeader("visit-tenant-id", "12");
        assertThrows(ServiceException.class, () -> interceptor.preHandle(request, response, this));
        when(tenants.isSystemTenant(11L)).thenReturn(true);
        assertThrows(ServiceException.class, () -> interceptor.preHandle(request, response, handler));
        assertTrue(interceptor.preHandle(request, response, this));
        verify(tenants).validateTenant(12L);
        assertEquals(12L, TenantContextHolder.getTenantId());
        interceptor.afterCompletion(request, response, this, new IllegalStateException());
        assertEquals(11L, TenantContextHolder.getTenantId());
        assertNull(user.getVisitTenantId());
        request.removeHeader("visit-tenant-id");
        assertTrue(interceptor.preHandle(request, response, handler));
    }

    /**
     * 角色缓存按租户分离，平台目录仍共享，无身份时禁用私有缓存。
     *
     * @since 1.0.0
     */
    @Test
    void scopeCacheNames() {
        TenantRedisCacheManager manager = new TenantRedisCacheManager(mock(RedisCacheWriter.class),
                RedisCacheConfiguration.defaultCacheConfig(), ImmutableSet.of("permission_menu_ids"));
        assertInstanceOf(NoOpCache.class, manager.getCache("user_role_ids"));
        TenantContextHolder.setTenantId(11L);
        Cache first = manager.getCache("user_role_ids#10m");
        Cache platform = manager.getCache("permission_menu_ids");
        TenantContextHolder.setTenantId(12L);
        assertNotEquals(first.getName(), manager.getCache("user_role_ids#10m").getName());
        assertSame(platform, manager.getCache("permission_menu_ids"));
    }

    /**
     * 消费线程复用不能携带上条消息的身份或绕过标志。
     *
     * @since 1.0.0
     */
    @Test
    void resetMessageContext() {
        TenantRedisMessageInterceptor interceptor = new TenantRedisMessageInterceptor();
        AbstractRedisMessage message = new AbstractRedisMessage() { };
        TenantContextHolder.setTenantId(11L);
        interceptor.sendMessageBefore(message);
        TenantContextHolder.setTenantId(12L);
        TenantContextHolder.setIgnore(true);
        interceptor.consumeMessageBefore(message);
        assertEquals(11L, TenantContextHolder.getTenantId());
        assertFalse(TenantContextHolder.isIgnore());
        interceptor.consumeMessageAfter(message);
        assertNull(TenantContextHolder.getTenantId());
        TenantContextHolder.setTenantId(11L);
        interceptor.consumeMessageBefore(new AbstractRedisMessage() { });
        assertNull(TenantContextHolder.getTenantId());
        message.addHeader("tenant-id", "-1");
        assertThrows(IllegalArgumentException.class, () -> interceptor.consumeMessageBefore(message));
        assertNull(TenantContextHolder.getTenantId());
    }

    /**
     * 登录身份与请求租户不一致时，拒绝访问并记录与响应相同的错误码和原因。
     *
     * @throws Exception 请求过滤或响应解析失败
     * @since 1.0.0
     */
    @Test
    void crossTenantDenialIsLogged() throws Exception {
        TenantSecurityWebFilter security = new TenantSecurityWebFilter(new WebProperties(), new TenantProperties(), Collections.emptySet(),
                mock(GlobalExceptionHandler.class), mock(TenantFrameworkService.class));
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin-api/bpm/form/page");
        request.addHeader("tenant-id", "12");
        SecurityFrameworkUtils.setLoginUser(new LoginUser().setId(8L).setUserType(2).setTenantId(11L), request);

        assertTenantDenial(request, security, 403, "您无权访问该租户的数据");
    }

    /**
     * 未登录且缺少租户编号时，日志应区分参数缺失和越权。
     *
     * @throws Exception 请求过滤或响应解析失败
     * @since 1.0.0
     */
    @Test
    void missingTenantIsLoggedAsBadRequest() throws Exception {
        TenantSecurityWebFilter security = new TenantSecurityWebFilter(new WebProperties(), new TenantProperties(), Collections.emptySet(),
                mock(GlobalExceptionHandler.class), mock(TenantFrameworkService.class));
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/admin-api/system/auth/login");
        WebFrameworkUtils.setLoginUserType(request, UserTypeEnum.ADMIN.getValue());

        assertTenantDenial(request, security, 400, "请求的租户标识未传递，请进行排查");
    }

    /**
     * 单租户启动后过期或被停用时，已有登录身份也不能继续访问业务接口。
     *
     * @throws Exception 请求过滤失败
     * @since 1.0.0
     */
    @Test
    void singleTenantRejectsExpiredSession() throws Exception {
        TenantProperties properties = new TenantProperties();
        properties.setEnable(false);
        TenantFrameworkService tenants = mock(TenantFrameworkService.class);
        GlobalExceptionHandler handler = mock(GlobalExceptionHandler.class);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin-api/system/user/page");
        TenantContextHolder.setTenantId(17L);
        SecurityFrameworkUtils.setLoginUser(new LoginUser().setId(8L).setUserType(2).setTenantId(17L), request);
        ServiceException expired = new ServiceException(403, "租户已过期");
        doThrow(expired).when(tenants).validTenant(17L);
        doReturn(CommonResult.error(403, "租户已过期")).when(handler).allExceptionHandler(request, expired);
        TenantSecurityWebFilter filter = new TenantSecurityWebFilter(new WebProperties(), properties, Collections.emptySet(),
                handler, tenants);
        assertTenantDenial(request, filter, 403, "租户已过期");
    }

    /**
     * 按实际过滤顺序检查拒绝响应和访问日志，确保请求未进入业务处理。
     *
     * @param request 待校验的请求
     * @param security 租户校验过滤器
     * @param code 预期业务错误码
     * @param message 预期拒绝原因
     * @throws Exception 请求过滤或响应解析失败
     * @since 1.0.0
     */
    private void assertTenantDenial(MockHttpServletRequest request, TenantSecurityWebFilter security,
                                    int code, String message) throws Exception {
        List<ApiAccessLogCreateReqDTO> logs = new ArrayList<>();
        ApiAccessLogFilter accessLog = new ApiAccessLogFilter(new WebProperties(), "test", logs::add);
        MockHttpServletResponse response = new MockHttpServletResponse();
        new TenantContextWebFilter().doFilter(request, response, (req, res) ->
                accessLog.doFilter(req, res, (r, s) ->
                        security.doFilter(r, s, (ignored, ignoredResponse) -> fail("租户校验失败后不得执行业务"))));

        JsonNode result = JsonUtils.parseTree(response.getContentAsByteArray());
        assertEquals(200, response.getStatus());
        assertEquals(code, result.get("code").asInt());
        assertEquals(message, result.get("msg").asText());
        assertEquals(1, logs.size());
        assertEquals(code, logs.get(0).getResultCode());
        assertEquals(message, logs.get(0).getResultMsg());
    }

    /**
     * 单租户请求无需选择租户，客户端遗留的两个租户头均不能改变服务端身份。
     *
     * @throws Exception 请求过滤失败
     * @since 1.0.0
     */
    @Test
    void singleTenantIgnoresClientSelectionAndClearsContext() throws Exception {
        TenantCommonApi tenants = mock(TenantCommonApi.class);
        when(tenants.requireSingleTenantId()).thenReturn(17L);
        TenantProperties properties = new TenantProperties();
        properties.setEnable(false);
        TenantContextWebFilter filter = new RuoyiTenantAutoConfiguration()
                .tenantContextWebFilter(properties, tenants).getFilter();
        MockHttpServletRequest request = new MockHttpServletRequest();
        filter.doFilter(request, new MockHttpServletResponse(),
                (req, res) -> assertEquals(17L, TenantContextHolder.getRequiredTenantId()));
        assertNull(TenantContextHolder.getTenantId());

        request.addHeader("tenant-id", "19");
        request.addHeader("visit-tenant-id", "20");
        assertThrows(IllegalStateException.class, () -> filter.doFilter(request, new MockHttpServletResponse(),
                (req, res) -> {
                    assertEquals(17L, TenantContextHolder.getRequiredTenantId());
                    throw new IllegalStateException("模拟处理失败");
                }));
        assertNull(TenantContextHolder.getTenantId());
    }

}
