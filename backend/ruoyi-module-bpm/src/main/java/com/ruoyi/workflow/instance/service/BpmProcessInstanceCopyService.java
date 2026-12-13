package com.ruoyi.workflow.instance.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstanceCopyPageReqVO;
import com.ruoyi.workflow.instance.model.entity.BpmProcessInstanceCopyDO;
import jakarta.validation.constraints.NotEmpty;
import org.flowable.bpmn.model.FlowNode;

import java.util.Collection;

/**
 * 流程抄送服务接口。
 * <p>
 * 现在是在审批的时候进行流程抄送
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmProcessInstanceCopyService {

    /**
     * 【管理员】流程实例的抄送。
     *
     * @param userIds 抄送的用户编号
     * @param reason 抄送意见
     * @param taskId 流程任务编号
     * @since 1.0.0
     */
    void createProcessInstanceCopy(Collection<Long> userIds, String reason, String taskId);

    /**
     * 【自动抄送】流程实例的抄送。
     *
     * @param userIds 抄送的用户编号
     * @param reason 抄送意见
     * @param processInstanceId 流程编号
     * @param activityId 流程活动编号（对应 {@link FlowNode#getId()}）
     * @param activityName 任务编号（对应 {@link FlowNode#getName()}）
     * @param taskId 任务编号，允许空
     * @since 1.0.0
     */
    void createProcessInstanceCopy(Collection<Long> userIds, String reason,
                                   @NotEmpty(message = "流程实例编号不能为空") String processInstanceId,
                                   @NotEmpty(message = "流程活动编号不能为空") String activityId,
                                   @NotEmpty(message = "流程活动名字不能为空") String activityName,
                                   String taskId);

    /**
     * 获取抄送的流程的分页。
     *
     * @param userId 当前登录用户
     * @param pageReqVO 分页请求
     * @return 抄送的分页结果
     * @since 1.0.0
     */
    PageResult<BpmProcessInstanceCopyDO> getProcessInstanceCopyPage(Long userId,
                                                                    BpmProcessInstanceCopyPageReqVO pageReqVO);

    /**
     * 删除抄送流程。
     *
     * @param processInstanceId 流程实例 ID
     * @since 1.0.0
     */
    void deleteProcessInstanceCopy(String processInstanceId);

}
