package com.ruoyi.workflow.comment.service;

import com.ruoyi.workflow.comment.model.vo.BpmCommentCreateReqVO;
import com.ruoyi.workflow.comment.model.enums.BpmCommentTypeEnum;
import com.ruoyi.workflow.task.service.BpmTaskQueryService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.flowable.engine.TaskService;
import org.flowable.engine.task.Comment;
import org.flowable.task.api.Task;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 流程评论服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class BpmCommentServiceImpl implements BpmCommentService {

    /**
     * 任务服务。
     *
     * @since 1.0.0
     */
    @Resource
    private TaskService taskService;
    /**
     * 流程任务实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 延迟加载，避免循环依赖
    private BpmTaskQueryService taskQueryService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<Comment> getCommentListByProcessInstanceId(String processInstanceId) {
        return taskService.getProcessInstanceComments(processInstanceId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createComment(@Valid BpmCommentCreateReqVO reqVO) {
        Task task = taskQueryService.validateTaskExists(reqVO.getTaskId());
        createComment(task.getId(), task.getProcessInstanceId(), BpmCommentTypeEnum.COMMENT, reqVO.getMessage());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void createComment(String taskId, String processInstanceId, BpmCommentTypeEnum type, Object... params) {
        taskService.addComment(taskId, processInstanceId, type.getType(), type.formatComment(params));
    }

}
