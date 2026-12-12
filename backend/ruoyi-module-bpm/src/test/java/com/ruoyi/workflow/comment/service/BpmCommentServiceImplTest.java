package com.ruoyi.workflow.comment.service;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.comment.model.vo.BpmCommentCreateReqVO;
import com.ruoyi.workflow.comment.model.enums.BpmCommentTypeEnum;
import com.ruoyi.workflow.task.service.BpmTaskQueryService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link BpmCommentServiceImpl} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmCommentServiceImplTest extends BaseMockitoUnitTest {

    /**
     * 读取和保存审批意见的服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmCommentServiceImpl commentService;

    /**
     * 模拟任务服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private TaskService taskService;
    /**
     * 模拟流程任务实例查询服务的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmTaskQueryService taskQueryService;
    /**
     * 任务信息。
     *
     * @since 1.0.0
     */
    @Mock
    private Task task;

    /**
     * 验证 getCommentListByProcessInstanceId 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetCommentListByProcessInstanceId_success() {
        String processInstanceId = "process-instance-1";

        commentService.getCommentListByProcessInstanceId(processInstanceId);
        verify(taskService).getProcessInstanceComments(processInstanceId);
    }

    /**
     * 验证 createComment 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateComment_success() {
        BpmCommentCreateReqVO reqVO = new BpmCommentCreateReqVO()
                .setTaskId("task-1").setMessage("请补充附件");
        when(taskQueryService.validateTaskExists(reqVO.getTaskId())).thenReturn(task);
        when(task.getId()).thenReturn(reqVO.getTaskId());
        when(task.getProcessInstanceId()).thenReturn("process-instance-1");

        commentService.createComment(reqVO);
        verify(taskService).addComment(eq("task-1"), eq("process-instance-1"),
                eq(BpmCommentTypeEnum.COMMENT.getType()), eq("请补充附件"));
    }

    /**
     * 核对 createComment 在 withType_success 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateComment_withType_success() {
        String taskId = "task-1";
        String processInstanceId = "process-instance-1";

        commentService.createComment(taskId, processInstanceId, BpmCommentTypeEnum.APPROVE, "同意");
        verify(taskService).addComment(taskId, processInstanceId, BpmCommentTypeEnum.APPROVE.getType(), "审批通过，原因是：同意");
    }

}
