package com.ruoyi.workflow.engine.trigger.http;

import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.model.enums.BpmHttpRequestParamTypeEnum;
import com.ruoyi.workflow.model.enums.BpmTriggerTypeEnum;
import com.ruoyi.workflow.engine.util.BpmHttpRequestUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * BPM HTTP 回调触发器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class BpmHttpCallbackTrigger extends BpmAbstractHttpRequestTrigger {

    /**
     * 流程实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceQueryService processInstanceQueryService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public BpmTriggerTypeEnum getType() {
        return BpmTriggerTypeEnum.HTTP_CALLBACK;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void execute(String processInstanceId, String param) {
        // 1. 解析 http 请求配置
        BpmSimpleModelNodeVO.TriggerSetting.HttpRequestTriggerSetting setting = JsonUtils.parseObject(param,
                BpmSimpleModelNodeVO.TriggerSetting.HttpRequestTriggerSetting.class);
        if (setting == null) {
            log.error("[execute][流程({}) HTTP 回调触发器配置为空]", processInstanceId);
            return;
        }

        // 2. 发起请求
        ProcessInstance processInstance = processInstanceQueryService.getProcessInstance(processInstanceId);
        List<BpmSimpleModelNodeVO.HttpRequestParam> body = setting.getBody() == null
                ? new ArrayList<>() : new ArrayList<>(setting.getBody());
        body.add(new BpmSimpleModelNodeVO.HttpRequestParam()
                .setKey("taskDefineKey") // 重要：回调请求 taskDefineKey 需要传给被调用方，用于回调执行
                .setType(BpmHttpRequestParamTypeEnum.FIXED_VALUE.getType()).setValue(setting.getCallbackTaskDefineKey()));
        BpmHttpRequestUtils.executeBpmHttpRequest(processInstance,
                setting.getUrl(), setting.getHeader(), body, false, null);
    }

}
