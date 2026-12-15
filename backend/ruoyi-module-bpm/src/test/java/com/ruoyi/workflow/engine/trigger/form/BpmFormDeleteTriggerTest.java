package com.ruoyi.workflow.engine.trigger.form;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO.TriggerSetting.FormTriggerSetting;
import com.ruoyi.workflow.model.enums.BpmSimpleModeConditionTypeEnum;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateService;
import org.flowable.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.mockito.Mockito.*;

/**
 * {@link BpmFormDeleteTrigger} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmFormDeleteTriggerTest extends BaseMockitoUnitTest {

    /**
     * 表单删除触发器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmFormDeleteTrigger formDeleteTrigger;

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
     * 核对 execute 在 conditionFilter 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_conditionFilter() {
        Map<String, Object> processVariables = Collections.singletonMap("day", 3);
        ProcessInstance processInstance = mock(ProcessInstance.class);
        when(processInstance.getProcessVariables()).thenReturn(processVariables);
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        // 准备参数：无条件、条件满足、条件不满足
        List<FormTriggerSetting> settings = ImmutableList.of(
                buildDeleteSetting(null, Collections.singleton("a")),
                buildDeleteSetting("${match}", Collections.singleton("b")),
                buildDeleteSetting("${notMatch}", Collections.singleton("c")));

        try (MockedStatic<BpmnModelUtils> bpmnModelUtilsMockedStatic = mockStatic(BpmnModelUtils.class)) {
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.evalConditionExpress(processVariables, "${match}"))
                    .thenReturn(true);
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.evalConditionExpress(processVariables, "${notMatch}"))
                    .thenReturn(false);

            formDeleteTrigger.execute("process-instance-1", JsonUtils.toJsonString(settings));
        }
        // 断言：合并删除无条件、条件满足的表单字段
        verify(processInstanceUpdateService).removeProcessInstanceVariables("process-instance-1", ImmutableSet.of("a", "b"));
    }

    /**
     * 验证 execute 在 conditionNotMatched 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_conditionNotMatched() {
        ProcessInstance processInstance = mock(ProcessInstance.class);
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        // 准备参数：条件不满足
        List<FormTriggerSetting> settings = ImmutableList.of(buildDeleteSetting("${notMatch}", Collections.singleton("c")));

        try (MockedStatic<BpmnModelUtils> bpmnModelUtilsMockedStatic = mockStatic(BpmnModelUtils.class)) {
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.evalConditionExpress(any(), eq("${notMatch}")))
                    .thenReturn(false);

            formDeleteTrigger.execute("process-instance-1", JsonUtils.toJsonString(settings));
        }
        // 断言：没有需要删除的字段时，不删除流程变量
        verifyNoInteractions(processInstanceUpdateService);
    }

    /**
     * 构造删除操作配置。
     *
     * @param conditionExpression 条件表达式
     * @param deleteFields 删除字段
     * @return 流程表单触发器设置
     * @since 1.0.0
     */
    private static FormTriggerSetting buildDeleteSetting(String conditionExpression, Set<String> deleteFields) {
        FormTriggerSetting setting = new FormTriggerSetting();
        if (conditionExpression != null) {
            setting.setConditionType(BpmSimpleModeConditionTypeEnum.EXPRESSION.getType());
            setting.setConditionExpression(conditionExpression);
        }
        setting.setDeleteFields(deleteFields);
        return setting;
    }

}
