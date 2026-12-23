package com.ruoyi.workflow.task.controller.admin;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.number.NumberUtils;
import com.ruoyi.workflow.task.model.vo.BpmTaskSignDeleteReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskDelegateReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskRespVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskRejectReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskResubmitReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskPageReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskTransferReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskReturnReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskApproveReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskSignCreateReqVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskCopyReqVO;
import com.ruoyi.workflow.task.convert.BpmTaskConvert;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.task.model.enums.BpmAttachmentTypeEnum;
import com.ruoyi.workflow.task.model.enums.BpmTaskStatusEnum;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.workflow.form.service.BpmFormService;
import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.workflow.task.service.BpmTaskQueryService;
import com.ruoyi.workflow.task.service.BpmTaskUpdateService;
import com.ruoyi.system.dept.api.DeptApi;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.engine.task.Attachment;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.common.util.collection.CollectionUtils.*;
import static com.ruoyi.framework.web.core.util.WebFrameworkUtils.getLoginUserId;

/**
 * 管理端流程任务实例接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 流程任务实例")
@RestController("bpmTaskController")
@RequestMapping("/bpm/task")
@Validated
public class AdminBpmTaskController {

    /**
     * 流程任务实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmTaskQueryService taskQueryService;
    /**
     * 流程任务实例变更服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmTaskUpdateService taskUpdateService;
    /**
     * 流程实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceQueryService processInstanceQueryService;
    /**
     * 动态表单服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmFormService formService;
    /**
     * 流程定义接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessDefinitionService processDefinitionService;

    /**
     * 后台用户跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserApi adminUserApi;
    /**
     * 部门跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DeptApi deptApi;

    /**
     * 获取 Todo 待办任务分页。
     *
     * @param pageVO 管理端流程任务的分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("todo-page")
    @Operation(summary = "获取 Todo 待办任务分页")
    @PreAuthorize("@ss.hasPermission('bpm:task:query')")
    public CommonResult<PageResult<BpmTaskRespVO>> getTaskTodoPage(@Valid BpmTaskPageReqVO pageVO) {
        PageResult<Task> pageResult = taskQueryService.getTaskTodoPage(getLoginUserId(), pageVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }

        Map<String, ProcessInstance> processInstanceMap = processInstanceQueryService.getProcessInstanceMap(
                convertSet(pageResult.getList(), Task::getProcessInstanceId));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(processInstanceMap.values(), instance -> Long.valueOf(instance.getStartUserId())));
        Map<String, BpmProcessDefinitionInfoDO> processDefinitionInfoMap = processDefinitionService.getProcessDefinitionInfoMap(
                convertSet(pageResult.getList(), Task::getProcessDefinitionId));
        return success(BpmTaskConvert.INSTANCE.buildTodoTaskPage(pageResult, processInstanceMap, userMap, processDefinitionInfoMap));
    }

    /**
     * 获取 Done 已办任务分页。
     *
     * @param pageVO 管理端流程任务的分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("done-page")
    @Operation(summary = "获取 Done 已办任务分页")
    @PreAuthorize("@ss.hasPermission('bpm:task:query')")
    public CommonResult<PageResult<BpmTaskRespVO>> getTaskDonePage(@Valid BpmTaskPageReqVO pageVO) {
        PageResult<HistoricTaskInstance> pageResult = taskQueryService.getTaskDonePage(getLoginUserId(), pageVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }

        Map<String, HistoricProcessInstance> processInstanceMap = processInstanceQueryService.getHistoricProcessInstanceMap(
                convertSet(pageResult.getList(), HistoricTaskInstance::getProcessInstanceId));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(processInstanceMap.values(), instance -> Long.valueOf(instance.getStartUserId())));
        Map<String, BpmProcessDefinitionInfoDO> processDefinitionInfoMap = processDefinitionService.getProcessDefinitionInfoMap(
                convertSet(pageResult.getList(), HistoricTaskInstance::getProcessDefinitionId));
        Map<String, List<Attachment>> taskAttachmentMap = getTaskAttachmentMap(pageResult.getList());
        return success(BpmTaskConvert.INSTANCE.buildTaskPage(pageResult, processInstanceMap, userMap, null,
                processDefinitionInfoMap, taskAttachmentMap));
    }

    /**
     * 获取全部任务的分页。
     *
     * @param pageVO 管理端流程任务的分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("manager-page")
    @Operation(summary = "获取全部任务的分页", description = "用于【流程任务】菜单")
    @PreAuthorize("@ss.hasPermission('bpm:task:manager-query')")
    public CommonResult<PageResult<BpmTaskRespVO>> getTaskManagerPage(@Valid BpmTaskPageReqVO pageVO) {
        PageResult<HistoricTaskInstance> pageResult = taskQueryService.getTaskPage(getLoginUserId(), pageVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }

        Map<String, HistoricProcessInstance> processInstanceMap = processInstanceQueryService.getHistoricProcessInstanceMap(
                convertSet(pageResult.getList(), HistoricTaskInstance::getProcessInstanceId));
        // 获得 User 和 Dept Map
        Set<Long> userIds = convertSet(processInstanceMap.values(), instance -> Long.valueOf(instance.getStartUserId()));
        userIds.addAll(convertSet(pageResult.getList(), task -> NumberUtils.parseLong(task.getAssignee())));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        Map<Long, DeptRespDTO> deptMap = deptApi.getDeptMap(
                convertSet(userMap.values(), AdminUserRespDTO::getDeptId));
        Map<String, BpmProcessDefinitionInfoDO> processDefinitionInfoMap = processDefinitionService.getProcessDefinitionInfoMap(
                convertSet(pageResult.getList(), HistoricTaskInstance::getProcessDefinitionId));
        Map<String, List<Attachment>> taskAttachmentMap = getTaskAttachmentMap(pageResult.getList());
        return success(BpmTaskConvert.INSTANCE.buildTaskPage(pageResult, processInstanceMap, userMap, deptMap,
                processDefinitionInfoMap, taskAttachmentMap));
    }

    /**
     * 获取指定流程实例的任务列表。
     *
     * @param processInstanceId 流程实例的编号
     * @return 管理端流程任务列表
     * @since 1.0.0
     */
    @GetMapping("/list-by-process-instance-id")
    @Operation(summary = "获得指定流程实例的任务列表", description = "包括完成的、未完成的")
    @Parameter(name = "processInstanceId", description = "流程实例的编号", required = true)
    @PreAuthorize("@ss.hasPermission('bpm:task:query')")
    public CommonResult<List<BpmTaskRespVO>> getTaskListByProcessInstanceId(
            @RequestParam("processInstanceId") String processInstanceId) {
        List<HistoricTaskInstance> taskList = taskQueryService.getTaskListByProcessInstanceId(processInstanceId, true);
        if (CollUtil.isEmpty(taskList)) {
            return success(Collections.emptyList());
        }

        Set<Long> userIds = convertSetByFlatMap(taskList, task ->
                Stream.of(NumberUtils.parseLong(task.getAssignee()), NumberUtils.parseLong(task.getOwner())));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        Map<Long, DeptRespDTO> deptMap = deptApi.getDeptMap(
                convertSet(userMap.values(), AdminUserRespDTO::getDeptId));
        // 获得 Form Map
        Map<Long, BpmFormDO> formMap = formService.getFormMap(
                convertSet(taskList, task -> NumberUtils.parseLong(task.getFormKey())));
        Map<String, List<Attachment>> taskAttachmentMap = getTaskAttachmentMap(taskList);
        return success(BpmTaskConvert.INSTANCE.buildTaskListByProcessInstanceId(taskList,
                formMap, userMap, deptMap, taskAttachmentMap));
    }

    /**
     * 通过任务。
     *
     * @param reqVO 管理端通过流程任务的
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/approve")
    @Operation(summary = "通过任务")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> approveTask(@Valid @RequestBody BpmTaskApproveReqVO reqVO) {
        taskUpdateService.approveTask(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 不通过任务。
     *
     * @param reqVO 管理端不通过流程任务的
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/reject")
    @Operation(summary = "不通过任务")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> rejectTask(@Valid @RequestBody BpmTaskRejectReqVO reqVO) {
        taskUpdateService.rejectTask(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 获取所有可退回的节点。
     *
     * @param id 流程任务编号
     * @return 管理端流程任务列表
     * @since 1.0.0
     */
    @GetMapping("/list-by-return")
    @Operation(summary = "获取所有可退回的节点", description = "用于【流程详情】的【退回】按钮")
    @Parameter(name = "id", description = "当前任务ID", required = true)
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<List<BpmTaskRespVO>> getTaskListByReturn(@RequestParam("id") String id) {
        List<UserTask> userTaskList = taskQueryService.getUserTaskListByReturn(id);
        return success(convertList(userTaskList, userTask -> // 只返回 id 和 name
                new BpmTaskRespVO().setName(userTask.getName()).setTaskDefinitionKey(userTask.getId())));
    }

    /**
     * 退回任务。
     *
     * @param reqVO 管理端退回流程任务的
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/return")
    @Operation(summary = "退回任务", description = "用于【流程详情】的【退回】按钮")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> returnTask(@Valid @RequestBody BpmTaskReturnReqVO reqVO) {
        taskUpdateService.returnTask(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 获取退回修改中的任务分页。
     *
     * @param pageVO 管理端流程任务的分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("revision-page")
    @Operation(summary = "获取退回修改中的任务分页", description = "用于【待办任务】的【待我修改】，当前用户是修改人")
    @PreAuthorize("@ss.hasPermission('bpm:task:query')")
    public CommonResult<PageResult<BpmTaskRespVO>> getRevisionTaskPage(@Valid BpmTaskPageReqVO pageVO) {
        PageResult<Task> pageResult = taskQueryService.getRevisionTaskPage(getLoginUserId(), pageVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }

        Map<String, ProcessInstance> processInstanceMap = processInstanceQueryService.getProcessInstanceMap(
                convertSet(pageResult.getList(), Task::getProcessInstanceId));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(processInstanceMap.values(), instance -> Long.valueOf(instance.getStartUserId())));
        Map<String, BpmProcessDefinitionInfoDO> processDefinitionInfoMap = processDefinitionService.getProcessDefinitionInfoMap(
                convertSet(pageResult.getList(), Task::getProcessDefinitionId));
        PageResult<BpmTaskRespVO> result = BpmTaskConvert.INSTANCE.buildTodoTaskPage(
                pageResult, processInstanceMap, userMap, processDefinitionInfoMap);
        // 补充退回意见
        Map<String, Task> taskMap = convertMap(pageResult.getList(), Task::getId);
        result.getList().forEach(task -> task.setStatus(BpmTaskStatusEnum.WAIT_REVISION.getStatus())
                .setReason(FlowableUtils.getTaskReason(taskMap.get(task.getId()))));
        return success(result);
    }

    /**
     * 退回修改后重新提交。
     *
     * @param reqVO 管理端退回修改后重新提交流程任务的
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/resubmit")
    @Operation(summary = "退回修改后重新提交", description = "用于【流程详情】的【重新提交】按钮，当前用户是修改人")
    // 两个入口：【待我修改】（任务权限）、【我的流程】（流程实例查询权限）；是否为当前修改人、批次，由 Service 校验
    @PreAuthorize("@ss.hasAnyPermissions('bpm:task:update', 'bpm:process-instance:query')")
    public CommonResult<Boolean> resubmit(@Valid @RequestBody BpmTaskResubmitReqVO reqVO) {
        taskUpdateService.resubmitTask(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 委派任务。
     *
     * @param reqVO 管理端委派流程任务的
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/delegate")
    @Operation(summary = "委派任务", description = "用于【流程详情】的【委派】按钮")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> delegateTask(@Valid @RequestBody BpmTaskDelegateReqVO reqVO) {
        taskUpdateService.delegateTask(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 转派任务。
     *
     * @param reqVO 管理端流程任务的转办
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/transfer")
    @Operation(summary = "转派任务", description = "用于【流程详情】的【转派】按钮")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> transferTask(@Valid @RequestBody BpmTaskTransferReqVO reqVO) {
        taskUpdateService.transferTask(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 加签。
     *
     * @param reqVO 管理端加签任务的创建（加签）
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/create-sign")
    @Operation(summary = "加签", description = "before 前加签，after 后加签")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> createSignTask(@Valid @RequestBody BpmTaskSignCreateReqVO reqVO) {
        taskUpdateService.createSignTask(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 减签。
     *
     * @param reqVO 管理端加签任务的删除（减签）
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete-sign")
    @Operation(summary = "减签")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> deleteSignTask(@Valid @RequestBody BpmTaskSignDeleteReqVO reqVO) {
        taskUpdateService.deleteSignTask(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 抄送任务。
     *
     * @param reqVO 管理端抄送流程任务的
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/copy")
    @Operation(summary = "抄送任务")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> copyTask(@Valid @RequestBody BpmTaskCopyReqVO reqVO) {
        taskUpdateService.copyTask(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 撤回任务。
     *
     * @param taskId 任务编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/withdraw")
    @Operation(summary = "撤回任务")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> withdrawTask(@RequestParam("taskId") String taskId) {
        taskUpdateService.withdrawTask(getLoginUserId(), taskId);
        return success(true);
    }

    /**
     * 获取指定父级任务的子任务列表。
     *
     * @param parentTaskId 父级任务编号
     * @return 管理端流程任务列表
     * @since 1.0.0
     */
    @GetMapping("/list-by-parent-task-id")
    @Operation(summary = "获得指定父级任务的子任务列表") // 目前用于，减签的时候，获得子任务列表
    @Parameter(name = "parentTaskId", description = "父级任务编号", required = true)
    @PreAuthorize("@ss.hasPermission('bpm:task:query')")
    public CommonResult<List<BpmTaskRespVO>> getTaskListByParentTaskId(@RequestParam("parentTaskId") String parentTaskId) {
        List<Task> taskList = taskQueryService.getTaskListByParentTaskId(parentTaskId);
        if (CollUtil.isEmpty(taskList)) {
            return success(Collections.emptyList());
        }
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(convertSetByFlatMap(taskList,
                user -> Stream.of(NumberUtils.parseLong(user.getAssignee()), NumberUtils.parseLong(user.getOwner()))));
        Map<Long, DeptRespDTO> deptMap = deptApi.getDeptMap(
                convertSet(userMap.values(), AdminUserRespDTO::getDeptId));
        return success(BpmTaskConvert.INSTANCE.buildTaskListByParentTaskId(taskList, userMap, deptMap));
    }

    /**
     * 获取任务附件 Map。
     *
     * @param taskList 历史任务列表
     * @return 任务附件 Map，key 为任务编号
     * @since 1.0.0
     */
    private Map<String, List<Attachment>> getTaskAttachmentMap(List<HistoricTaskInstance> taskList) {
        // 1.1 获得流程实例的任务 Map
        Map<String, List<HistoricTaskInstance>> processTaskMap = convertMultiMap(taskList,
                HistoricTaskInstance::getProcessInstanceId);
        // 1.2 获得任务附件列表
        List<Attachment> attachments = new ArrayList<>();
        processTaskMap.forEach((processInstanceId, tasks) -> attachments.addAll(taskQueryService.getAttachments(
                processInstanceId, convertSet(tasks, HistoricTaskInstance::getId), BpmAttachmentTypeEnum.TASK_ATTACHMENT)));
        // 2. 返回 Map
        return convertMultiMap(attachments, Attachment::getTaskId);
    }

}
