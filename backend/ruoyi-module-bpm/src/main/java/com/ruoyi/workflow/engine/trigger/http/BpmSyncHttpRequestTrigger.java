package com.ruoyi.workflow.engine.trigger.http;

import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO.TriggerSetting.HttpRequestTriggerSetting;
import com.ruoyi.workflow.model.enums.BpmTriggerTypeEnum;
import com.ruoyi.workflow.engine.util.BpmHttpRequestUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * BPM 发送同步 HTTP 请求触发器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class BpmSyncHttpRequestTrigger extends BpmAbstractHttpRequestTrigger {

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
        return BpmTriggerTypeEnum.HTTP_REQUEST;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void execute(String processInstanceId, String param) {
        // 1. 解析 http 请求配置
        HttpRequestTriggerSetting setting = JsonUtils.parseObject(param, HttpRequestTriggerSetting.class);
        if (setting == null) {
            log.error("[execute][流程({}) HTTP 触发器请求配置为空]", processInstanceId);
            return;
        }

        // 2. 发起请求
        ProcessInstance processInstance = processInstanceQueryService.getProcessInstance(processInstanceId);
        BpmHttpRequestUtils.executeBpmHttpRequest(processInstance,
                setting.getUrl(), setting.getHeader(), setting.getBody(), true, setting.getResponse());
    }

}
