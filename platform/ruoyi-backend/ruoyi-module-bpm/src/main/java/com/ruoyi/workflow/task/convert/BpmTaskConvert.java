package com.ruoyi.workflow.task.convert;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.common.util.number.NumberUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskRespVO;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.task.model.enums.BpmTaskStatusEnum;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.workflow.message.model.dto.BpmMessageSendWhenTaskCreatedReqDTO;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.engine.task.Attachment;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.task.service.impl.persistence.entity.TaskEntityImpl;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.common.util.collection.MapUtils.findAndThen;

/**
 * Bpm 任务对象转换器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmTaskConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    BpmTaskConvert INSTANCE = Mappers.getMapper(BpmTaskConvert.class);

    /**
     * 组装待办任务分页结果。
     *
     * @param pageResult 分页查询结果
     * @param processInstanceMap 流程实例映射表
     * @param userMap 用户映射表
     * @param processDefinitionInfoMap 流程定义信息映射表
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<BpmTaskRespVO> buildTodoTaskPage(PageResult<Task> pageResult,
                                                        Map<String, ProcessInstance> processInstanceMap,
                                                        Map<Long, AdminUserRespDTO> userMap,
                                                        Map<String, BpmProcessDefinitionInfoDO> processDefinitionInfoMap) {
        FlowableUtils.SummaryBuilder summaries = new FlowableUtils.SummaryBuilder();
        return BeanUtils.toBean(pageResult, BpmTaskRespVO.class, taskVO -> {
            ProcessInstance processInstance = processInstanceMap.get(taskVO.getProcessInstanceId());
            if (processInstance == null) {
                return;
            }
            taskVO.setProcessInstance(BeanUtils.toBean(processInstance, BpmTaskRespVO.ProcessInstance.class));
            AdminUserRespDTO startUser = userMap.get(NumberUtils.parseLong(processInstance.getStartUserId()));
            taskVO.getProcessInstance().setStartUser(BeanUtils.toBean(startUser, UserSimpleBaseVO.class));
            taskVO.getProcessInstance().setCreateTime(DateUtils.of(processInstance.getStartTime()));
            // 摘要
            taskVO.getProcessInstance().setSummary(summaries.build(processDefinitionInfoMap.get(processInstance.getProcessDefinitionId()),
                    processInstance.getProcessVariables()));
        });
    }

    /**
     * 构建任务分页。
     *
     * @param pageResult 分页查询结果
     * @param processInstanceMap 流程实例映射表
     * @param userMap 用户映射表
     * @param deptMap 部门映射表
     * @param processDefinitionInfoMap 流程定义信息映射表
     * @param taskAttachmentMap 按键组织的映射数据
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<BpmTaskRespVO> buildTaskPage(PageResult<HistoricTaskInstance> pageResult,
                                                    Map<String, HistoricProcessInstance> processInstanceMap,
                                                    Map<Long, AdminUserRespDTO> userMap,
                                                    Map<Long, DeptRespDTO> deptMap,
                                                    Map<String, BpmProcessDefinitionInfoDO> processDefinitionInfoMap,
                                                    Map<String, List<Attachment>> taskAttachmentMap) {
        FlowableUtils.SummaryBuilder summaries = new FlowableUtils.SummaryBuilder();
        List<BpmTaskRespVO> taskVOList = CollectionUtils.convertList(pageResult.getList(), task -> {
            BpmTaskRespVO taskVO = BeanUtils.toBean(task, BpmTaskRespVO.class);
            taskVO.setStatus(FlowableUtils.getTaskStatus(task)).setReason(FlowableUtils.getTaskReason(task));
            buildTaskEvidence(taskVO, task, taskAttachmentMap);
            // 用户信息
            AdminUserRespDTO assignUser = userMap.get(NumberUtils.parseLong(task.getAssignee()));
            if (assignUser != null) {
                taskVO.setAssigneeUser(BeanUtils.toBean(assignUser, UserSimpleBaseVO.class));
                findAndThen(deptMap, assignUser.getDeptId(), dept -> taskVO.getAssigneeUser().setDeptName(dept.getName()));
            }
            // 流程实例
            HistoricProcessInstance processInstance = processInstanceMap.get(taskVO.getProcessInstanceId());
            if (processInstance != null) {
                AdminUserRespDTO startUser = userMap.get(NumberUtils.parseLong(processInstance.getStartUserId()));
                taskVO.setProcessInstance(BeanUtils.toBean(processInstance, BpmTaskRespVO.ProcessInstance.class));
                taskVO.getProcessInstance().setStartUser(BeanUtils.toBean(startUser, UserSimpleBaseVO.class))
                        .setCreateTime(DateUtils.of(processInstance.getStartTime()));
                // 摘要
                taskVO.getProcessInstance().setSummary(summaries.build(processDefinitionInfoMap.get(processInstance.getProcessDefinitionId()),
                        processInstance.getProcessVariables()));
            }
            return taskVO;
        });
        return new PageResult<>(taskVOList, pageResult.getTotal());
    }

    /**
     * 按流程实例编号组装任务列表。
     *
     * @param taskList 任务列表
     * @param formMap 表单映射表
     * @param userMap 用户映射表
     * @param deptMap 部门映射表
     * @param taskAttachmentMap 按键组织的映射数据
     * @return 管理端流程任务列表
     * @since 1.0.0
     */
    default List<BpmTaskRespVO> buildTaskListByProcessInstanceId(List<HistoricTaskInstance> taskList,
                                                                 Map<Long, BpmFormDO> formMap,
                                                                 Map<Long, AdminUserRespDTO> userMap,
                                                                 Map<Long, DeptRespDTO> deptMap,
                                                                 Map<String, List<Attachment>> taskAttachmentMap) {
        return CollectionUtils.convertList(taskList, task -> {
            // 特殊：已取消的任务，不返回
            BpmTaskRespVO taskVO = BeanUtils.toBean(task, BpmTaskRespVO.class);
            Integer taskStatus = FlowableUtils.getTaskStatus(task);
            if (BpmTaskStatusEnum.isCancelStatus(taskStatus)) {
                return null;
            }
            taskVO.setStatus(taskStatus).setReason(FlowableUtils.getTaskReason(task));
            buildTaskEvidence(taskVO, task, taskAttachmentMap);
            // 表单信息
            BpmFormDO form = MapUtil.get(formMap, NumberUtils.parseLong(task.getFormKey()), BpmFormDO.class);
            if (form != null) {
                taskVO.setFormId(form.getFormId()).setFormName(form.getName()).setFormConf(form.getConf())
                        .setFormFields(form.getFields()).setFormVariables(FlowableUtils.getTaskFormVariable(task));
            }
            // 用户信息
            buildTaskAssignee(taskVO, task.getAssignee(), userMap, deptMap);
            buildTaskOwner(taskVO, task.getOwner(), userMap, deptMap);
            return taskVO;
        });
    }

    /**
     * 按父任务编号组装子任务列表。
     *
     * @param taskList 任务列表
     * @param userMap 用户映射表
     * @param deptMap 部门映射表
     * @return 管理端流程任务列表
     * @since 1.0.0
     */
    default List<BpmTaskRespVO> buildTaskListByParentTaskId(List<Task> taskList,
                                                            Map<Long, AdminUserRespDTO> userMap,
                                                            Map<Long, DeptRespDTO> deptMap) {
        return convertList(taskList, task -> BeanUtils.toBean(task, BpmTaskRespVO.class, taskVO -> {
            AdminUserRespDTO assignUser = userMap.get(NumberUtils.parseLong(task.getAssignee()));
            if (assignUser != null) {
                taskVO.setAssigneeUser(BeanUtils.toBean(assignUser, UserSimpleBaseVO.class));
                DeptRespDTO dept = deptMap.get(assignUser.getDeptId());
                if (dept != null) {
                    taskVO.getAssigneeUser().setDeptName(dept.getName());
                }
            }
            AdminUserRespDTO ownerUser = userMap.get(NumberUtils.parseLong(task.getOwner()));
            if (ownerUser != null) {
                taskVO.setOwnerUser(BeanUtils.toBean(ownerUser, UserSimpleBaseVO.class));
                findAndThen(deptMap, ownerUser.getDeptId(), dept -> taskVO.getOwnerUser().setDeptName(dept.getName()));
            }
        }));
    }

    /**
     * 组装待办任务信息。
     *
     * @param todoTask 流程任务
     * @param childrenTasks 子节点任务
     * @param buttonsSetting 按键组织的映射数据
     * @param form BPM 工作流的表单定义
     * @return 管理端流程任务
     * @since 1.0.0
     */
    default BpmTaskRespVO buildTodoTask(Task todoTask, List<Task> childrenTasks,
                                        Map<Integer, BpmTaskRespVO.OperationButtonSetting> buttonsSetting,
                                        BpmFormDO form) {
        BpmTaskRespVO bpmTaskRespVO = BeanUtils.toBean(todoTask, BpmTaskRespVO.class)
                .setStatus(FlowableUtils.getTaskStatus(todoTask)).setReason(FlowableUtils.getTaskReason(todoTask))
                .setButtonsSetting(buttonsSetting)
                .setChildren(convertList(childrenTasks, childTask -> BeanUtils.toBean(childTask, BpmTaskRespVO.class)
                        .setStatus(FlowableUtils.getTaskStatus(childTask))));
        if (form != null) {
            bpmTaskRespVO.setFormId(form.getFormId()).setFormName(form.getName())
                    .setFormConf(form.getConf()).setFormFields(form.getFields());
        }
        return bpmTaskRespVO;
    }

    /**
     * 转换源对象并映射目标字段。
     *
     * @param processInstance 流程实例
     * @param startUser 后台用户 Response DTO
     * @param task 任务信息
     * @return BPM 发送任务被分配 Request DTO
     * @since 1.0.0
     */
    default BpmMessageSendWhenTaskCreatedReqDTO convert(ProcessInstance processInstance, AdminUserRespDTO startUser,
                                                        Task task) {
        BpmMessageSendWhenTaskCreatedReqDTO reqDTO = new BpmMessageSendWhenTaskCreatedReqDTO();
        reqDTO.setProcessInstanceId(processInstance.getProcessInstanceId())
                .setProcessInstanceName(processInstance.getName()).setStartUserId(startUser.getId())
                .setStartUserNickname(startUser.getNickname()).setTaskId(task.getId()).setTaskName(task.getName())
                .setAssigneeUserId(NumberUtils.parseLong(task.getAssignee()));
        return reqDTO;
    }

    /**
     * 构建任务所有者。
     *
     * @param task 管理端流程任务
     * @param taskOwner 任务所有者
     * @param userMap 用户映射表
     * @param deptMap 部门映射表
     * @since 1.0.0
     */
    default void buildTaskOwner(BpmTaskRespVO task, String taskOwner,
                                Map<Long, AdminUserRespDTO> userMap,
                                Map<Long, DeptRespDTO> deptMap) {
        AdminUserRespDTO ownerUser = userMap.get(NumberUtils.parseLong(taskOwner));
        if (ownerUser != null) {
            task.setOwnerUser(BeanUtils.toBean(ownerUser, UserSimpleBaseVO.class));
            findAndThen(deptMap, ownerUser.getDeptId(), dept -> task.getOwnerUser().setDeptName(dept.getName()));
        }
    }

    /**
     * 构建任务子节点。
     *
     * @param task 管理端流程任务
     * @param childrenTaskMap 子节点任务映射表
     * @param userMap 用户映射表
     * @param deptMap 部门映射表
     * @since 1.0.0
     */
    default void buildTaskChildren(BpmTaskRespVO task, Map<String, List<Task>> childrenTaskMap,
                                   Map<Long, AdminUserRespDTO> userMap, Map<Long, DeptRespDTO> deptMap) {
        List<Task> childTasks = childrenTaskMap.get(task.getId());
        if (CollUtil.isNotEmpty(childTasks)) {
            task.setChildren(
                    convertList(childTasks, childTask -> {
                        BpmTaskRespVO childTaskVO = BeanUtils.toBean(childTask, BpmTaskRespVO.class);
                        childTaskVO.setStatus(FlowableUtils.getTaskStatus(childTask));
                        buildTaskOwner(childTaskVO, childTask.getOwner(), userMap, deptMap);
                        buildTaskAssignee(childTaskVO, childTask.getAssignee(), userMap, deptMap);
                        return childTaskVO;
                    })
            );
        }
    }

    /**
     * 构建任务办理人。
     *
     * @param task 管理端流程任务
     * @param taskAssignee 任务办理人
     * @param userMap 用户映射表
     * @param deptMap 部门映射表
     * @since 1.0.0
     */
    default void buildTaskAssignee(BpmTaskRespVO task, String taskAssignee,
                                   Map<Long, AdminUserRespDTO> userMap,
                                   Map<Long, DeptRespDTO> deptMap) {
        AdminUserRespDTO assignUser = userMap.get(NumberUtils.parseLong(taskAssignee));
        if (assignUser != null) {
            task.setAssigneeUser(BeanUtils.toBean(assignUser, UserSimpleBaseVO.class));
            findAndThen(deptMap, assignUser.getDeptId(), dept -> task.getAssigneeUser().setDeptName(dept.getName()));
        }
    }

    /**
     * 构建任务审批证据。
     *
     * @param taskVO 任务 VO
     * @param task 历史任务
     * @param taskAttachmentMap 任务附件 Map
     * @since 1.0.0
     */
    default void buildTaskEvidence(BpmTaskRespVO taskVO, HistoricTaskInstance task,
                                   Map<String, List<Attachment>> taskAttachmentMap) {
        taskVO.setSignPicUrl(FlowableUtils.getTaskSignPicUrl(task));
        taskVO.setAttachments(convertList(
                taskAttachmentMap != null ? taskAttachmentMap.get(task.getId()) : null, Attachment::getUrl));
    }

    /**
     * 将父任务的属性，拷贝到子任务（加签任务）
     *
     * <p>
     * 为什么不使用 mapstruct 映射？因为 TaskEntityImpl 还有很多其他属性，这里我们只设置我们需要的。
     * 使用 mapstruct 会将里面嵌套的各个属性值都设置进去，会出现意想不到的问题。
     *
     * @param parentTask 父任务
     * @param childTask 加签任务
     * @since 1.0.0
     */
    default void copyTo(TaskEntityImpl parentTask, TaskEntityImpl childTask) {
        childTask.setName(parentTask.getName());
        childTask.setDescription(parentTask.getDescription());
        childTask.setCategory(parentTask.getCategory());
        childTask.setParentTaskId(parentTask.getId());
        childTask.setProcessDefinitionId(parentTask.getProcessDefinitionId());
        childTask.setProcessInstanceId(parentTask.getProcessInstanceId());
        childTask.setTaskDefinitionKey(parentTask.getTaskDefinitionKey());
        childTask.setTaskDefinitionId(parentTask.getTaskDefinitionId());
        childTask.setPriority(parentTask.getPriority());
        childTask.setCreateTime(new Date());
        childTask.setTenantId(parentTask.getTenantId());
    }

}
