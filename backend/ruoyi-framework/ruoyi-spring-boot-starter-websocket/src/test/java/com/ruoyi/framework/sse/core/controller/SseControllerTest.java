package com.ruoyi.framework.sse.core.controller;

import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.sse.config.SseProperties;
import com.ruoyi.framework.sse.core.session.SseConnection;
import com.ruoyi.framework.sse.core.session.SseEmitterSessionManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * {@link SseController} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class SseControllerTest {

    /**
     * 维护已建立的会话及其用户关联。
     *
     * @since 1.0.0
     */
    private SseEmitterSessionManager sessionManager;
    /**
     * 用于模拟请求的MVC测试客户端。
     *
     * @since 1.0.0
     */
    private MockMvc mockMvc;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        sessionManager = new SseEmitterSessionManager(1000L);
        mockMvc = MockMvcBuilders.standaloneSetup(new SseController(sessionManager, new SseProperties()))
                .addPlaceholderValue("ruoyi.sse.path", "/infra/sse").build();
    }

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        sessionManager.shutdown();
        SecurityContextHolder.clearContext();
    }

    /**
     * 验证 connect 正常输入时的处理结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConnect_success() throws Exception {
        // mock 方法：登录用户
        login(1L, 1, 100L);

        // 调用：请求参数、tenant-id 请求头中伪造的用户类型与租户，应被忽略
        MvcResult result = mockMvc.perform(get("/infra/sse/connect")
                        .param("clientId", "tab-1").param("userType", "2").param("tenantId", "999")
                        .header("tenant-id", "999").header("Last-Event-ID", "E0"))
                .andExpect(request().asyncStarted())
                .andExpect(status().isOk())
                .andReturn();
        // 断言：响应头
        assertEquals("text/event-stream;charset=UTF-8", result.getResponse().getContentType());
        assertEquals("no-cache, no-transform", result.getResponse().getHeader("Cache-Control"));
        assertEquals("no", result.getResponse().getHeader("X-Accel-Buffering"));
        assertEquals("keep-alive", result.getResponse().getHeader("Connection"));
        // 断言：首帧为 connected
        String body = result.getResponse().getContentAsString();
        assertTrue(body.startsWith("retry:5000\nevent:connected\ndata:"), body);
        // 断言：连接的租户、用户类型取自 LoginUser
        SseConnection connection = sessionManager.getConnections().iterator().next();
        assertTrue(body.contains(connection.getConnectionId()));
        assertEquals(1L, connection.getTenantId());
        assertEquals(1, connection.getUserType());
        assertEquals(100L, connection.getUserId());
        assertEquals("tab-1", connection.getClientId());
        assertNotNull(connection.getExpiresTime());
    }

    /**
     * 核对 connect 在 notLogin 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConnect_notLogin() throws Exception {
        mockMvc.perform(get("/infra/sse/connect")).andExpect(status().isUnauthorized());
        assertEquals(0, sessionManager.getConnectionCount());
    }

    /**
     * 核对 connect 在 invalidClientId 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConnect_invalidClientId() throws Exception {
        // mock 方法：登录用户
        login(1L, 1, 100L);

        mockMvc.perform(get("/infra/sse/connect").param("clientId", "bad id\n"))
                .andExpect(status().isBadRequest());
        assertEquals(0, sessionManager.getConnectionCount());
    }

    /**
     * 核对 connect 在 shutdown 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConnect_shutdown() throws Exception {
        // mock 方法：登录用户，服务停机中
        login(1L, 1, 100L);
        sessionManager.shutdown();

        mockMvc.perform(get("/infra/sse/connect")).andExpect(status().isServiceUnavailable());
        assertEquals(0, sessionManager.getConnectionCount());
    }

    /**
     * 验证 close 正常输入时的处理结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testClose_success() throws Exception {
        login(1L, 1, 100L);
        mockMvc.perform(get("/infra/sse/connect")).andExpect(request().asyncStarted());
        SseConnection connection = sessionManager.getConnections().iterator().next();

        mockMvc.perform(post("/infra/sse/close").param("connectionId", connection.getConnectionId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(true));
        assertNull(sessionManager.getConnection(connection.getConnectionId()));
    }

    /**
     * 验证 close 在 otherUser 场景下的处理行为。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testClose_otherUser() throws Exception {
        login(1L, 1, 100L);
        mockMvc.perform(get("/infra/sse/connect")).andExpect(request().asyncStarted());
        SseConnection connection = sessionManager.getConnections().iterator().next();

        // 调用，并断言：同编号、不同租户的用户
        login(2L, 1, 100L);
        mockMvc.perform(post("/infra/sse/close").param("connectionId", connection.getConnectionId()))
                .andExpect(jsonPath("$.code").value(403));
        // 调用，并断言：同租户、不同用户
        login(1L, 1, 101L);
        mockMvc.perform(post("/infra/sse/close").param("connectionId", connection.getConnectionId()))
                .andExpect(jsonPath("$.code").value(403));
        assertNotNull(sessionManager.getConnection(connection.getConnectionId()));
    }

    /**
     * 验证 close 目标不存在时的处理结果。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testClose_notExists() throws Exception {
        // mock 方法：登录用户
        login(1L, 1, 100L);

        mockMvc.perform(post("/infra/sse/close").param("connectionId", "sse:not-exists"))
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(false));
    }

    /**
     * 核对 maskToken 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testMaskToken() {
        // 调用，并断言：query 脱敏
        assertEquals("clientId=a&token=***", SseController.maskTokenQuery("clientId=a&token=abc123"));
        assertEquals("token=***&clientId=a", SseController.maskTokenQuery("token=abc123&clientId=a"));
        assertEquals("access_token=***", SseController.maskTokenQuery("access_token=abc"));
        assertEquals("mytoken=abc", SseController.maskTokenQuery("mytoken=abc"));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/infra/sse/connect");
        request.setQueryString("token=secret&clientId=tab");
        // 调用，并断言：完整请求地址脱敏
        assertEquals("/infra/sse/connect?token=***&clientId=tab", SseController.maskToken(request));
    }

    /**
     * 校验登录信息并建立认证状态。
     *
     * @param tenantId 租户编号
     * @param userType 用户类型
     * @param userId 用户编号
     * @since 1.0.0
     */
    private static void login(Long tenantId, Integer userType, Long userId) {
        LoginUser loginUser = new LoginUser().setTenantId(tenantId).setUserType(userType).setId(userId)
                .setExpiresTime(LocalDateTime.now().plusHours(1));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, Collections.emptyList()));
    }

}
