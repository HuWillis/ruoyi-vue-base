package com.ruoyi.workflow.engine.trigger.http;

import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.engine.util.BpmHttpRequestUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import org.flowable.engine.runtime.ProcessInstance;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * {@link BpmHttpCallbackTrigger} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmHttpCallbackTriggerTest extends BaseMockitoUnitTest {

    /**
     * HTTP回调触发器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmHttpCallbackTrigger httpCallbackTrigger;

    /**
     * 模拟流程实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessInstanceQueryService processInstanceQueryService;

    /**
     * 核对 execute 在 bodyNull 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testExecute_bodyNull() {
        ProcessInstance processInstance = mock(ProcessInstance.class);
        when(processInstanceQueryService.getProcessInstance("process-instance-1")).thenReturn(processInstance);
        // 准备参数：回调配置未配置 body
        BpmSimpleModelNodeVO.TriggerSetting.HttpRequestTriggerSetting setting =
                new BpmSimpleModelNodeVO.TriggerSetting.HttpRequestTriggerSetting();
        setting.setUrl("http://127.0.0.1/callback");
        setting.setCallbackTaskDefineKey("task1");

        try (MockedStatic<BpmHttpRequestUtils> httpRequestUtilsMockedStatic = mockStatic(BpmHttpRequestUtils.class)) {
            httpCallbackTrigger.execute("process-instance-1", JsonUtils.toJsonString(setting));

            // 断言：body 为空时不会空指针，并追加回调的 taskDefineKey
            ArgumentCaptor<List<BpmSimpleModelNodeVO.HttpRequestParam>> bodyCaptor = ArgumentCaptor.forClass(List.class);
            httpRequestUtilsMockedStatic.verify(() -> BpmHttpRequestUtils.executeBpmHttpRequest(same(processInstance),
                    eq("http://127.0.0.1/callback"), isNull(), bodyCaptor.capture(), eq(false), isNull()));
            List<BpmSimpleModelNodeVO.HttpRequestParam> body = bodyCaptor.getValue();
            assertEquals(1, body.size());
            assertEquals("taskDefineKey", body.get(0).getKey());
            assertEquals("task1", body.get(0).getValue());
        }
    }

}
