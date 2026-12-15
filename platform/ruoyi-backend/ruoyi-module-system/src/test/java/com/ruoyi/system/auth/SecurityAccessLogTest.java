package com.ruoyi.system.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.apilog.core.filter.ApiAccessLogFilter;
import com.ruoyi.framework.apilog.spi.dto.ApiAccessLogCreateReqDTO;
import com.ruoyi.framework.security.config.SecurityProperties;
import com.ruoyi.framework.security.core.filter.TokenAuthenticationFilter;
import com.ruoyi.framework.security.core.handler.AccessDeniedHandlerImpl;
import com.ruoyi.framework.security.core.handler.AuthenticationEntryPointImpl;
import com.ruoyi.framework.security.spi.oauth2.OAuth2TokenCommonApi;
import com.ruoyi.framework.security.spi.oauth2.dto.OAuth2AccessTokenCheckRespDTO;
import com.ruoyi.framework.web.config.WebProperties;
import com.ruoyi.framework.web.core.handler.GlobalExceptionHandler;
import com.ruoyi.framework.web.core.util.WebFrameworkUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证 Spring Security 在控制器前拒绝请求时，访问日志与响应中的业务结果一致。
 *
 * @author HuWillis
 * @since 1.0.0
 */
class SecurityAccessLogTest {

    /**
     * 未登录的请求应记录 401。
     *
     * @throws Exception 过滤或响应解析失败
     * @since 1.0.0
     */
    @Test
    void shouldLogAuthenticationRequired() throws Exception {
        assertDenial(401, (request, response) -> new AuthenticationEntryPointImpl().commence(
                (HttpServletRequest) request, (HttpServletResponse) response,
                new InsufficientAuthenticationException("未登录")));
    }

    /**
     * 权限不足的请求应记录 403。
     *
     * @throws Exception 过滤或响应解析失败
     * @since 1.0.0
     */
    @Test
    void shouldLogAccessDenied() throws Exception {
        assertDenial(403, (request, response) -> new AccessDeniedHandlerImpl().handle(
                (HttpServletRequest) request, (HttpServletResponse) response, new AccessDeniedException("权限不足")));
    }

    /**
     * 用户类型与当前端不匹配时，令牌过滤器直接返回的错误也要进入访问日志。
     *
     * @throws Exception 过滤或响应解析失败
     * @since 1.0.0
     */
    @Test
    void shouldLogTokenUserTypeMismatch() throws Exception {
        OAuth2TokenCommonApi tokens = mock(OAuth2TokenCommonApi.class);
        OAuth2AccessTokenCheckRespDTO member = new OAuth2AccessTokenCheckRespDTO();
        member.setUserType(UserTypeEnum.MEMBER.getValue());
        when(tokens.checkAccessToken("member")).thenReturn(member);
        GlobalExceptionHandler errors = new GlobalExceptionHandler("test", log -> fail("权限拒绝不属于系统异常"));
        TokenAuthenticationFilter filter = new TokenAuthenticationFilter(new SecurityProperties(), errors, tokens);
        assertDenial(403, (request, response) -> {
            ((MockHttpServletRequest) request).addHeader("Authorization", "Bearer member");
            filter.doFilter(request, response, (req, res) -> fail("用户类型不匹配时不得进入业务处理"));
        });
    }

    /**
     * 保留既有 HTTP 状态与错误响应，并检查交给异步持久化的唯一一条访问日志。
     *
     * @param expectedCode 预期的业务错误码
     * @param security 控制器前的安全处理逻辑
     * @throws Exception 过滤或响应解析失败
     * @since 1.0.0
     */
    private void assertDenial(int expectedCode, FilterChain security) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin-api/system/auth/get-permission-info");
        WebFrameworkUtils.setLoginUserType(request, UserTypeEnum.ADMIN.getValue());
        MockHttpServletResponse response = new MockHttpServletResponse();
        List<ApiAccessLogCreateReqDTO> logs = new ArrayList<>();
        ApiAccessLogFilter filter = new ApiAccessLogFilter(new WebProperties(), "test", logs::add);
        filter.doFilter(request, response, security);

        JsonNode body = JsonUtils.parseTree(response.getContentAsByteArray());
        assertEquals(200, response.getStatus());
        assertEquals(expectedCode, body.get("code").asInt());
        assertEquals(1, logs.size());
        assertEquals(expectedCode, logs.get(0).getResultCode());
        assertEquals(body.get("msg").asText(), logs.get(0).getResultMsg());
    }
}
