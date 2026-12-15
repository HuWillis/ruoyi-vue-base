package com.ruoyi.workflow.engine.trigger.form;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO.TriggerSetting.FormTriggerSetting;
import com.ruoyi.workflow.model.enums.BpmTriggerTypeEnum;
import com.ruoyi.workflow.engine.trigger.BpmTrigger;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.workflow.engine.util.SimpleModelUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateService;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * BPM 更新流程表单触发器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class BpmFormUpdateTrigger implements BpmTrigger {

    /**
     * 流程实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceQueryService processInstanceQueryService;
    /**
     * 流程实例变更服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceUpdateService processInstanceUpdateService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public BpmTriggerTypeEnum getType() {
        return BpmTriggerTypeEnum.FORM_UPDATE;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void execute(String processInstanceId, String param) {
        // 1. 解析更新流程表单配置
        List<FormTriggerSetting> settings = JsonUtils.parseObject(param, new TypeReference<List<FormTriggerSetting>>() {});
        if (CollUtil.isEmpty(settings)) {
            log.error("[execute][流程({}) 更新流程表单触发器配置为空]", processInstanceId);
            return;
        }

        // 2. 获取流程变量
        Map<String, Object> processVariables = processInstanceQueryService.getProcessInstance(processInstanceId).getProcessVariables();

        // 3. 更新流程变量
        for (FormTriggerSetting setting : settings) {
            if (CollUtil.isEmpty(setting.getUpdateFormFields())) {
                continue;
            }
            // 配置了条件，判断条件是否满足
            boolean isFormUpdateNeeded = true;
            if (setting.getConditionType() != null) {
                String conditionExpression = SimpleModelUtils.buildConditionExpression(
                        setting.getConditionType(), setting.getConditionExpression(), setting.getConditionGroups());
                isFormUpdateNeeded = BpmnModelUtils.evalConditionExpress(processVariables, conditionExpression);
            }
            // 更新流程表单
            if (isFormUpdateNeeded) {
                processInstanceUpdateService.updateProcessInstanceVariables(processInstanceId, setting.getUpdateFormFields());
            }
        }
    }
}
