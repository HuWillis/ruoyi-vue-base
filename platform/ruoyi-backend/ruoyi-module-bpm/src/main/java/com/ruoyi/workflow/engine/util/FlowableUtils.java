package com.ruoyi.workflow.engine.util;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.PageUtils;
import com.ruoyi.common.core.KeyValue;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.workflow.form.model.vo.BpmFormFieldVO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.model.enums.BpmModelFormTypeEnum;
import com.ruoyi.workflow.engine.enums.BpmnVariableConstants;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.SneakyThrows;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.common.engine.api.delegate.Expression;
import org.flowable.common.engine.api.query.Query;
import org.flowable.common.engine.api.variable.VariableContainer;
import org.flowable.common.engine.impl.el.ExpressionManager;
import org.flowable.common.engine.impl.identity.Authentication;
import org.flowable.common.engine.impl.variable.MapDelegateVariableContainer;
import org.flowable.engine.ManagementService;
import org.flowable.engine.ProcessEngineConfiguration;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.flowable.engine.impl.util.CommandContextUtil;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.TaskInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;

/**
 * Flowable 相关的工具方法。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class FlowableUtils {

    // ========== User 相关的工具方法 ==========

    /**
     * 将用户编号写入流程引擎的认证上下文。
     *
     * @param userId 用户编号
     * @since 1.0.0
     */
    public static void setAuthenticatedUserId(Long userId) {
        Authentication.setAuthenticatedUserId(String.valueOf(userId));
    }

    /**
     * 清除流程引擎当前线程的认证身份。
     *
     * @since 1.0.0
     */
    public static void clearAuthenticatedUserId() {
        Authentication.setAuthenticatedUserId(null);
    }

    /**
     * 以指定流程用户身份执行回调。
     *
     * @param <V> 值的类型
     * @param userId 用户编号
     * @param callable 回调函数
     * @return 指定用户身份下的回调结果
     * @since 1.0.0
     */
    public static <V> V executeAuthenticatedUserId(Long userId, Callable<V> callable) {
        setAuthenticatedUserId(userId);
        try {
            return callable.call();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            clearAuthenticatedUserId();
        }
    }

    /**
     * 获取租户编号。
     *
     * @return 租户编号
     * @since 1.0.0
     */
    public static String getTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        return tenantId != null ? String.valueOf(tenantId) : ProcessEngineConfiguration.NO_TENANT_ID;
    }

    /**
     * 执行当前任务。
     *
     * @param tenantIdStr 租户编号字符串
     * @param runnable 待执行任务
     * @since 1.0.0
     */
    public static void execute(String tenantIdStr, Runnable runnable) {
        if (ObjectUtil.isEmpty(tenantIdStr)
                || Objects.equals(tenantIdStr, ProcessEngineConfiguration.NO_TENANT_ID)) {
            runnable.run();
        } else {
            Long tenantId = Long.valueOf(tenantIdStr);
            TenantUtils.execute(tenantId, runnable);
        }
    }

    /**
     * 执行当前任务。
     *
     * @param <V> 值的类型
     * @param tenantIdStr 租户编号字符串
     * @param callable 回调函数
     * @return 回调的返回值
     * @since 1.0.0
     */
    @SneakyThrows
    public static <V> V execute(String tenantIdStr, Callable<V> callable) {
        if (ObjectUtil.isEmpty(tenantIdStr)
                || Objects.equals(tenantIdStr, ProcessEngineConfiguration.NO_TENANT_ID)) {
            return callable.call();
        } else {
            Long tenantId = Long.valueOf(tenantIdStr);
            return TenantUtils.execute(tenantId, callable);
        }
    }

    // ========== Execution 相关的工具方法 ==========

    /**
     * 格式化多实例（并签、或签）的 collectionVariable 变量（多实例对应的多审批人列表）
     *
     * @param activityId 活动编号
     * @return collectionVariable 变量
     * @since 1.0.0
     */
    public static String formatExecutionCollectionVariable(String activityId) {
        return activityId + "_assignees";
    }

    /**
     * 格式化多实例（并签、或签）的 collectionElementVariable 变量（当前实例对应的一个审批人）
     *
     * @param activityId 活动编号
     * @return collectionElementVariable 变量
     * @since 1.0.0
     */
    public static String formatExecutionCollectionElementVariable(String activityId) {
        return activityId + "_assignee";
    }

    /**
     * 判断是否为工作流的保留变量：它们由工作流维护，修改后会影响流程的状态、审批人、退回等逻辑。
     *
     * <p>
     * 1. {@link BpmnVariableConstants} 的流程实例、任务变量：PROCESS_、TASK_、RETURN_FLAG_ 前缀，以及 NEED_SIMULATE_TASK_IDS
     * 2. Flowable 内置的变量：_FLOWABLE_ 前缀，例如 {@link BpmnVariableConstants#PROCESS_INSTANCE_SKIP_EXPRESSION_ENABLED}
     * 3. 多实例的审批人变量：{节点编号}_assignees、{节点编号}_assignee，见 {@link #formatExecutionCollectionVariable(String)}
     *
     * @param name 变量名
     * @param bpmnModel 流程模型
     * @return 是否
     * @since 1.0.0
     */
    public static boolean isReservedVariable(String name, BpmnModel bpmnModel) {
        if (StrUtil.startWithAny(name, "PROCESS_", "TASK_", "_FLOWABLE_",
                StrUtil.removeSuffix(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_RETURN_FLAG, "%s"))
                || BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_NEED_SIMULATE_TASK_IDS.equals(name)) {
            return true;
        }
        return Stream.of(formatExecutionCollectionVariable(""), formatExecutionCollectionElementVariable(""))
                .anyMatch(suffix -> name.endsWith(suffix) && bpmnModel != null
                        && bpmnModel.getFlowElement(StrUtil.removeSuffix(name, suffix)) != null);
    }

    // ========== ProcessInstance 相关的工具方法 ==========

    /**
     * 读取流程实例状态。
     *
     * @param processInstance 流程实例
     * @return 流程实例状态
     * @since 1.0.0
     */
    public static Integer getProcessInstanceStatus(ProcessInstance processInstance) {
        return getProcessInstanceStatus(processInstance.getProcessVariables());
    }

    /**
     * 读取流程实例状态。
     *
     * @param processInstance 流程实例
     * @return 流程实例状态
     * @since 1.0.0
     */
    public static Integer getProcessInstanceStatus(HistoricProcessInstance processInstance) {
        return getProcessInstanceStatus(processInstance.getProcessVariables());
    }

    /**
     * 获取流程实例的状态。
     *
     * @param processVariables 流程实例的 variables
     * @return 状态
     * @since 1.0.0
     */
    private static Integer getProcessInstanceStatus(Map<String, Object> processVariables) {
        return (Integer) processVariables.get(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_STATUS);
    }

    /**
     * 获取流程实例的发起用户编号。
     *
     * @param processVariables 流程实例的 variables
     * @return 发起用户 ID
     * @since 1.0.0
     */
    public static Long getProcessInstanceStartUserId(Map<String, Object> processVariables) {
        return processVariables == null ? null : Convert.toLong(
                processVariables.get(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_ID));
    }

    /**
     * 获取流程实例的审批原因。
     *
     * @param processInstance 流程实例
     * @return 审批原因
     * @since 1.0.0
     */
    public static String getProcessInstanceReason(HistoricProcessInstance processInstance) {
        return (String) processInstance.getProcessVariables().get(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_REASON);
    }

    /**
     * 获取流程实例的表单。
     *
     * @param processInstance 流程实例
     * @return 表单
     * @since 1.0.0
     */
    public static Map<String, Object> getProcessInstanceFormVariable(ProcessInstance processInstance) {
        Map<String, Object> processVariables = new HashMap<>(processInstance.getProcessVariables());
        return filterProcessInstanceFormVariable(processVariables);
    }

    /**
     * 获取流程实例的表单。
     *
     * @param processInstance 流程实例
     * @return 表单
     * @since 1.0.0
     */
    public static Map<String, Object> getProcessInstanceFormVariable(HistoricProcessInstance processInstance) {
        Map<String, Object> processVariables = new HashMap<>(processInstance.getProcessVariables());
        return filterProcessInstanceFormVariable(processVariables);
    }

    /**
     * 过滤流程实例的表单。
     * <p>
     * 为什么要过滤？目前使用 processVariables 存储所有流程实例的拓展字段，需要过滤掉一部分的系统字段，从而实现表单的展示
     *
     * @param processVariables 流程实例的 variables
     * @return 过滤后的表单
     * @since 1.0.0
     */
    public static Map<String, Object> filterProcessInstanceFormVariable(Map<String, Object> processVariables) {
        processVariables.remove(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_STATUS);
        return processVariables;
    }

    /**
     * 获取流程实例的发起用户选择的审批人 Map。
     *
     * @param processInstance 流程实例
     * @return 发起用户选择的审批人 Map
     * @since 1.0.0
     */
    public static Map<String, List<Long>> getStartUserSelectAssignees(ProcessInstance processInstance) {
        return processInstance != null ? getStartUserSelectAssignees(processInstance.getProcessVariables()) : null;
    }

    /**
     * 获取流程实例的发起用户选择的审批人 Map。
     *
     * @param processVariables 流程变量
     * @return 发起用户选择的审批人 Map
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    public static Map<String, List<Long>> getStartUserSelectAssignees(Map<String, Object> processVariables) {
        if (processVariables == null) {
            return new HashMap<>();
        }
        return (Map<String, List<Long>>) processVariables.get(
                BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_SELECT_ASSIGNEES);
    }

    /**
     * 获取流程实例的审批用户选择的下一个节点的审批人 Map。
     *
     * @param processInstance 流程实例
     * @return 审批用户选择的下一个节点的审批人Map
     * @since 1.0.0
     */
    public static Map<String, List<Long>> getApproveUserSelectAssignees(ProcessInstance processInstance) {
        return processInstance != null ? getApproveUserSelectAssignees(processInstance.getProcessVariables()) : null;
    }

    /**
     * 获取流程实例的审批用户选择的下一个节点的审批人 Map。
     *
     * @param processVariables 流程变量
     * @return 审批用户选择的下一个节点的审批人Map Map
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    public static Map<String, List<Long>> getApproveUserSelectAssignees(Map<String, Object> processVariables) {
        if (processVariables == null) {
            return new HashMap<>();
        }
        return (Map<String, List<Long>>) processVariables.get(
                BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_APPROVE_USER_SELECT_ASSIGNEES);
    }

    /**
     * 获取单个流程实例的摘要。列表转换使用同一个 {@link SummaryBuilder} 复用本页的字段配置。
     *
     * @param processDefinitionInfo 流程定义快照，缺失时不生成摘要
     * @param processVariables 当前实例的变量，缺失或值为空的字段显示为空字符串
     * @return 流程表单返回摘要列表，无可展示字段时为空列表。其他表单返回 null
     * @since 1.0.0
     */
    public static List<KeyValue<String, String>> getSummary(BpmProcessDefinitionInfoDO processDefinitionInfo,
                                                            Map<String, Object> processVariables) {
        return new SummaryBuilder().build(processDefinitionInfo, processVariables);
    }

    /**
     * 每页创建一次，仅按已发布的流程定义编号复用摘要字段，不保存实例值或跨请求共享。
     *
     * @since 1.0.0
     */
    public static final class SummaryBuilder {

        /** 每个流程版本按显示顺序选出的字段。 */
        private final Map<String, List<BpmFormFieldVO>> fieldsByDefinition = new HashMap<>();

        /**
         * 根据当前行的流程变量生成独立摘要。自定义摘要遵循配置顺序，默认取表单前三个字段。
         *
         * @param definition 流程定义快照，无编号时直接解析
         * @param variables 本行实例变量，未填或显式清空的字段显示为空字符串
         * @return 摘要列表，无定义或非流程表单时返回 null
         * @since 1.0.0
         */
        public List<KeyValue<String, String>> build(BpmProcessDefinitionInfoDO definition, Map<String, Object> variables) {
            if (definition == null || !BpmModelFormTypeEnum.NORMAL.getType().equals(definition.getFormType())) {
                return null;
            }
            boolean custom = definition.getSummarySetting() != null
                    && Boolean.TRUE.equals(definition.getSummarySetting().getEnable());
            String id = definition.getProcessDefinitionId();
            List<BpmFormFieldVO> fields = id == null ? summaryFields(definition, custom)
                    : fieldsByDefinition.computeIfAbsent(id, key -> summaryFields(definition, custom));
            Map<String, Object> values = variables == null ? Collections.emptyMap() : variables;
            // 保留自定义和默认摘要原有的日期、集合等非空值格式。
            return convertList(fields, field -> new KeyValue<>(field.getTitle(), custom
                    ? Objects.toString(values.get(field.getField()), "")
                    : MapUtil.getStr(values, field.getField(), "")));
        }

        /** 只保留本页需要显示的字段，同名字段沿用表单中最后一次定义的标题。 */
        private static List<BpmFormFieldVO> summaryFields(BpmProcessDefinitionInfoDO definition, boolean custom) {
            Map<String, BpmFormFieldVO> fields = new LinkedHashMap<>();
            List<String> rules = definition.getFormFields();
            if (rules == null) {
                return Collections.emptyList();
            }
            for (String rule : rules) {
                parseFormField(JsonUtils.parseObject(rule, JsonNode.class), fields);
            }
            if (custom) {
                return convertList(definition.getSummarySetting().getSummary(), fields::get);
            }
            return fields.values().stream().limit(3).collect(Collectors.toList());
        }
    }

    /**
     * 递归解析表单字段。
     *
     * @param formFieldNode 表单字段节点
     * @param formFieldsMap 表单字段映射表
     * @since 1.0.0
     */
    private static void parseFormField(JsonNode formFieldNode, Map<String, BpmFormFieldVO> formFieldsMap) {
        if (formFieldNode == null || !formFieldNode.isObject()) {
            return;
        }

        // 如果 children 里存在对象节点，说明是布局组件；字符串节点是分割线、标签、文字等展示组件内容，直接跳过。
        JsonNode children = formFieldNode.get("children");
        if (children != null && children.isArray() && !children.isEmpty()) {
            boolean hasObjectChild = false;
            for (JsonNode child : children) {
                if (!child.isObject()) {
                    continue;
                }
                hasObjectChild = true;
                parseFormField(child, formFieldsMap);
            }
            if (hasObjectChild) {
                return;
            }
        }

        // 真实字段才加入 map
        BpmFormFieldVO formField = new BpmFormFieldVO()
                .setType(JsonUtils.getText(formFieldNode, "type"))
                .setField(JsonUtils.getText(formFieldNode, "field"))
                .setTitle(JsonUtils.getText(formFieldNode, "title"));
        if (StrUtil.isNotBlank(formField.getField())) {
            formFieldsMap.put(formField.getField(), formField);
        }
    }

    /**
     * 递归解析表单的字段规则，与 ruoyi-ui-admin-vue3 的 parseFormFields 一致：组件有 field 即为字段，并继续解析 children。
     *
     * <p>
     * 子表单（表格表单、子表单）的子字段在 props 中，属于子表单的值，不是流程变量，所以不解析，见 {@link #getSubFormFieldRules(JsonNode)}
     *
     * @param rule 组件的生成规则
     * @param fieldRules 字段规则，key 为字段名
     * @since 1.0.0
     */
    public static void parseFormFieldRules(JsonNode rule, Map<String, JsonNode> fieldRules) {
        parseFormFieldRules(rule, fieldRules::put);
    }

    /**
     * 递归解析表单的字段规则，解析方式与 {@link #parseFormFieldRules(JsonNode, Map)} 相同，按组件顺序回调每个字段。
     *
     * @param rule 组件的生成规则
     * @param consumer 字段回调，参数为字段名、组件规则
     * @since 1.0.0
     */
    public static void parseFormFieldRules(JsonNode rule, BiConsumer<String, JsonNode> consumer) {
        if (rule == null || !rule.isObject()) {
            return;
        }
        String field = JsonUtils.getText(rule, "field");
        if (StrUtil.isNotBlank(field)) {
            consumer.accept(field, rule);
        }
        JsonNode children = rule.get("children");
        if (children != null && children.isArray()) {
            children.forEach(child -> parseFormFieldRules(child, consumer));
        }
    }

    /**
     * 在当前表单作用域内同时遍历布局和联动新增的字段。字符串数组只引用已有组件，
     * 不引入新字段。退回时的字段权限仍使用原有解析入口，不因联动而扩大可写范围。
     *
     * @param rule 当前组件规则
     * @param consumer 字段名与组件规则的回调
     * @since 1.0.0
     */
    public static void parseFormFieldRulesWithControls(JsonNode rule, BiConsumer<String, JsonNode> consumer) {
        parseFormFieldRules(rule, (name, field) -> {
            consumer.accept(name, field);
            JsonNode controls = field.path("control");
            if (!controls.isArray()) {
                return;
            }
            controls.forEach(control -> {
                JsonNode rules = control.path("rule");
                if (rules.isArray() && !rules.path(0).isTextual()) {
                    rules.forEach(child -> parseFormFieldRulesWithControls(child, consumer));
                }
            });
        });
    }

    /**
     * 获取子表单的子字段规则，与 ruoyi-ui-admin-vue3 的 parseSubFormFields 一致：表格表单在 props.columns[].rule，子表单在 props.rule。
     *
     * @param rule 组件的生成规则
     * @return 子字段规则；不是子表单时，返回 null
     * @since 1.0.0
     */
    public static List<JsonNode> getSubFormFieldRules(JsonNode rule) {
        String type = JsonUtils.getText(rule, "type");
        JsonNode props = rule.get("props");
        List<JsonNode> subFieldRules = new ArrayList<>();
        if ("tableForm".equals(type)) {
            if (props != null && props.get("columns") != null) {
                props.get("columns").forEach(column -> collectFieldRules(column.get("rule"), subFieldRules));
            }
            return subFieldRules;
        }
        if ("group".equals(type)) {
            collectFieldRules(props != null ? props.get("rule") : null, subFieldRules);
            return subFieldRules;
        }
        return null;
    }

    /**
     * 收集组件规则中的字段：递归布局组件，不进入字段组件内部。
     *
     * @param rules 规则
     * @param fieldRules 字段规则
     * @since 1.0.0
     */
    private static void collectFieldRules(JsonNode rules, List<JsonNode> fieldRules) {
        if (rules == null || !rules.isArray()) {
            return;
        }
        rules.forEach(rule -> {
            if (!rule.isObject()) {
                return;
            }
            if (StrUtil.isNotBlank(JsonUtils.getText(rule, "field"))) {
                fieldRules.add(rule);
            } else {
                collectFieldRules(rule.get("children"), fieldRules);
            }
        });
    }

    // ========== Task 相关的工具方法 ==========

    /**
     * 获取任务的状态。
     *
     * @param task 任务
     * @return 状态
     * @since 1.0.0
     */
    public static Integer getTaskStatus(TaskInfo task) {
        return (Integer) task.getTaskLocalVariables().get(BpmnVariableConstants.TASK_VARIABLE_STATUS);
    }

    /**
     * 获取任务的审批原因。
     *
     * @param task 任务
     * @return 审批原因
     * @since 1.0.0
     */
    public static String getTaskReason(TaskInfo task) {
        return (String) task.getTaskLocalVariables().get(BpmnVariableConstants.TASK_VARIABLE_REASON);
    }

    /**
     * 获取任务的签名图片 URL。
     *
     * @param task 任务
     * @return 签名图片 URL
     * @since 1.0.0
     */
    public static String getTaskSignPicUrl(TaskInfo task) {
        return (String) task.getTaskLocalVariables().get(BpmnVariableConstants.TASK_SIGN_PIC_URL);
    }

    /**
     * 获取任务的表单。
     *
     * @param task 任务
     * @return 表单
     * @since 1.0.0
     */
    public static Map<String, Object> getTaskFormVariable(TaskInfo task) {
        Map<String, Object> formVariables = new HashMap<>(task.getTaskLocalVariables());
        filterTaskFormVariable(formVariables);
        return formVariables;
    }

    /**
     * 过滤任务的表单。
     * <p>
     * 为什么要过滤？目前使用 taskLocalVariables 存储所有任务的拓展字段，需要过滤掉一部分的系统字段，从而实现表单的展示
     *
     * @param taskLocalVariables 任务的 taskLocalVariables
     * @return 过滤后的表单
     * @since 1.0.0
     */
    public static Map<String, Object> filterTaskFormVariable(Map<String, Object> taskLocalVariables) {
        taskLocalVariables.remove(BpmnVariableConstants.TASK_VARIABLE_STATUS);
        taskLocalVariables.remove(BpmnVariableConstants.TASK_VARIABLE_REASON);
        taskLocalVariables.remove(BpmnVariableConstants.TASK_DELEGATE_RETURN_USERS);
        taskLocalVariables.remove(BpmnVariableConstants.TASK_SIGN_WAIT_ASSIGNEE);
        taskLocalVariables.remove(BpmnVariableConstants.TASK_VARIABLE_REVISION_ASSIGNEE);
        taskLocalVariables.remove(BpmnVariableConstants.TASK_VARIABLE_REVISION_TARGET_NODE);
        taskLocalVariables.remove(BpmnVariableConstants.TASK_VARIABLE_REVISION_ID);
        return taskLocalVariables;
    }

    // ========== Expression 相关的工具方法 ==========

    /**
     * 在指定上下文中计算表达式的值。
     *
     * @param variableContainer 变量容器
     * @param expressionString 表达式字符串
     * @param processEngineConfiguration 流程引擎配置
     * @return 表达式求值结果
     * @since 1.0.0
     */
    private static Object getExpressionValue(VariableContainer variableContainer, String expressionString,
                                             ProcessEngineConfigurationImpl processEngineConfiguration) {
        assert processEngineConfiguration != null;
        ExpressionManager expressionManager = processEngineConfiguration.getExpressionManager();
        assert expressionManager != null;
        Expression expression = expressionManager.createExpression(expressionString);
        return expression.getValue(variableContainer);
    }

    /**
     * 在指定上下文中计算表达式的值。
     *
     * @param variableContainer 变量容器
     * @param expressionString 表达式字符串
     * @return 表达式求值结果
     * @since 1.0.0
     */
    public static Object getExpressionValue(VariableContainer variableContainer, String expressionString) {
        ProcessEngineConfigurationImpl processEngineConfiguration = CommandContextUtil.getProcessEngineConfiguration();
        if (processEngineConfiguration != null) {
            return getExpressionValue(variableContainer, expressionString, processEngineConfiguration);
        }
        // 如果 ProcessEngineConfigurationImpl 获取不到，则需要通过 ManagementService 来获取
        ManagementService managementService = SpringUtil.getBean(ManagementService.class);
        assert managementService != null;
        return managementService.executeCommand(context ->
                getExpressionValue(variableContainer, expressionString, CommandContextUtil.getProcessEngineConfiguration()));
    }

    /**
     * 在指定上下文中计算表达式的值。
     *
     * @param variable 变量
     * @param expressionString 表达式字符串
     * @return 表达式求值结果
     * @since 1.0.0
     */
    public static Object getExpressionValue(Map<String, Object> variable, String expressionString) {
        VariableContainer variableContainer = new MapDelegateVariableContainer(variable, VariableContainer.empty());
        return getExpressionValue(variableContainer, expressionString);
    }

    /**
     * 对已限定租户、筛选条件和顺序的引擎查询分页。超出末页时只读总数。
     *
     * @param query 引擎查询，计数和取数使用同一组条件
     * @param page 分页参数
     * @param <T> 引擎返回的记录类型
     * @return 当前页及符合条件的总数
     * @since 1.0.0
     */
    public static <T> PageResult<T> queryPage(Query<?, T> query, PageParam page) {
        long total = query.count();
        int offset = PageUtils.getStart(page);
        if (offset >= total) {
            return PageResult.empty(total);
        }
        return new PageResult<>(query.listPage(offset, page.getPageSize()), total);
    }

}
