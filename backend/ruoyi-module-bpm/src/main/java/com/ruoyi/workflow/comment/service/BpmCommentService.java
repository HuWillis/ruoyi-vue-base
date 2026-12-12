package com.ruoyi.workflow.comment.service;

import com.ruoyi.workflow.comment.model.vo.BpmCommentCreateReqVO;
import com.ruoyi.workflow.comment.model.enums.BpmCommentTypeEnum;
import jakarta.validation.Valid;
import org.flowable.engine.task.Comment;

import java.util.List;

/**
 * 流程评论服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmCommentService {

    /**
     * 获取指定流程实例的评论列表。
     *
     * @param processInstanceId 流程实例的编号
     * @return 评论列表
     * @since 1.0.0
     */
    List<Comment> getCommentListByProcessInstanceId(String processInstanceId);

    /**
     * 创建流程评论。
     *
     * @param reqVO 评论请求
     * @since 1.0.0
     */
    void createComment(@Valid BpmCommentCreateReqVO reqVO);

    /**
     * 创建流程评论。
     *
     * @param taskId 任务编号
     * @param processInstanceId 流程实例编号
     * @param type 评论类型
     * @param params 评论模板参数
     * @since 1.0.0
     */
    void createComment(String taskId, String processInstanceId, BpmCommentTypeEnum type, Object... params);

}
