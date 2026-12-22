package com.ruoyi.workflow.engine.behavior;

import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.workflow.form.service.BpmFormDictValidator;
import org.flowable.bpmn.model.CallActivity;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.impl.bpmn.behavior.CallActivityBehavior;
import org.flowable.engine.impl.persistence.entity.ExecutionEntity;
import org.flowable.engine.impl.util.CommandContextUtil;
import org.flowable.engine.impl.util.IOParameterUtil;

import java.util.Map;

/**
 * 在 Flowable 的同一命令事务中按接收方表单校验主子流程变量，校验失败时阻止推进。
 *
 * @author HuWillis
 * @since 1.0.0
 */
final class BpmCallActivityBehavior extends CallActivityBehavior {

    /** 按实例绑定的定义版本读取表单。 */
    private final BpmProcessDefinitionService definitionService;
    /** 使用接收方租户的可选项。 */
    private final DictDataApi dictDataApi;

    /**
     * 保留引擎的调用节点配置，复用业务表单的字典校验。
     *
     * @param activity 流程模型中的调用节点
     * @param definitionService 已发布的表单定义查询服务
     * @param dictDataApi 启用字典项校验接口
     * @since 1.0.0
     */
    BpmCallActivityBehavior(CallActivity activity, BpmProcessDefinitionService definitionService,
                            DictDataApi dictDataApi) {
        super(activity);
        this.definitionService = definitionService;
        this.dictDataApi = dictDataApi;
    }

    /**
     * 子流程首次写入时，继承和显式映射的变量均没有可沿用的历史值。
     *
     * @param child 新建的子流程实例
     * @param variables 引擎解析后的输入变量
     *
     * @since 1.0.0
     */
    @Override
    protected void initializeVariables(ExecutionEntity child, Map<String, Object> variables) {
        validate(child, variables, null);
        super.initializeVariables(child, variables);
    }

    /**
     * 按引擎配置解析一次输出表达式，校验通过后再按原作用域写回主流程。
     *
     * @param parent 等待回传的主流程执行
     * @param child 即将结束的子流程实例
     *
     * @since 1.0.0
     */
    @Override
    public void completing(DelegateExecution parent, DelegateExecution child) {
        CallActivity activity = (CallActivity) parent.getCurrentFlowElement();
        if (activity.getOutParameters().isEmpty()) {
            return;
        }
        Map<String, Object> values = IOParameterUtil.extractOutVariables(activity.getOutParameters(), child,
                CommandContextUtil.getProcessEngineConfiguration().getExpressionManager());
        boolean local = activity.isUseLocalScopeForOutParameters();
        Map<String, Object> previous = local ? parent.getVariablesLocal(values.keySet())
                : parent.getVariables(values.keySet());
        validate(parent, values, previous);
        if (local) {
            parent.setVariablesLocal(values);
        } else {
            parent.setVariables(values);
        }
    }

    /** 异步执行也按目标实例恢复租户，避免读取发起方或工作线程残留的字典。 */
    private void validate(DelegateExecution target, Map<String, Object> values, Map<String, Object> previous) {
        FlowableUtils.execute(target.getTenantId(), () -> BpmFormDictValidator.validate(dictDataApi,
                definitionService.getProcessDefinitionInfo(target.getProcessDefinitionId()), values, previous));
    }
}
