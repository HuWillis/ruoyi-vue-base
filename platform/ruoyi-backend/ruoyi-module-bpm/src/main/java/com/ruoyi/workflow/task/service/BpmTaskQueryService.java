package com.ruoyi.workflow.task.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.workflow.task.model.vo.BpmTaskRespVO;
import com.ruoyi.workflow.task.model.vo.BpmTaskPageReqVO;
import com.ruoyi.workflow.task.model.enums.BpmAttachmentTypeEnum;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.task.Attachment;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskInfo;
import org.flowable.task.api.history.HistoricTaskInstance;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 流程任务实例查询服务。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmTaskQueryService {

    // ========== Query 查询相关方法 ==========

    /**
     * 获取待办的流程任务分页。流程变量由调用方按本页实例编号批量查询。
     *
     * @param userId 用户编号
     * @param pageReqVO 分页请求
     * @return 流程任务分页
     * @since 1.0.0
     */
    PageResult<Task> getTaskTodoPage(Long userId, BpmTaskPageReqVO pageReqVO);

    /**
     * 在当前租户的指定实例内优先选中可办理的目标任务。未指定或目标已不可办理时，按创建时间和任务编号取第一条可办理任务，跳过待修改节点。
     *
     * @param userId 当前办理人编号，包含允许其处理的加签任务
     * @param taskId 期望选中的任务编号，可为空
     * @param processInstanceId 流程实例编号，空白时不跨实例查找
     * @return 任务、下级加签任务和表单信息。实例编号缺失或无可办理任务时返回 null
     * @since 1.0.0
     */
    BpmTaskRespVO getTodoTask(Long userId, String taskId, String processInstanceId);

    /**
     * 分页查询当前租户中本人已完成的任务，统计和分页均排除发起节点。
     *
     * @param userId 当前办理人编号
     * @param pageReqVO 任务名称、分类、流程标识、审批状态和含首尾的创建时间范围
     * @return 按结束时间和任务编号倒序的任务及局部变量，页码越界时列表为空并保留总数
     * @since 1.0.0
     */
    PageResult<HistoricTaskInstance> getTaskDonePage(Long userId, BpmTaskPageReqVO pageReqVO);

    /**
     * 获取全部的流程任务分页。
     *
     * @param userId 用户编号
     * @param pageReqVO 分页请求
     * @return 流程任务分页
     * @since 1.0.0
     */
    PageResult<HistoricTaskInstance> getTaskPage(Long userId, BpmTaskPageReqVO pageReqVO);

    /**
     * 获取流程任务 Map。
     *
     * @param processInstanceIds 流程实例的编号数组
     * @return 流程任务 Map
     * @since 1.0.0
     */
    default Map<String, List<Task>> getTaskMapByProcessInstanceIds(List<String> processInstanceIds) {
        return CollectionUtils.convertMultiMap(getTasksByProcessInstanceIds(processInstanceIds),
                Task::getProcessInstanceId);
    }

    /**
     * 获取流程任务列表。
     *
     * @param processInstanceIds 流程实例的编号数组
     * @return 流程任务列表
     * @since 1.0.0
     */
    List<Task> getTasksByProcessInstanceIds(List<String> processInstanceIds);

    /**
     * 获取指定流程实例的流程任务列表，包括所有状态的。
     *
     * @param processInstanceId 流程实例的编号
     * @param asc 是否升序
     * @return 流程任务列表
     * @since 1.0.0
     */
    List<HistoricTaskInstance> getTaskListByProcessInstanceId(String processInstanceId, Boolean asc);

    /**
     * 校验任务是否存在，并且是否是分配给自己的任务。
     *
     * @param userId 用户 id
     * @param taskId 任务编号
     * @return 流程任务
     * @since 1.0.0
     */
    Task validateTask(Long userId, String taskId);

    /**
     * 校验任务是否存在。
     *
     * @param id 任务编号
     * @return 任务
     * @since 1.0.0
     */
    Task validateTaskExists(String id);

    /**
     * 获取任务。
     *
     * @param id 任务编号
     * @return 任务
     * @since 1.0.0
     */
    Task getTask(String id);

    /**
     * 获取历史任务。
     *
     * @param id 任务编号
     * @return 历史任务
     * @since 1.0.0
     */
    HistoricTaskInstance getHistoricTask(String id);

    /**
     * 获取历史任务列表。
     *
     * @param taskIds 任务编号集合
     * @return 历史任务列表
     * @since 1.0.0
     */
    List<HistoricTaskInstance> getHistoricTasks(Collection<String> taskIds);

    /**
     * 获取历史任务 Map。
     *
     * @param taskIds 任务编号集合
     * @return 历史任务 Map
     * @since 1.0.0
     */
    default Map<String, HistoricTaskInstance> getHistoricTaskMap(Collection<String> taskIds) {
        return CollectionUtils.convertMap(getHistoricTasks(taskIds), HistoricTaskInstance::getId);
    }

    /**
     * 根据条件查询正在进行中的任务。
     *
     * @param processInstanceId 流程实例编号，不允许为空
     * @param assigned 是否分配了审批人，允许空
     * @param taskDefineKey 任务定义 Key，允许空
     * @return 流程任务列表
     * @since 1.0.0
     */
    List<Task> getRunningTaskListByProcessInstanceId(String processInstanceId,
                                                     Boolean assigned,
                                                     String taskDefineKey);

    /**
     * 获取当前任务的可退回的 UserTask 集合。
     *
     * @param id 当前的任务 ID
     * @return 可以退回的节点列表
     * @since 1.0.0
     */
    List<UserTask> getUserTaskListByReturn(String id);

    /**
     * 获取指定任务的子任务列表（多层）
     *
     * @param <T> 数据类型
     * @param parentTaskId 父任务 ID
     * @param tasks 任务列表
     * @return 子任务列表
     * @since 1.0.0
     */
    <T extends TaskInfo> List<T> getAllChildrenTaskListByParentTaskId(String parentTaskId, List<T> tasks);

    /**
     * 获取指定任务的子任务列表。
     *
     * @param parentTaskId 父任务ID
     * @return 子任务列表
     * @since 1.0.0
     */
    List<Task> getTaskListByParentTaskId(String parentTaskId);

    /**
     * 获取指定流程实例的活动实例列表。
     *
     * @param processInstanceId 流程实例的编号
     * @return 活动实例列表
     * @since 1.0.0
     */
    List<HistoricActivityInstance> getActivityListByProcessInstanceId(String processInstanceId);

    /**
     * 获取执行编号对应的活动实例。
     *
     * @param executionId 执行编号
     * @return 活动实例
     * @since 1.0.0
     */
    List<HistoricActivityInstance> getHistoricActivityListByExecutionId(String executionId);

    /**
     * 获取指定流程实例的已完成的流程任务列表，不包含取消状态。
     *
     * @param processInstanceId 流程实例的编号
     * @return 流程任务列表
     * @since 1.0.0
     */
    List<HistoricTaskInstance> getFinishedTaskListByProcessInstanceIdWithoutCancel(String processInstanceId);


    /**
     * 根据条件获取附件。
     *
     * @param processInstanceId 流程 id
     * @param taskIds 任务 id 集合
     * @param attachmentType 附件类型
     * @return 附件集合
     * @since 1.0.0
     */
    List<Attachment> getAttachments(String processInstanceId, Set<String> taskIds, BpmAttachmentTypeEnum attachmentType);

    /**
     * 获取指定用户的退回修改中（WAIT_REVISION）的任务。
     *
     * @param userId 用户编号，即修改人
     * @param processInstanceId 流程实例编号；为空时，不限制流程实例
     * @param taskId 任务编号；为空时，返回该流程实例中，该用户首个待修改的任务
     * @return 任务，包含任务变量；不是该用户在当前租户下待修改的任务时，返回 null
     * @since 1.0.0
     */
    Task getRevisionTask(Long userId, String processInstanceId, String taskId);

    /**
     * 获取指定用户的退回修改中（WAIT_REVISION）的任务分页。
     *
     * @param userId 用户编号，即修改人
     * @param pageVO 分页请求
     * @return 任务分页，包含任务变量
     * @since 1.0.0
     */
    PageResult<Task> getRevisionTaskPage(Long userId, BpmTaskPageReqVO pageVO);

}
