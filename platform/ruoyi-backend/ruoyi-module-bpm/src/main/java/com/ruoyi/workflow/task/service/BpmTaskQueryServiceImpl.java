package com.ruoyi.workflow.task.service;

import org.flowable.engine.RuntimeService;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.*;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.common.util.number.NumberUtils;
import com.ruoyi.common.util.object.PageUtils;
import com.ruoyi.workflow.task.model.vo.BpmTaskRespVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskPageReqVO;
import com.ruoyi.workflow.task.convert.BpmTaskConvert;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;

import com.ruoyi.workflow.task.model.enums.BpmTaskSignTypeEnum;
import com.ruoyi.workflow.task.model.enums.BpmTaskStatusEnum;
import com.ruoyi.workflow.task.model.enums.BpmAttachmentTypeEnum;
import com.ruoyi.workflow.engine.enums.BpmnVariableConstants;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.workflow.form.service.BpmFormService;
import com.ruoyi.workflow.model.service.BpmModelService;
import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.*;
import org.flowable.engine.HistoryService;
import org.flowable.engine.ManagementService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.task.Attachment;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskInfo;
import org.flowable.task.api.TaskQuery;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.task.api.history.HistoricTaskInstanceQuery;
import org.flowable.task.service.history.NativeHistoricTaskInstanceQuery;
import org.flowable.task.service.impl.persistence.entity.TaskEntity;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.flowable.variable.service.impl.types.IntegerType;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.util.collection.CollectionUtils.*;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.*;
import static com.ruoyi.workflow.engine.enums.BpmnModelConstants.START_USER_NODE_ID;
import static com.ruoyi.workflow.engine.util.BpmnModelUtils.*;

