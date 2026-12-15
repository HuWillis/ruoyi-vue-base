package com.ruoyi.workflow.engine.listener;

import com.google.common.collect.ImmutableList;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.model.enums.BpmTriggerTypeEnum;
import com.ruoyi.workflow.engine.enums.BpmnModelConstants;
import com.ruoyi.workflow.engine.trigger.BpmTrigger;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import org.flowable.bpmn.model.ServiceTask;
import org.flowable.engine.delegate.DelegateExecution;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.mockito.Mockito.*;

/**
 * {@link BpmTriggerTaskDelegate} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmTriggerTaskDelegateTest extends BaseMockitoUnitTest {

    /**
     * 触发器任务委派。
     *
     * @since 1.0.0
     */
    private BpmTriggerTaskDelegate triggerTaskDelegate;

    /**
     * 表单更新触发器。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmTrigger formUpdateTrigger;
    /**
     * HTTP请求触发器。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmTrigger httpRequestTrigger;
    /**
     * 流程执行上下文。
     *
     * @since 1.0.0
     */
    @Mock
    private DelegateExecution execution;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        // 模拟 Spring 注入 List<BpmTrigger>，并执行 @PostConstruct 按类型分组
        when(formUpdateTrigger.getType()).thenReturn(BpmTriggerTypeEnum.FORM_UPDATE);
        when(httpRequestTrigger.getType()).thenReturn(BpmTriggerTypeEnum.HTTP_REQUEST);
        triggerTaskDelegate = new BpmTriggerTaskDelegate();
        ReflectionTestUtils.setField(triggerTaskDelegate, "triggers", ImmutableList.of(formUpdateTrigger, httpRequestTrigger));
        ReflectionTestUtils.invokeMethod(triggerTaskDelegate, "init");
    }

    /**
     * 核对 execute 在 dispatchByType 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_dispatchByType() {
        // 准备参数：触发器节点配置为更新流程表单
        when(execution.getCurrentFlowElement()).thenReturn(buildTriggerTask(BpmTriggerTypeEnum.FORM_UPDATE, "param-1"));
        when(execution.getProcessInstanceId()).thenReturn("process-instance-1");

        triggerTaskDelegate.execute(execution);
        // 断言：只分发给类型匹配的触发器
        verify(formUpdateTrigger).execute("process-instance-1", "param-1");
        verify(httpRequestTrigger, never()).execute(any(), any());
    }

    /**
     * 核对 execute 在 triggerNotFound 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_triggerNotFound() {
        // 准备参数：触发器节点的类型，没有对应的触发器实现
        when(execution.getCurrentFlowElement()).thenReturn(buildTriggerTask(BpmTriggerTypeEnum.FORM_DELETE, "param-1"));

        triggerTaskDelegate.execute(execution);
        // 断言：不执行任何触发器
        verify(formUpdateTrigger, never()).execute(any(), any());
        verify(httpRequestTrigger, never()).execute(any(), any());
    }

    /**
     * 构建触发器任务。
     *
     * @param triggerType BPM Simple 触发器类型枚举
     * @param param 参数
     * @return 触发器任务
     * @since 1.0.0
     */
    private static ServiceTask buildTriggerTask(BpmTriggerTypeEnum triggerType, String param) {
        ServiceTask serviceTask = new ServiceTask();
        serviceTask.setId("trigger-1");
        BpmnModelUtils.addExtensionElement(serviceTask, BpmnModelConstants.TRIGGER_TYPE, triggerType.getType());
        BpmnModelUtils.addExtensionElement(serviceTask, BpmnModelConstants.TRIGGER_PARAM, param);
        return serviceTask;
    }

}
