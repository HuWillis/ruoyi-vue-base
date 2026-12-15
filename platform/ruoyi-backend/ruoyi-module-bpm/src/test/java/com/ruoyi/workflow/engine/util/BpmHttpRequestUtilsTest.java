package com.ruoyi.workflow.engine.util;

import cn.hutool.extra.spring.SpringUtil;
import com.google.common.collect.ImmutableSet;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.instance.api.event.BpmProcessInstanceStatusEvent;
import com.ruoyi.workflow.engine.config.BpmHttpRequestProperties;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateService;
import org.flowable.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.Set;

import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.web.core.util.WebFrameworkUtils.HEADER_TENANT_ID;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_INSTANCE_HTTP_CALL_ERROR;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * {@link BpmHttpRequestUtils} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmHttpRequestUtilsTest extends BaseMockitoUnitTest {

    /**
     * 模拟流程实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceQueryService processInstanceQueryService;
    /**
     * 模拟流程实例变更服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceUpdateService processInstanceUpdateService;
    /**
     * 流程实例。
     *
     * @since 1.0.0
     */
    @Mock
    private ProcessInstance processInstance;
    /**
     * 模拟HTTP客户端的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private RestTemplate restTemplate;

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        TenantContextHolder.clear();
    }

    /**
     * 核对 executeBpmHttpRequest 在 statusEventTenantFromProcessInstance 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecuteBpmHttpRequest_statusEventTenantFromProcessInstance() {
        // 准备参数：事务完成后的回调可能已经没有租户上下文，但流程实例仍带有租户编号
        BpmProcessInstanceStatusEvent event = new BpmProcessInstanceStatusEvent(this);
        event.setId("process-instance");
        when(processInstanceQueryService.getProcessInstance("process-instance")).thenReturn(processInstance);
        when(processInstance.getTenantId()).thenReturn("tenant-1");
        when(restTemplate.exchange(anyString(), any(), any(), eq(String.class))).thenReturn(ResponseEntity.ok("{}"));

        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(BpmProcessInstanceQueryService.class))
                    .thenReturn(processInstanceQueryService);
            springUtilMockedStatic.when(() -> SpringUtil.getBean(RestTemplate.class)).thenReturn(restTemplate);

            BpmHttpRequestUtils.executeBpmHttpRequest(event, "http://callback");
        }
        // 断言：请求头使用流程实例租户，而不是已清空的上下文租户
        ArgumentCaptor<HttpEntity<Object>> requestCaptor = ArgumentCaptor.captor();
        verify(restTemplate).exchange(eq("http://callback"), any(), requestCaptor.capture(), eq(String.class));
        assertEquals("tenant-1", requestCaptor.getValue().getHeaders().getFirst(HEADER_TENANT_ID));
    }

    /**
     * 验证 executeBpmHttpRequest 在 disabled 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecuteBpmHttpRequest_disabled() {
        // 准备参数：默认关闭，不做任何校验，与原有行为一致
        BpmHttpRequestProperties properties = new BpmHttpRequestProperties();
        properties.setDenyHosts(Collections.singleton("169.254.169.254"));

        // 调用，并断言：仍然发起请求
        executeBpmHttpRequestSuccess(properties, "http://169.254.169.254/latest");
    }

    /**
     * 验证 executeBpmHttpRequest 在 allowHostMatch 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecuteBpmHttpRequest_allowHostMatch() {
        // 准备参数：域名、IP 精确匹配，忽略大小写
        BpmHttpRequestProperties properties = buildProperties(ImmutableSet.of("ERP.example.internal", "10.0.0.8", "::1"), Collections.emptySet());

        // 调用，并断言：发起请求
        executeBpmHttpRequestSuccess(properties, "https://erp.EXAMPLE.internal/api",
                "http://10.0.0.8:8080/callback", "http://[::1]:48080/callback");
    }

    /**
     * 验证 executeBpmHttpRequest 在 denyHostFirst 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecuteBpmHttpRequest_denyHostFirst() {
        // 准备参数：同时在黑名单、白名单中，黑名单优先
        BpmHttpRequestProperties properties = buildProperties(Collections.singleton("10.0.0.8"), Collections.singleton(" 10.0.0.8 "));

        // 调用，并断言：拒绝请求
        executeBpmHttpRequestFail(properties, "http://10.0.0.8/callback");
    }

    /**
     * 验证 executeBpmHttpRequest 在 notInAllowHosts 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecuteBpmHttpRequest_notInAllowHosts() {
        // 准备参数：白名单非空时，只允许列表中的域名或 IP，不做后缀、包含匹配
        BpmHttpRequestProperties properties = buildProperties(Collections.singleton("erp.example.internal"), Collections.emptySet());

        // 调用，并断言：拒绝请求
        executeBpmHttpRequestFail(properties, "http://a.erp.example.internal/callback",
                "http://erp.example.internal.evil.com/callback", "http://10.0.0.9/callback");
    }

    /**
     * 验证 executeBpmHttpRequest 在 emptyHosts 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecuteBpmHttpRequest_emptyHosts() {
        // 准备参数：开启，但黑白名单都为空时，不额外限制
        BpmHttpRequestProperties properties = buildProperties(Collections.emptySet(), Collections.emptySet());

        // 调用，并断言：发起请求
        executeBpmHttpRequestSuccess(properties, "http://169.254.169.254/latest");
    }

    /**
     * 验证 executeBpmHttpRequest 在 denyHostsOnly 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecuteBpmHttpRequest_denyHostsOnly() {
        // 准备参数：只配置黑名单时，命中黑名单拒绝
        BpmHttpRequestProperties properties = buildProperties(Collections.emptySet(), Collections.singleton("169.254.169.254"));

        // 调用，并断言：拒绝请求
        executeBpmHttpRequestFail(properties, "http://169.254.169.254/latest");
    }

    /**
     * 验证 executeBpmHttpRequest 在 invalidUrl 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecuteBpmHttpRequest_invalidUrl() {
        // 准备参数：开启后，只允许带域名或 IP 的 http、https 地址
        BpmHttpRequestProperties properties = buildProperties(Collections.emptySet(), Collections.emptySet());

        // 调用，并断言：拒绝请求
        executeBpmHttpRequestFail(properties, "ftp://10.0.0.8/callback", "file:///etc/passwd",
                "//10.0.0.8/callback", "callback", "http:///callback", "", null);
    }

    /**
     * 构建配置属性。
     *
     * @param allowHosts 参与处理的元素集合
     * @param denyHosts 参与处理的元素集合
     * @return 配置属性
     * @since 1.0.0
     */
    private static BpmHttpRequestProperties buildProperties(Set<String> allowHosts, Set<String> denyHosts) {
        BpmHttpRequestProperties properties = new BpmHttpRequestProperties();
        properties.setEnabled(true);
        properties.setAllowHosts(allowHosts);
        properties.setDenyHosts(denyHosts);
        return properties;
    }

    /**
     * 执行流程HTTP请求成功。
     *
     * @param properties 配置属性
     * @param urls 地址集合
     * @since 1.0.0
     */
    private void executeBpmHttpRequestSuccess(BpmHttpRequestProperties properties, String... urls) {
        when(restTemplate.exchange(anyString(), any(), any(), eq(String.class))).thenReturn(ResponseEntity.ok("{}"));
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(BpmHttpRequestProperties.class)).thenReturn(properties);
            springUtilMockedStatic.when(() -> SpringUtil.getBean(BpmProcessInstanceUpdateService.class))
                    .thenReturn(processInstanceUpdateService);
            springUtilMockedStatic.when(() -> SpringUtil.getBean(RestTemplate.class)).thenReturn(restTemplate);

            for (String url : urls) {
                BpmHttpRequestUtils.executeBpmHttpRequest(processInstance, url, null, null, false, null);
                // 断言：使用原有 RestTemplate 发起请求
                verify(restTemplate).exchange(eq(url), any(), any(), eq(String.class));
            }
        }
    }

    /**
     * 执行流程HTTP请求失败。
     *
     * @param properties 配置属性
     * @param urls 地址集合
     * @since 1.0.0
     */
    private void executeBpmHttpRequestFail(BpmHttpRequestProperties properties, String... urls) {
        try (MockedStatic<SpringUtil> springUtilMockedStatic = mockStatic(SpringUtil.class)) {
            springUtilMockedStatic.when(() -> SpringUtil.getBean(BpmHttpRequestProperties.class)).thenReturn(properties);

            for (String url : urls) {
                assertServiceException(() -> BpmHttpRequestUtils.executeBpmHttpRequest(processInstance, url,
                        null, null, false, null), PROCESS_INSTANCE_HTTP_CALL_ERROR);
            }
        }
        // 断言：未发起请求
        verify(restTemplate, never()).exchange(anyString(), any(), any(), eq(String.class));
    }

}
