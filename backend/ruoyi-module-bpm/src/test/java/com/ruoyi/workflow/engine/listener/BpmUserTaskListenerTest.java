package com.ruoyi.workflow.engine.listener;

import com.google.common.collect.ImmutableList;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.engine.util.BpmHttpRequestUtils;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import org.flowable.common.engine.api.delegate.Expression;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.service.delegate.DelegateTask;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.AnnotatedGenericBeanDefinition;
import org.springframework.beans.factory.support.SimpleBeanDefinitionRegistry;
import org.springframework.context.annotation.AnnotationBeanNameGenerator;

import java.util.List;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * {@link BpmUserTaskListener} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmUserTaskListenerTest extends BaseMockitoUnitTest {

    /**
     * 用户任务监听器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmUserTaskListener userTaskListener;

    /**
     * 模拟流程实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceQueryService processInstanceQueryService;
    /**
     * 监听器配置。
     *
     * @since 1.0.0
     */
    @Mock
    private Expression listenerConfig;

    /**
     * 核对 notify 在 bodyNull 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testNotify_bodyNull() {
        // mock 方法：监听器未配置 body
        ProcessInstance processInstance = mock(ProcessInstance.class);
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        BpmSimpleModelNodeVO.ListenerHandler listenerHandler = new BpmSimpleModelNodeVO.ListenerHandler()
                .setPath("http://127.0.0.1/listener");
        DelegateTask delegateTask = mock(DelegateTask.class);
        when(delegateTask.getProcessInstanceId()).thenReturn("process-instance-1");
        when(delegateTask.getAssignee()).thenReturn("1");
        when(delegateTask.getTaskDefinitionKey()).thenReturn("task1");
        when(delegateTask.getId()).thenReturn("task-1");

        try (MockedStatic<BpmnModelUtils> bpmnModelUtilsMockedStatic = mockStatic(BpmnModelUtils.class);
             MockedStatic<BpmHttpRequestUtils> httpRequestUtilsMockedStatic = mockStatic(BpmHttpRequestUtils.class)) {
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.parseListenerConfig(listenerConfig))
                    .thenReturn(listenerHandler);

            userTaskListener.notify(delegateTask);

            // 断言：body 为空时不会空指针，并追加任务相关的固定参数
            ArgumentCaptor<List<BpmSimpleModelNodeVO.HttpRequestParam>> bodyCaptor = ArgumentCaptor.forClass(List.class);
            httpRequestUtilsMockedStatic.verify(() -> BpmHttpRequestUtils.executeBpmHttpRequest(same(processInstance),
                    eq("http://127.0.0.1/listener"), isNull(), bodyCaptor.capture(), eq(false), isNull()));
            List<BpmSimpleModelNodeVO.HttpRequestParam> body = bodyCaptor.getValue();
            assertEquals(ImmutableList.of("processInstanceId", "assignee", "taskDefinitionKey", "taskId"),
                    convertList(body, BpmSimpleModelNodeVO.HttpRequestParam::getKey));
            assertEquals(ImmutableList.of("process-instance-1", "1", "task1", "task-1"),
                    convertList(body, BpmSimpleModelNodeVO.HttpRequestParam::getValue));
        }
    }

    /**
     * 核对 delegateExpression 在 beanName 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testDelegateExpression_beanName() {
        // 断言：BPMN 中的 DELEGATE_EXPRESSION，与组件扫描的默认 Bean 名称一致，不受包路径影响
        String beanName = AnnotationBeanNameGenerator.INSTANCE.generateBeanName(
                new AnnotatedGenericBeanDefinition(BpmUserTaskListener.class), new SimpleBeanDefinitionRegistry());
        assertEquals(BpmUserTaskListener.DELEGATE_EXPRESSION, "${" + beanName + "}");
    }

}
