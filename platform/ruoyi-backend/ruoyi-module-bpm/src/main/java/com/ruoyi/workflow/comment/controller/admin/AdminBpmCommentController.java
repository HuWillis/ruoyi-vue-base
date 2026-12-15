package com.ruoyi.workflow.comment.controller.admin;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.common.util.number.NumberUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import com.ruoyi.workflow.comment.model.vo.BpmCommentCreateReqVO;
import com.ruoyi.workflow.comment.model.vo.BpmCommentRespVO;
import com.ruoyi.workflow.comment.service.BpmCommentService;
import com.ruoyi.workflow.task.service.BpmTaskQueryService;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.flowable.engine.task.Comment;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;

/**
 * 管理端流程评论接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 流程评论")
@RestController("bpmCommentController")
@RequestMapping("/bpm/comment")
@Validated
public class AdminBpmCommentController {

    /**
     * 流程评论服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmCommentService commentService;
    /**
     * 流程任务实例查询服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmTaskQueryService taskQueryService;

    /**
     * 后台用户跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserApi adminUserApi;

    /**
     * 获取指定流程实例的评论列表。
     *
     * @param processInstanceId 流程实例的编号
     * @return 管理端流程评论列表
     * @since 1.0.0
     */
    @GetMapping("/list-by-process-instance-id")
    @Operation(summary = "获得指定流程实例的评论列表")
    @Parameter(name = "processInstanceId", description = "流程实例的编号", required = true)
    @PreAuthorize("@ss.hasPermission('bpm:task:query')")
    public CommonResult<List<BpmCommentRespVO>> getCommentListByProcessInstanceId(
            @RequestParam("processInstanceId") String processInstanceId) {
        // 获得评论列表
        List<Comment> commentList = commentService.getCommentListByProcessInstanceId(processInstanceId);
        if (CollUtil.isEmpty(commentList)) {
            return success(Collections.emptyList());
        }

        // 拼接 VO
        Map<String, HistoricTaskInstance> taskMap = taskQueryService.getHistoricTaskMap(
                convertSet(commentList, Comment::getTaskId));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(commentList, comment -> NumberUtils.parseLong(comment.getUserId())));
        return success(convertList(commentList, comment -> BeanUtils.toBean(comment, BpmCommentRespVO.class, commentVO -> {
            commentVO.setMessage(comment.getFullMessage())
                    .setCreateTime(DateUtils.of(comment.getTime()))
                    .setTask(BeanUtils.toBean(taskMap.get(comment.getTaskId()), BpmCommentRespVO.Task.class))
                    .setUser(BeanUtils.toBean(userMap.get(NumberUtils.parseLong(comment.getUserId())), UserSimpleBaseVO.class));
        })));
    }

    /**
     * 创建流程评论。
     *
     * @param reqVO 管理端流程评论创建
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建流程评论")
    @PreAuthorize("@ss.hasPermission('bpm:task:update')")
    public CommonResult<Boolean> createComment(@Valid @RequestBody BpmCommentCreateReqVO reqVO) {
        commentService.createComment(reqVO);
        return success(true);
    }

}
