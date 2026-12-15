package com.ruoyi.workflow.engine.trigger.form;

import com.google.common.collect.ImmutableList;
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

import static org.mockito.Mockito.*;

/**
 * {@link BpmFormUpdateTrigger} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmFormUpdateTriggerTest extends BaseMockitoUnitTest {

    /**
     * 表单更新触发器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmFormUpdateTrigger formUpdateTrigger;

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
        // 准备参数：无条件、条件满足、条件不满足、未配置更新字段
        List<FormTriggerSetting> settings = ImmutableList.of(
                buildUpdateSetting(null, Collections.singletonMap("a", 1)),
                buildUpdateSetting("${match}", Collections.singletonMap("b", 2)),
                buildUpdateSetting("${notMatch}", Collections.singletonMap("c", 3)),
                buildUpdateSetting("${match}", null));

        try (MockedStatic<BpmnModelUtils> bpmnModelUtilsMockedStatic = mockStatic(BpmnModelUtils.class)) {
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.evalConditionExpress(processVariables, "${match}"))
                    .thenReturn(true);
            bpmnModelUtilsMockedStatic.when(() -> BpmnModelUtils.evalConditionExpress(processVariables, "${notMatch}"))
                    .thenReturn(false);

            formUpdateTrigger.execute("process-instance-1", JsonUtils.toJsonString(settings));
        }
        // 断言：只更新无条件、条件满足的表单字段
        verify(processInstanceUpdateService).updateProcessInstanceVariables("process-instance-1", Collections.singletonMap("a", 1));
        verify(processInstanceUpdateService).updateProcessInstanceVariables("process-instance-1", Collections.singletonMap("b", 2));
        verify(processInstanceUpdateService, times(2)).updateProcessInstanceVariables(anyString(), anyMap());
    }

    /**
     * 验证 execute 在 settingsEmpty 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecute_settingsEmpty() {
        formUpdateTrigger.execute("process-instance-1", "[]");
        // 断言：配置为空时，不查询、不更新流程变量
        verifyNoInteractions(processInstanceQueryService, processInstanceUpdateService);
    }

    /**
     * 构造更新操作配置。
     *
     * @param conditionExpression 条件表达式
     * @param updateFormFields 更新表单字段
     * @return 流程表单触发器设置
     * @since 1.0.0
     */
    private static FormTriggerSetting buildUpdateSetting(String conditionExpression, Map<String, Object> updateFormFields) {
        FormTriggerSetting setting = new FormTriggerSetting();
        if (conditionExpression != null) {
            setting.setConditionType(BpmSimpleModeConditionTypeEnum.EXPRESSION.getType());
            setting.setConditionExpression(conditionExpression);
        }
        setting.setUpdateFormFields(updateFormFields);
        return setting;
    }

}
