package com.ruoyi.workflow.instance.controller.admin;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.common.util.number.NumberUtils;
import com.ruoyi.framework.security.core.service.SecurityFrameworkService;
import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstanceBpmnModelViewRespVO;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstancePageReqVO;
import com.ruoyi.workflow.instance.model.vo.BpmProcessPrintDataRespVO;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstanceRespVO;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstanceCreateReqVO;
import com.ruoyi.workflow.instance.model.vo.BpmApprovalDetailReqVO;
import com.ruoyi.workflow.instance.model.vo.BpmApprovalDetailRespVO;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstanceCancelReqVO;
import com.ruoyi.workflow.instance.convert.BpmProcessInstanceConvert;
import com.ruoyi.workflow.category.model.entity.BpmCategoryDO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.category.service.BpmCategoryService;
import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateService;
import com.ruoyi.workflow.task.service.BpmTaskQueryService;
import com.ruoyi.system.dept.api.DeptApi;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.ruoyi.common.exception.enums.GlobalErrorCodeConstants.FORBIDDEN;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.common.util.collection.CollectionUtils.*;
import static com.ruoyi.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_INSTANCE_NOT_EXISTS;

/**
 * 管理端流程实例接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 流程实例") // 流程实例，通过流程定义创建的一次“申请”
@RestController("bpmProcessInstanceController")
@RequestMapping("/bpm/process-instance")
@Validated
public class AdminBpmProcessInstanceController {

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
     * 流程任务实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmTaskQueryService taskQueryService;
    /**
     * 流程定义接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessDefinitionService processDefinitionService;
    /**
     * BPM 流程分类服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmCategoryService categoryService;

    /**
     * 安全框架服务。
     *
     * @since 1.0.0
     */
    @Resource
    private SecurityFrameworkService securityFrameworkService;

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
     * 获取我的实例分页列表。
     *
     * @param pageReqVO 管理端流程实例分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/my-page")
    @Operation(summary = "获得我的实例分页列表", description = "在【我的流程】菜单中，进行调用")
    @PreAuthorize("@ss.hasPermission('bpm:process-instance:query')")
    public CommonResult<PageResult<BpmProcessInstanceRespVO>> getProcessInstanceMyPage(
            @Valid BpmProcessInstancePageReqVO pageReqVO) {
        PageResult<HistoricProcessInstance> pageResult = processInstanceQueryService.getProcessInstancePage(
                getLoginUserId(), pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }

        // 拼接返回
        Map<String, List<Task>> taskMap = taskQueryService.getTaskMapByProcessInstanceIds(
                convertList(pageResult.getList(), HistoricProcessInstance::getId));
        Map<String, ProcessDefinition> processDefinitionMap = processDefinitionService.getProcessDefinitionMap(
                convertSet(pageResult.getList(), HistoricProcessInstance::getProcessDefinitionId));
        Map<String, BpmCategoryDO> categoryMap = categoryService.getCategoryMap(
                convertSet(processDefinitionMap.values(), ProcessDefinition::getCategory));
        Map<String, BpmProcessDefinitionInfoDO> processDefinitionInfoMap = processDefinitionService.getProcessDefinitionInfoMap(
                convertSet(pageResult.getList(), HistoricProcessInstance::getProcessDefinitionId));
        Set<Long> userIds = convertSet(pageResult.getList(), processInstance -> NumberUtils.parseLong(processInstance.getStartUserId()));
        userIds.addAll(convertSetByFlatMap(taskMap.values(),
                tasks -> tasks.stream().map(Task::getAssignee).filter(StrUtil::isNotBlank).map(Long::parseLong)));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        Map<Long, DeptRespDTO> deptMap = deptApi.getDeptMap(
                convertSet(userMap.values(), AdminUserRespDTO::getDeptId));
        return success(BpmProcessInstanceConvert.INSTANCE.buildProcessInstancePage(pageResult,
                processDefinitionMap, categoryMap, taskMap, userMap, deptMap, processDefinitionInfoMap));
    }

    /**
     * 获取管理流程实例的分页列表。
     *
     * @param pageReqVO 管理端流程实例分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/manager-page")
    @Operation(summary = "获得管理流程实例的分页列表", description = "在【流程实例】菜单中，进行调用")
    @PreAuthorize("@ss.hasPermission('bpm:process-instance:manager-query')")
    public CommonResult<PageResult<BpmProcessInstanceRespVO>> getProcessInstanceManagerPage(
            @Valid BpmProcessInstancePageReqVO pageReqVO) {
        PageResult<HistoricProcessInstance> pageResult = processInstanceQueryService.getProcessInstancePage(
                null, pageReqVO);
        if (CollUtil.isEmpty(pageResult.getList())) {
            return success(PageResult.empty(pageResult.getTotal()));
        }

        // 拼接返回
        Map<String, List<Task>> taskMap = taskQueryService.getTaskMapByProcessInstanceIds(
                convertList(pageResult.getList(), HistoricProcessInstance::getId));
        Map<String, ProcessDefinition> processDefinitionMap = processDefinitionService.getProcessDefinitionMap(
                convertSet(pageResult.getList(), HistoricProcessInstance::getProcessDefinitionId));
        Map<String, BpmCategoryDO> categoryMap = categoryService.getCategoryMap(
                convertSet(processDefinitionMap.values(), ProcessDefinition::getCategory));
        // 发起人信息
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(pageResult.getList(), processInstance -> NumberUtils.parseLong(processInstance.getStartUserId())));
        Map<Long, DeptRespDTO> deptMap = deptApi.getDeptMap(
                convertSet(userMap.values(), AdminUserRespDTO::getDeptId));
        Map<String, BpmProcessDefinitionInfoDO> processDefinitionInfoMap = processDefinitionService.getProcessDefinitionInfoMap(
                convertSet(pageResult.getList(), HistoricProcessInstance::getProcessDefinitionId));
        return success(BpmProcessInstanceConvert.INSTANCE.buildProcessInstancePage(pageResult,
                processDefinitionMap, categoryMap, taskMap, userMap, deptMap, processDefinitionInfoMap));
    }

    /**
     * 新建流程实例。
     *
     * @param createReqVO 管理端流程实例的创建
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "新建流程实例")
    @PreAuthorize("@ss.hasPermission('bpm:process-instance:query')")
    public CommonResult<String> createProcessInstance(@Valid @RequestBody BpmProcessInstanceCreateReqVO createReqVO) {
        return success(processInstanceUpdateService.createProcessInstance(getLoginUserId(), createReqVO));
    }

    /**
     * 获取指定流程实例。
     *
     * @param id 流程实例的编号
     * @return 指定流程实例
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得指定流程实例", description = "在【流程详细】界面中，进行调用")
    @Parameter(name = "id", description = "流程实例的编号", required = true)
    @PreAuthorize("@ss.hasPermission('bpm:process-instance:query')")
    public CommonResult<BpmProcessInstanceRespVO> getProcessInstance(@RequestParam("id") String id) {
        HistoricProcessInstance processInstance = processInstanceQueryService.getHistoricProcessInstance(id);
        if (processInstance == null) {
            return success(null);
        }

        // 拼接返回
        ProcessDefinition processDefinition = processDefinitionService.getProcessDefinition(
                processInstance.getProcessDefinitionId());
        BpmProcessDefinitionInfoDO processDefinitionInfo = processDefinitionService.getProcessDefinitionInfo(
                processInstance.getProcessDefinitionId());
        AdminUserRespDTO startUser = adminUserApi.getUser(NumberUtils.parseLong(processInstance.getStartUserId()));
        DeptRespDTO dept = null;
        if (startUser != null && startUser.getDeptId() != null) {
            dept = deptApi.getDept(startUser.getDeptId());
        }
        return success(BpmProcessInstanceConvert.INSTANCE.buildProcessInstance(processInstance,
                processDefinition, processDefinitionInfo, startUser, dept));
    }

    /**
     * 用户取消流程实例。
     *
     * @param cancelReqVO 管理端流程实例的取消
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/cancel-by-start-user")
    @Operation(summary = "用户取消流程实例", description = "取消发起的流程")
    @PreAuthorize("@ss.hasPermission('bpm:process-instance:cancel')")
    public CommonResult<Boolean> cancelProcessInstanceByStartUser(
            @Valid @RequestBody BpmProcessInstanceCancelReqVO cancelReqVO) {
        processInstanceUpdateService.cancelProcessInstanceByStartUser(getLoginUserId(), cancelReqVO);
        return success(true);
    }

    /**
     * 管理员取消流程实例。
     *
     * @param cancelReqVO 管理端流程实例的取消
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/cancel-by-admin")
    @Operation(summary = "管理员取消流程实例", description = "管理员撤回流程")
    @PreAuthorize("@ss.hasPermission('bpm:process-instance:cancel-by-admin')")
    public CommonResult<Boolean> cancelProcessInstanceByManager(
            @Valid @RequestBody BpmProcessInstanceCancelReqVO cancelReqVO) {
        processInstanceUpdateService.cancelProcessInstanceByAdmin(getLoginUserId(), cancelReqVO);
        return success(true);
    }

    /**
     * 获取审批详情。
     *
     * @param reqVO 管理端审批详情
     * @return 审批详情
     * @since 1.0.0
     */
    @GetMapping("/get-approval-detail")
    @Operation(summary = "获得审批详情")
    @Parameter(name = "id", description = "流程实例的编号", required = true)
    @PreAuthorize("@ss.hasAnyPermissions('bpm:process-instance:query', 'bpm:task:query')")
    @SuppressWarnings("unchecked")
    public CommonResult<BpmApprovalDetailRespVO> getApprovalDetail(@Valid BpmApprovalDetailReqVO reqVO) {
        validateApprovalDetailReadable(reqVO.getProcessInstanceId(), reqVO.getTaskId());
        if (StrUtil.isNotEmpty(reqVO.getProcessVariablesStr())) {
            reqVO.setProcessVariables(JsonUtils.parseObject(reqVO.getProcessVariablesStr(), Map.class));
        }
        return success(processInstanceQueryService.getApprovalDetail(getLoginUserId(), reqVO));
    }

    /**
     * 获取下一个执行的流程节点。
     *
     * @param reqVO 管理端审批详情
     * @return 管理端审批详情列表
     * @since 1.0.0
     */
    @GetMapping("/get-next-approval-nodes")
    @Operation(summary = "获取下一个执行的流程节点")
    @PreAuthorize("@ss.hasPermission('bpm:process-instance:query')")
    @SuppressWarnings("unchecked")
    public CommonResult<List<BpmApprovalDetailRespVO.ActivityNode>> getNextApprovalNodes(@Valid BpmApprovalDetailReqVO reqVO) {
        if (StrUtil.isNotEmpty(reqVO.getProcessVariablesStr())) {
            reqVO.setProcessVariables(JsonUtils.parseObject(reqVO.getProcessVariablesStr(), Map.class));
        }
        return success(processInstanceQueryService.getNextApprovalNodes(getLoginUserId(), reqVO));
    }

    /**
     * 获取流程实例的 BPMN 模型视图。
     *
     * @param id 流程实例的编号
     * @return 流程实例的 BPMN 模型视图
     * @since 1.0.0
     */
    @GetMapping("/get-bpmn-model-view")
    @Operation(summary = "获取流程实例的 BPMN 模型视图", description = "在【流程详细】界面中，进行调用")
    @Parameter(name = "id", description = "流程实例的编号", required = true)
    @PreAuthorize("@ss.hasAnyPermissions('bpm:process-instance:query', 'bpm:task:query')")
    public CommonResult<BpmProcessInstanceBpmnModelViewRespVO> getProcessInstanceBpmnModelView(
            @RequestParam(value = "id") String id) {
        validateApprovalDetailReadable(id, null);
        return success(processInstanceQueryService.getProcessInstanceBpmnModelView(id));
    }

    /**
     * 校验是否可以读取流程实例的审批详情（包括流程图）
     *
     * <p>
     * 拥有【流程实例查询】权限时，可以读取；否则，仅拥有【任务查询】权限时，只有当前用户是该流程实例的修改人（退回修改中），
     * 才可以读取，用于【待我修改】的修改、重新提交，不放宽其它流程实例的读取
     *
     * @param processInstanceId 流程实例编号
     * @param taskId 任务编号，可以为空
     * @since 1.0.0
     */
    private void validateApprovalDetailReadable(String processInstanceId, String taskId) {
        if (securityFrameworkService.hasPermission("bpm:process-instance:query")) {
            return;
        }
        if (StrUtil.isEmpty(processInstanceId)
                || taskQueryService.getRevisionTask(getLoginUserId(), processInstanceId, taskId) == null) {
            throw exception(FORBIDDEN);
        }
    }

    /**
     * 获取流程实例的打印数据。
     *
     * @param processInstanceId 流程实例编号
     * @return 流程实例的打印数据
     * @since 1.0.0
     */
    @GetMapping("/get-print-data")
    @Operation(summary = "获得流程实例的打印数据")
    @Parameter(name = "id", description = "流程实例的编号", required = true)
    @PreAuthorize("@ss.hasPermission('bpm:process-instance:query')")
    public CommonResult<BpmProcessPrintDataRespVO> getProcessInstancePrintData(
            @RequestParam("processInstanceId") String processInstanceId) {
        HistoricProcessInstance historicProcessInstance = processInstanceQueryService.getHistoricProcessInstance(processInstanceId);
        if (historicProcessInstance == null) {
            throw exception(PROCESS_INSTANCE_NOT_EXISTS);
        }
        AdminUserRespDTO startUser = adminUserApi.getUser(Long.valueOf(historicProcessInstance.getStartUserId()));
        DeptRespDTO dept = deptApi.getDept(startUser.getDeptId());
        List<HistoricTaskInstance> tasks = taskQueryService.getFinishedTaskListByProcessInstanceIdWithoutCancel(processInstanceId);
        // 处理人：优先 assignee；向前加签后被跳过等场景，assignee 为空，使用 owner
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(tasks, item -> NumberUtils.parseLong(StrUtil.blankToDefault(item.getAssignee(), item.getOwner()))));
        return success(BpmProcessInstanceConvert.INSTANCE.buildProcessInstancePrintData(historicProcessInstance,
                processDefinitionService.getProcessDefinitionInfo(historicProcessInstance.getProcessDefinitionId()),
                tasks, userMap,
                new UserSimpleBaseVO().setNickname(startUser.getNickname()).setDeptName(dept.getName())));
    }

}