/**
 * 流程任务实例【读】Service 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@Service
public class BpmTaskQueryServiceImpl implements BpmTaskQueryService {

    /**
     * 任务服务。
     *
     * @since 1.0.0
     */
    @Resource
    private TaskService taskService;
    /**
     * 查询历史流程实例和任务记录。
     *
     * @since 1.0.0
     */
    @Resource
    private HistoryService historyService;

    /**
     * 在尚无历史记录时核验运行中实例的归属。
     *
     * @since 1.0.0
     */
    @Resource
    private RuntimeService runtimeService;
    /**
     * 访问流程引擎的管理与作业接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ManagementService managementService;

    /**
     * 流程定义接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessDefinitionService bpmProcessDefinitionService;
    /**
     * 流程模型接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmModelService modelService;
    /**
     * 动态表单服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmFormService formService;

    // ========== Query 查询相关方法 ==========

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<Task> getTaskTodoPage(Long userId, BpmTaskPageReqVO pageVO) {
        TaskQuery taskQuery = taskService.createTaskQuery()
                .taskAssignee(String.valueOf(userId)) // 分配给自己
                .active()
                // 排除退回修改中的任务：等待修改人重新提交，审批人暂时不能处理。在查询条件中排除，保证分页准确
                .taskVariableValueNotEquals(BpmnVariableConstants.TASK_VARIABLE_STATUS, BpmTaskStatusEnum.WAIT_REVISION.getStatus())
                // 列表摘要从本页的流程实例批量取值，任务查询无需重复关联流程变量。
                .taskTenantId(FlowableUtils.getTenantId())
                .orderByTaskCreateTime().desc().orderByTaskId().desc();
        if (StrUtil.isNotBlank(pageVO.getName())) {
            taskQuery.taskNameLike("%" + pageVO.getName() + "%");
        }
        if (StrUtil.isNotEmpty(pageVO.getCategory())) {
            taskQuery.taskCategory(pageVO.getCategory());
        }
        if (StrUtil.isNotEmpty(pageVO.getProcessDefinitionKey())) {
            taskQuery.processDefinitionKey(pageVO.getProcessDefinitionKey());
        }
        if (ArrayUtil.isNotEmpty(pageVO.getCreateTime())) {
            // 包含区间两端：taskCreatedAfter、taskCreatedBefore 不包含边界，所以前后各扩展 1 毫秒
            taskQuery.taskCreatedAfter(new Date(DateUtils.of(pageVO.getCreateTime()[0]).getTime() - 1));
            taskQuery.taskCreatedBefore(new Date(DateUtils.of(pageVO.getCreateTime()[1]).getTime() + 1));
        }
        return FlowableUtils.queryPage(taskQuery, pageVO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public BpmTaskRespVO getTodoTask(Long userId, String taskId, String processInstanceId) {
        if (StrUtil.isBlank(processInstanceId)) {
            return null;
        }
        // 指定任务和默认待办必须从同一租户、同一实例的运行任务中选择。
        List<Task> tasks = taskService.createTaskQuery().taskTenantId(FlowableUtils.getTenantId())
                .processInstanceId(processInstanceId).active().includeTaskLocalVariables()
                .orderByTaskCreateTime().asc().orderByTaskId().asc().list();
        Task todoTask = findTodoTask(tasks, userId, taskId);
        if (todoTask == null) {
            return null;
        }
        List<Task> childrenTasks = getAllChildrenTaskListByParentTaskId(todoTask.getId(), tasks);

        BpmnModel bpmnModel = bpmProcessDefinitionService.getProcessDefinitionBpmnModel(todoTask.getProcessDefinitionId());
        Map<Integer, BpmTaskRespVO.OperationButtonSetting> buttonsSetting = BpmnModelUtils.parseButtonsSetting(
                bpmnModel, todoTask.getTaskDefinitionKey());
        Boolean signEnable = parseSignEnable(bpmnModel, todoTask.getTaskDefinitionKey());
        Boolean reasonRequire = parseReasonRequire(bpmnModel, todoTask.getTaskDefinitionKey());
        Integer nodeType = parseNodeType(BpmnModelUtils.getFlowElementById(bpmnModel, todoTask.getTaskDefinitionKey()));

        // 任务表单
        BpmFormDO taskForm = null;
        if (StrUtil.isNotBlank(todoTask.getFormKey())) {
            taskForm = formService.getForm(NumberUtils.parseLong(todoTask.getFormKey()));
        }

        return BpmTaskConvert.INSTANCE.buildTodoTask(todoTask, childrenTasks, buttonsSetting, taskForm)
                .setNodeType(nodeType).setSignEnable(signEnable).setReasonRequire(reasonRequire)
                .setRevisionId((String) todoTask.getTaskLocalVariables().get(BpmnVariableConstants.TASK_VARIABLE_REVISION_ID));
    }

    /**
     * 优先使用本人能处理的指定任务，否则返回最早的待办。退回修改中的任务不参与兜底。
     *
     * @param tasks 按创建时间和编号排序的运行任务
     * @param userId 登录用户编号
     * @param taskId 指定任务编号，可为空
     * @return 当前用户的待办，没有时返回 null
     * @since 1.0.0
     */
    private Task findTodoTask(List<Task> tasks, Long userId, String taskId) {
        Task first = null;
        for (Task task : tasks) {
            if (isWaitRevisionTask(task) || !(isAssignUserTask(userId, task) || isAddSignUserTask(userId, task))) {
                continue;
            }
            if (StrUtil.isBlank(taskId) || taskId.equals(task.getId())) {
                return task;
            }
            if (first == null) {
                first = task;
            }
        }
        return first;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Task getRevisionTask(Long userId, String processInstanceId, String taskId) {
        if (StrUtil.isAllEmpty(processInstanceId, taskId)) {
            return null;
        }
        TaskQuery taskQuery = buildRevisionTaskQuery(userId);
        if (StrUtil.isNotEmpty(processInstanceId)) {
            taskQuery.processInstanceId(processInstanceId);
        }
        // 传递 taskId 时，只查询该任务，避免误用该流程实例中的其它任务
        if (StrUtil.isNotEmpty(taskId)) {
            taskQuery.taskId(taskId);
        }
        return CollUtil.getFirst(taskQuery.orderByTaskCreateTime().asc().orderByTaskId().asc().list());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<Task> getRevisionTaskPage(Long userId, BpmTaskPageReqVO pageVO) {
        TaskQuery taskQuery = buildRevisionTaskQuery(userId)
                .orderByTaskCreateTime().desc() // 创建时间倒序
                .orderByTaskId().desc(); // 创建时间相同时，按编号排序，保证分页稳定
        return FlowableUtils.queryPage(taskQuery, pageVO);
    }

    /**
     * 构建指定用户的退回修改中（WAIT_REVISION）的任务查询。
     *
     * <p>
     * 修改人记录在任务变量中，而不是 assignee（仍然是审批人），所以按任务变量查询，并限定当前租户
     *
     * @param userId 用户编号，即修改人
     * @return 任务查询
     * @since 1.0.0
     */
    private TaskQuery buildRevisionTaskQuery(Long userId) {
        return taskService.createTaskQuery()
                .taskTenantId(FlowableUtils.getTenantId())
                .active()
                .taskVariableValueEquals(BpmnVariableConstants.TASK_VARIABLE_REVISION_ASSIGNEE, String.valueOf(userId))
                .taskVariableValueEquals(BpmnVariableConstants.TASK_VARIABLE_STATUS, BpmTaskStatusEnum.WAIT_REVISION.getStatus())
                .includeTaskLocalVariables();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<HistoricTaskInstance> getTaskDonePage(Long userId, BpmTaskPageReqVO pageVO) {
        // Flowable 的历史任务 API 没有排除指定节点的条件。先在数据库排除发起节点，再按可见任务分页。
        NativeHistoricTaskInstanceQuery query = historyService.createNativeHistoricTaskInstanceQuery();
        String filter = doneTaskFilter(query, userId, pageVO);
        long total = query.sql("SELECT COUNT(*)" + filter).count();
        int offset = PageUtils.getStart(pageVO);
        if (offset >= total) {
            return PageResult.empty(total);
        }

        // 一个任务有多个局部变量。先按任务编号取一页，避免变量联表后把同一个任务拆到两页。
        List<HistoricTaskInstance> page = query.sql("SELECT T.ID_" + filter + " ORDER BY T.END_TIME_ DESC, T.ID_ DESC")
                .listPage(offset, pageVO.getPageSize());
        if (page.isEmpty()) {
            return PageResult.empty(total);
        }
        List<HistoricTaskInstance> tasks = historyService.createHistoricTaskInstanceQuery()
                .taskTenantId(FlowableUtils.getTenantId()).taskAssignee(String.valueOf(userId)).finished()
                .taskIds(convertList(page, HistoricTaskInstance::getId)).includeTaskLocalVariables()
                .orderByHistoricTaskInstanceEndTime().desc().orderByTaskId().desc().list();
        return new PageResult<>(tasks, total);
    }

    /**
     * 总数和页内编号共用筛选条件。表名由引擎解析，租户、办理人和所有用户输入都通过参数绑定。
     *
     * @param query 本次查询的参数载体
     * @param userId 当前办理人编号
     * @param page 已办筛选条件，创建时间包含两个端点
     * @return 带表名和筛选条件的 SQL 片段，不包含排序或分页
     * @since 1.0.0
     */
    private String doneTaskFilter(NativeHistoricTaskInstanceQuery query, Long userId, BpmTaskPageReqVO page) {
        StringBuilder sql = new StringBuilder(" FROM ").append(managementService.getTableName(HistoricTaskInstance.class))
                .append(" T WHERE T.TENANT_ID_ = #{tenant} AND T.ASSIGNEE_ = #{assignee} AND T.END_TIME_ IS NOT NULL")
                .append(" AND (T.TASK_DEF_KEY_ IS NULL OR T.TASK_DEF_KEY_ <> #{startNode})");
        query.parameter("tenant", FlowableUtils.getTenantId()).parameter("assignee", String.valueOf(userId))
                .parameter("startNode", START_USER_NODE_ID);
        if (StrUtil.isNotBlank(page.getName())) {
            sql.append(" AND T.NAME_ LIKE #{taskName}");
            query.parameter("taskName", "%" + page.getName() + "%");
        }
        if (StrUtil.isNotBlank(page.getCategory())) {
            sql.append(" AND T.CATEGORY_ = #{category}");
            query.parameter("category", page.getCategory());
        }
        if (StrUtil.isNotBlank(page.getProcessDefinitionKey())) {
            sql.append(" AND EXISTS (SELECT 1 FROM ").append(managementService.getTableName(ProcessDefinition.class))
                    .append(" D WHERE D.ID_ = T.PROC_DEF_ID_ AND D.KEY_ = #{definitionKey})");
            query.parameter("definitionKey", page.getProcessDefinitionKey());
        }
        if (ArrayUtil.isNotEmpty(page.getCreateTime())) {
            sql.append(" AND T.START_TIME_ BETWEEN #{startTime} AND #{endTime}");
            query.parameter("startTime", DateUtils.of(page.getCreateTime()[0]))
                    .parameter("endTime", DateUtils.of(page.getCreateTime()[1]));
        }
        if (page.getStatus() != null) {
            // 审批状态是任务局部整型变量，不能匹配同名流程变量。
            sql.append(" AND EXISTS (SELECT 1 FROM ").append(managementService.getTableName(HistoricVariableInstance.class))
                    .append(" V WHERE V.TASK_ID_ = T.ID_ AND V.NAME_ = #{statusName}")
                    .append(" AND V.VAR_TYPE_ = #{statusType} AND V.LONG_ = #{status})");
            query.parameter("statusName", BpmnVariableConstants.TASK_VARIABLE_STATUS)
                    .parameter("statusType", IntegerType.TYPE_NAME).parameter("status", page.getStatus());
        }
        return sql.toString();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<HistoricTaskInstance> getTaskPage(Long userId, BpmTaskPageReqVO pageVO) {
        HistoricTaskInstanceQuery query = buildHistoryQuery(pageVO).includeTaskLocalVariables();
        return FlowableUtils.queryPage(query, pageVO);
    }

    /**
     * 管理页同时包含在途和已结束的任务，不限定办理人。
     *
     * @param pageVO 任务名称、分类、流程标识和创建时间范围
     * @return 限定当前租户、按结束时间和任务编号倒序的历史查询
     * @since 1.0.0
     */
    private HistoricTaskInstanceQuery buildHistoryQuery(BpmTaskPageReqVO pageVO) {
        HistoricTaskInstanceQuery query = historyService.createHistoricTaskInstanceQuery()
                .taskTenantId(FlowableUtils.getTenantId())
                .orderByHistoricTaskInstanceEndTime().desc().orderByTaskId().desc();
        if (StrUtil.isNotBlank(pageVO.getName())) {
            query.taskNameLike("%" + pageVO.getName() + "%");
        }
        if (StrUtil.isNotBlank(pageVO.getCategory())) {
            query.taskCategory(pageVO.getCategory());
        }
        if (StrUtil.isNotBlank(pageVO.getProcessDefinitionKey())) {
            query.processDefinitionKey(pageVO.getProcessDefinitionKey());
        }
        if (ArrayUtil.isNotEmpty(pageVO.getCreateTime())) {
            // Flowable 使用开区间，向两端各扩一毫秒以包含界面选择的边界。
            query.taskCreatedAfter(new Date(DateUtils.of(pageVO.getCreateTime()[0]).getTime() - 1));
            query.taskCreatedBefore(new Date(DateUtils.of(pageVO.getCreateTime()[1]).getTime() + 1));
        }
        return query;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<Task> getTasksByProcessInstanceIds(List<String> processInstanceIds) {
        if (CollUtil.isEmpty(processInstanceIds)) {
            return Collections.emptyList();
        }
        return taskService.createTaskQuery()
                .taskTenantId(FlowableUtils.getTenantId()).processInstanceIdIn(processInstanceIds).list();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<HistoricTaskInstance> getTaskListByProcessInstanceId(String processInstanceId, Boolean asc) {
        HistoricTaskInstanceQuery query = historyService.createHistoricTaskInstanceQuery().taskTenantId(FlowableUtils.getTenantId())
                .includeTaskLocalVariables()
                .processInstanceId(processInstanceId);
        if (Boolean.TRUE.equals(asc)) {
            query.orderByHistoricTaskInstanceStartTime().asc();
        } else {
            query.orderByHistoricTaskInstanceStartTime().desc();
        }
        return query.list();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Task validateTask(Long userId, String taskId) {
        Task task = validateTaskExists(taskId);
        // 为什么判断 assignee 非空的情况下？
        // 例如说：在审批人为空时，我们会有“自动审批通过”的策略，此时 userId 为 null，允许通过
        if (StrUtil.isNotBlank(task.getAssignee())
                && ObjectUtil.notEqual(userId, NumberUtils.parseLong(task.getAssignee()))) {
            throw exception(TASK_OPERATE_FAIL_ASSIGN_NOT_SELF);
        }
        // 为什么等待中（WAIT），或者 assignee 为空、owner 非空时，不允许操作？
        // 例如说：【加签】等待中（WAIT）的任务（向前加签的父任务、向后加签的子任务），没有 assignee，
        // 需要等待其它任务审批后，才能恢复 assignee 继续审批。此时，任何人都不能直接审批、拒绝它
        // 补充说明：被委派的任务向前加签时，等待人记录在任务变量中，owner 仍是委派人，所以需要按 WAIT 状态判断
        Integer status = (Integer) task.getTaskLocalVariables().get(BpmnVariableConstants.TASK_VARIABLE_STATUS);
        if (BpmTaskStatusEnum.WAIT.getStatus().equals(status)
                || (StrUtil.isBlank(task.getAssignee()) && StrUtil.isNotBlank(task.getOwner()))) {
            throw exception(TASK_OPERATE_FAIL_ASSIGN_NOT_SELF);
        }
        // 为什么审批通过中（APPROVING）时，不允许操作？
        // 例如说：【向后加签】的父任务已经审批通过，需要等待加签出来的子任务审批完成后自动完成。此时，不能重复审批、拒绝、继续加签等
        if (BpmTaskStatusEnum.APPROVING.getStatus().equals(status)) {
            throw exception(TASK_OPERATE_FAIL_APPROVING);
        }
        // 为什么退回修改中（WAIT_REVISION）时，不允许操作？
        // 例如说：节点配置【从当前节点审批】时，退回后任务不跳转，需要等待修改人重新提交后，才能继续审批、退回、委派、加签等
        if (BpmTaskStatusEnum.WAIT_REVISION.getStatus().equals(status)) {
            throw exception(TASK_WAIT_REVISION);
        }
        return task;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Task validateTaskExists(String id) {
        Task task = getTask(id);
        if (task == null) {
            throw exception(TASK_NOT_EXISTS);
        }
        return task;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Task getTask(String id) {
        return taskService.createTaskQuery()
                .taskTenantId(FlowableUtils.getTenantId()).taskId(id).includeTaskLocalVariables().singleResult();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public HistoricTaskInstance getHistoricTask(String id) {
        return historyService.createHistoricTaskInstanceQuery()
                .taskTenantId(FlowableUtils.getTenantId()).taskId(id).includeTaskLocalVariables().singleResult();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<HistoricTaskInstance> getHistoricTasks(Collection<String> taskIds) {
        if (CollUtil.isEmpty(taskIds)) {
            return Collections.emptyList();
        }
        return historyService.createHistoricTaskInstanceQuery()
                .taskTenantId(FlowableUtils.getTenantId()).taskIds(taskIds).includeTaskLocalVariables().list();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<Task> getRunningTaskListByProcessInstanceId(String processInstanceId, Boolean assigned, String defineKey) {
        Assert.notNull(processInstanceId, "processInstanceId 不能为空");
        TaskQuery taskQuery = taskService.createTaskQuery()
                .taskTenantId(FlowableUtils.getTenantId()).processInstanceId(processInstanceId).active()
                .includeTaskLocalVariables();
        if (BooleanUtil.isTrue(assigned)) {
            taskQuery.taskAssigned();
        } else if (BooleanUtil.isFalse(assigned)) {
            taskQuery.taskUnassigned();
        }
        if (StrUtil.isNotEmpty(defineKey)) {
            taskQuery.taskDefinitionKey(defineKey);
        }
        return taskQuery.list();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<UserTask> getUserTaskListByReturn(String id) {
        // 1.1 校验当前任务 task 存在
        Task task = validateTaskExists(id);
        // 1.2 根据流程定义获取流程模型信息
        BpmnModel bpmnModel = modelService.getBpmnModelByDefinitionId(task.getProcessDefinitionId());
        FlowElement source = BpmnModelUtils.getFlowElementById(bpmnModel, task.getTaskDefinitionKey());
        if (source == null) {
            throw exception(TASK_NOT_EXISTS);
        }

        // 2.1 查询该任务的前置任务节点的 key 集合
        List<UserTask> previousUserList = BpmnModelUtils.getPreviousUserTaskList(source, null, null);
        if (CollUtil.isEmpty(previousUserList)) {
            return Collections.emptyList();
        }
        // 2.2 过滤：只有串行可到达的节点，才可以退回。类似非串行、子流程无法退回
        previousUserList.removeIf(userTask -> !BpmnModelUtils.isSequentialReachable(source, userTask, null));

        // 2.3 过滤：只能退回到已经处理过的节点（排除审批未经过的节点）。相关 issue：https://github.com/YunaiV/ruoyi-vue-pro/issues/982
        List<HistoricTaskInstance> finishedTasks = getFinishedTaskListByProcessInstanceIdWithoutCancel(task.getProcessInstanceId());
        Set<String> finishedTaskDefinitionKeys = convertSet(finishedTasks, HistoricTaskInstance::getTaskDefinitionKey);
        previousUserList.removeIf(userTask -> !finishedTaskDefinitionKeys.contains(userTask.getId()));
        return previousUserList;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public <T extends TaskInfo> List<T> getAllChildrenTaskListByParentTaskId(String parentTaskId, List<T> tasks) {
        return new BpmTaskTree<>(tasks).descendantsOf(parentTaskId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<Task> getTaskListByParentTaskId(String parentTaskId) {
        String tableName = managementService.getTableName(TaskEntity.class);
        // taskService.createTaskQuery() 没有 parentId 参数，所以写 sql 查询
        String sql = "select ID_,NAME_,OWNER_,ASSIGNEE_ from " + tableName + " where PARENT_TASK_ID_=#{parentTaskId} AND TENANT_ID_=#{tenantId}";
        return taskService.createNativeTaskQuery().sql(sql).parameter("parentTaskId", parentTaskId)
                .parameter("tenantId", FlowableUtils.getTenantId()).list();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<HistoricActivityInstance> getActivityListByProcessInstanceId(String processInstanceId) {
        return historyService.createHistoricActivityInstanceQuery()
                .activityTenantId(FlowableUtils.getTenantId()).processInstanceId(processInstanceId)
                .orderByHistoricActivityInstanceStartTime().asc().list();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<HistoricActivityInstance> getHistoricActivityListByExecutionId(String executionId) {
        return historyService.createHistoricActivityInstanceQuery()
                .activityTenantId(FlowableUtils.getTenantId()).executionId(executionId).list();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<HistoricTaskInstance> getFinishedTaskListByProcessInstanceIdWithoutCancel(String processInstanceId) {
        return historyService.createHistoricTaskInstanceQuery().taskTenantId(FlowableUtils.getTenantId())
                .finished()
                .includeTaskLocalVariables()
                .processInstanceId(processInstanceId)
                .taskVariableValueNotEquals(BpmnVariableConstants.TASK_VARIABLE_STATUS,
                        BpmTaskStatusEnum.CANCEL.getStatus())
                .orderByHistoricTaskInstanceStartTime().asc().list();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<Attachment> getAttachments(String processInstanceId, Set<String> taskIds, BpmAttachmentTypeEnum attachmentType) {
        // 引擎附件接口没有租户参数，先确认运行中或历史实例属于当前租户。
        if (historyService.createHistoricProcessInstanceQuery().processInstanceTenantId(FlowableUtils.getTenantId())
                .processInstanceId(processInstanceId).count() == 0
                && runtimeService.createProcessInstanceQuery().processInstanceTenantId(FlowableUtils.getTenantId())
                .processInstanceId(processInstanceId).count() == 0) {
            return Collections.emptyList();
        }
        List<Attachment> result = taskService.getProcessInstanceAttachments(processInstanceId);
        if (CollUtil.isNotEmpty(taskIds)) {
            result = filterList(result, attachment -> taskIds.contains(attachment.getTaskId()));
        }
        if (attachmentType != null) {
            result = filterList(result, attachment -> attachmentType.getType().equals(attachment.getType()));
        }
        return result;
    }

    /**
     * 判断指定用户，是否是当前任务的审批人。
     *
     * @param userId 用户编号
     * @param task 任务
     * @return 是否
     * @since 1.0.0
     */
    static boolean isAssignUserTask(Long userId, Task task) {
        Long assignee = NumberUtil.parseLong(task.getAssignee(), null);
        return ObjectUtil.equals(userId, assignee);
    }

    /**
     * 获取【加签】场景下，任务的拥有人：即等待中（WAIT）恢复审批的用户。
     *
     * <p>
     * 1. 被委派的任务向前加签时，等待人记录在 {@link BpmnVariableConstants#TASK_SIGN_WAIT_ASSIGNEE} 任务变量中，
     *    此时 owner 是委派人（仅用于归还），由等待人替代 owner
     * 2. 其它情况，沿用 owner。例如说：先向后加签、再委派的任务，owner 就是实际的加签人
     *
     * @param task 任务，需要包含任务变量
     * @return 用户编号
     * @since 1.0.0
     */
    static String getSignTaskOwner(Task task) {
        String waitAssignee = (String) task.getTaskLocalVariables().get(BpmnVariableConstants.TASK_SIGN_WAIT_ASSIGNEE);
        return StrUtil.isNotBlank(waitAssignee) ? waitAssignee : task.getOwner();
    }

    /**
     * 判断指定用户，是否是当前任务的审批人，或者加签等待中的拥有人。
     *
     * @param userId 用户编号
     * @param task 任务
     * @return 是否
     * @since 1.0.0
     */
    static boolean isSignTaskUser(Long userId, Task task) {
        return isAssignUserTask(userId, task)
                || ObjectUtil.equal(userId, NumberUtil.parseLong(getSignTaskOwner(task), null));
    }

    /**
     * 判断指定用户，是否是当前任务的加签人。
     *
     * @param userId 用户 Id
     * @param task 任务
     * @return 是否
     * @since 1.0.0
     */
    private boolean isAddSignUserTask(Long userId, Task task) {
        return BpmTaskSignTypeEnum.of(task.getScopeType()) != null
                && isSignTaskUser(userId, task);
    }

    /**
     * 判断任务是否退回修改中（WAIT_REVISION）：等待修改人重新提交，审批人暂时不能处理。
     *
     * @param task 任务，需要包含任务变量
     * @return 是否
     * @since 1.0.0
     */
    static boolean isWaitRevisionTask(TaskInfo task) {
        return BpmTaskStatusEnum.WAIT_REVISION.getStatus().equals(FlowableUtils.getTaskStatus(task));
    }

}
