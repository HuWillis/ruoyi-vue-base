package com.ruoyi.workflow.engine.candidate;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.util.object.ObjectUtils;
import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.workflow.model.enums.BpmUserTaskApproveTypeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskAssignStartUserHandlerTypeEnum;
import com.ruoyi.workflow.engine.enums.BpmTaskCandidateStrategyEnum;
import com.ruoyi.workflow.engine.listener.BpmCopyTaskDelegate;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import com.google.common.annotations.VisibleForTesting;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.*;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.runtime.ProcessInstance;

import java.util.*;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.MODEL_DEPLOY_FAIL_TASK_CANDIDATE_NOT_CONFIG;

/**
 * {@link BpmTaskCandidateStrategy} 的调用者，用于调用对应的策略，实现任务的候选人的计算
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class BpmTaskCandidateInvoker {

    /**
     * 策略映射表。
     *
     * @since 1.0.0
     */
    private final Map<BpmTaskCandidateStrategyEnum, BpmTaskCandidateStrategy> strategyMap = new HashMap<>();

    /**
     * 后台用户跨模块接口。
     *
     * @since 1.0.0
     */
    private final AdminUserApi adminUserApi;

    /**
     * 发布时读取当前租户的候选策略，已发布实例仍按原模型执行。
     *
     * @since 1.0.0
     */
    private final DictDataApi dictDataApi;

    /**
     * 创建 BpmTaskCandidateInvoker 实例并初始化策略列表、后台用户接口。
     *
     * @param strategyList 策略列表
     * @param adminUserApi 后台用户跨模块接口
     * @param dictDataApi 发布时校验可选的候选策略
     * @since 1.0.0
     */
    public BpmTaskCandidateInvoker(List<BpmTaskCandidateStrategy> strategyList,
                                   AdminUserApi adminUserApi, DictDataApi dictDataApi) {
        strategyList.forEach(strategy -> {
            BpmTaskCandidateStrategy oldStrategy = strategyMap.put(strategy.getStrategy(), strategy);
            Assert.isNull(oldStrategy, "策略(%s) 重复", strategy.getStrategy());
        });
        this.adminUserApi = adminUserApi;
        this.dictDataApi = dictDataApi;
    }

    /**
     * 校验流程模型的任务分配规则全部都配置了。
     * <p>
     * 目的：如果有规则未配置，会导致流程任务找不到负责人，进而流程无法进行下去！
     *
     * @param bpmnBytes BPMN字节数组
     * @since 1.0.0
     */
    public void validateBpmnConfig(byte[] bpmnBytes) {
        BpmnModel bpmnModel = BpmnModelUtils.getBpmnModel(bpmnBytes);
        assert bpmnModel != null;
        Set<String> strategies = new LinkedHashSet<>();
        for (UserTask task : BpmnModelUtils.getBpmnModelElements(bpmnModel, UserTask.class)) {
            Integer approveType = BpmnModelUtils.parseApproveType(task);
            if (!ObjectUtils.equalsAny(approveType, BpmUserTaskApproveTypeEnum.AUTO_APPROVE.getType(),
                    BpmUserTaskApproveTypeEnum.AUTO_REJECT.getType())) {
                strategies.add(validateCandidate(task));
            }
        }
        // 抄送由服务任务执行，其他委托不使用人员分配策略。
        for (ServiceTask task : BpmnModelUtils.getBpmnModelElements(bpmnModel, ServiceTask.class)) {
            if (ImplementationType.IMPLEMENTATION_TYPE_DELEGATEEXPRESSION.equals(task.getImplementationType())
                    && BpmCopyTaskDelegate.EXPRESSION.equals(task.getImplementation())) {
                strategies.add(validateCandidate(task));
            }
        }
        if (!strategies.isEmpty()) {
            dictDataApi.validateDictDataList("bpm_task_candidate_strategy", strategies);
        }
    }

    /** 先逐节点校验策略及参数，再按去重后的策略编码一次性校验租户可选性。 */
    private String validateCandidate(FlowElement task) {
        Integer strategy = BpmnModelUtils.parseCandidateStrategy(task);
        if (BpmTaskCandidateStrategyEnum.valueOf(strategy) == null
                || BpmTaskCandidateStrategyEnum.ASSIGN_EMPTY.getStrategy().equals(strategy)) {
            throw exception(MODEL_DEPLOY_FAIL_TASK_CANDIDATE_NOT_CONFIG, task.getName());
        }
        BpmTaskCandidateStrategy candidateStrategy = getCandidateStrategy(strategy);
        String param = BpmnModelUtils.parseCandidateParam(task);
        if (candidateStrategy.isParamRequired() && StrUtil.isBlank(param)) {
            throw exception(MODEL_DEPLOY_FAIL_TASK_CANDIDATE_NOT_CONFIG, task.getName());
        }
        candidateStrategy.validateParam(param);
        return String.valueOf(strategy);
    }

    /**
     * 计算任务的候选人。
     * <p>
     * 忽略数据权限，避免因为过滤，导致找不到候选人。
     *
     * @param execution 执行任务
     * @return 用户编号集合
     * @since 1.0.0
     */
    @DataPermission(enable = false)
    public Set<Long> calculateUsersByTask(DelegateExecution execution) {
        // 注意：解决极端情况下，Flowable 异步调用，导致租户 id 丢失的情况
        // 例如说，SIMPLE 延迟器在 trigger 的时候！！！
        return FlowableUtils.execute(execution.getTenantId(), () -> {
            // 审批类型非人工审核时，不进行计算候选人。原因是：后续会自动通过、不通过
            FlowElement flowElement = execution.getCurrentFlowElement();
            Integer approveType = BpmnModelUtils.parseApproveType(flowElement);
            if (ObjectUtils.equalsAny(approveType,
                    BpmUserTaskApproveTypeEnum.AUTO_APPROVE.getType(),
                    BpmUserTaskApproveTypeEnum.AUTO_REJECT.getType())) {
                return new HashSet<>();
            }

            // 1.1 计算任务的候选人
            Integer strategy = BpmnModelUtils.parseCandidateStrategy(flowElement);
            String param = BpmnModelUtils.parseCandidateParam(flowElement);
            Set<Long> userIds = getCandidateStrategy(strategy).calculateUsersByTask(execution, param);
            // 1.2 移除被禁用的用户
            removeDisableUsers(userIds);

            // 2. 候选人为空时，根据“审批人为空”的配置补充
            if (CollUtil.isEmpty(userIds)) {
                userIds = getCandidateStrategy(BpmTaskCandidateStrategyEnum.ASSIGN_EMPTY.getStrategy())
                        .calculateUsersByTask(execution, param);
                // ASSIGN_EMPTY 策略，不需要移除被禁用的用户。原因是，再移除，可能会出现更没审批人了！！！
            }

            // 3. 移除发起人的用户
            ProcessInstance processInstance = SpringUtil.getBean(BpmProcessInstanceQueryService.class)
                    .getProcessInstance(execution.getProcessInstanceId());
            Assert.notNull(processInstance, "流程实例({}) 不存在", execution.getProcessInstanceId());
            removeStartUserIfSkip(userIds, flowElement, Long.valueOf(processInstance.getStartUserId()));
            return userIds;
        });
    }

    /**
     * 根据流程活动的配置计算候选用户。
     * <p>
     * 忽略数据权限，避免因为过滤，导致找不到候选人。
     *
     * @param bpmnModel BPMN模型
     * @param activityId 活动节点编号
     * @param startUserId 发起人编号
     * @param processDefinitionId 流程定义编号
     * @param processVariables 流程变量
     * @return 匹配记录集合
     * @since 1.0.0
     */
    @DataPermission(enable = false)
    public Set<Long> calculateUsersByActivity(BpmnModel bpmnModel, String activityId,
                                              Long startUserId, String processDefinitionId, Map<String, Object> processVariables) {
        // 如果是 CallActivity 子流程，不进行计算候选人
        FlowElement flowElement = BpmnModelUtils.getFlowElementById(bpmnModel, activityId);
        if (flowElement instanceof CallActivity || flowElement instanceof SubProcess) {
            return new HashSet<>();
        }
        // 审批类型非人工审核时，不进行计算候选人。原因是：后续会自动通过、不通过
        Integer approveType = BpmnModelUtils.parseApproveType(flowElement);
        if (ObjectUtils.equalsAny(approveType,
                BpmUserTaskApproveTypeEnum.AUTO_APPROVE.getType(),
                BpmUserTaskApproveTypeEnum.AUTO_REJECT.getType())) {
            return new HashSet<>();
        }

        // 1.1 计算任务的候选人
        Integer strategy = BpmnModelUtils.parseCandidateStrategy(flowElement);
        String param = BpmnModelUtils.parseCandidateParam(flowElement);
        Set<Long> userIds = getCandidateStrategy(strategy).calculateUsersByActivity(bpmnModel, activityId, param,
                startUserId, processDefinitionId, processVariables);
        // 1.2 移除被禁用的用户
        removeDisableUsers(userIds);

        // 2. 候选人为空时，根据“审批人为空”的配置补充
        if (CollUtil.isEmpty(userIds)) {
            userIds = getCandidateStrategy(BpmTaskCandidateStrategyEnum.ASSIGN_EMPTY.getStrategy())
                    .calculateUsersByActivity(bpmnModel, activityId, param, startUserId, processDefinitionId, processVariables);
            // ASSIGN_EMPTY 策略，不需要移除被禁用的用户。原因是，再移除，可能会出现更没审批人了！！！
        }

        // 3. 移除发起人的用户
        removeStartUserIfSkip(userIds, flowElement, startUserId);
        return userIds;
    }

    /**
     * 移除停用用户。
     *
     * @param assigneeUserIds 办理人用户编号集合
     * @since 1.0.0
     */
    @VisibleForTesting
    void removeDisableUsers(Set<Long> assigneeUserIds) {
        if (CollUtil.isEmpty(assigneeUserIds)) {
            return;
        }
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(assigneeUserIds);
        assigneeUserIds.removeIf(id -> {
            AdminUserRespDTO user = userMap.get(id);
            return user == null || CommonStatusEnum.isDisable(user.getStatus());
        });
    }

    /**
     * 如果“审批人与发起人相同时”，配置了 SKIP 跳过，则移除发起人。
     * <p>
     * 注意：如果只有一个候选人，则不处理，避免无法审批
     *
     * @param assigneeUserIds 当前分配的候选人
     * @param flowElement 当前节点
     * @param startUserId 发起人
     * @since 1.0.0
     */
    @VisibleForTesting
    void removeStartUserIfSkip(Set<Long> assigneeUserIds, FlowElement flowElement, Long startUserId) {
        if (CollUtil.size(assigneeUserIds) <= 1) {
            return;
        }
        Integer assignStartUserHandlerType = BpmnModelUtils.parseAssignStartUserHandlerType(flowElement);
        if (ObjectUtil.notEqual(assignStartUserHandlerType, BpmUserTaskAssignStartUserHandlerTypeEnum.SKIP.getType())) {
            return;
        }
        assigneeUserIds.remove(startUserId);
    }

    /**
     * 获取候选人策略。
     *
     * @param strategy 处理策略
     * @return 候选人策略
     * @since 1.0.0
     */
    private BpmTaskCandidateStrategy getCandidateStrategy(Integer strategy) {
        BpmTaskCandidateStrategyEnum strategyEnum = BpmTaskCandidateStrategyEnum.valueOf(strategy);
        Assert.notNull(strategyEnum, "策略(%s) 不存在", strategy);
        BpmTaskCandidateStrategy strategyObj = strategyMap.get(strategyEnum);
        Assert.notNull(strategyObj, "策略(%s) 不存在", strategy);
        return strategyObj;
    }

}