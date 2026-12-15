package com.ruoyi.system.notify.controller.admin;

import com.ruoyi.framework.apilog.core.annotation.ApiAccessLog;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.notify.model.vo.message.NotifyMessageMyPageReqVO;
import com.ruoyi.system.notify.model.vo.message.NotifyMessagePageReqVO;
import com.ruoyi.system.notify.model.vo.message.NotifyMessageRespVO;
import com.ruoyi.system.notify.model.entity.NotifyMessageDO;
import com.ruoyi.system.notify.service.NotifyMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理端我的站内信接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 我的站内信")
@RestController("notifyMessageController")
@RequestMapping("/system/notify-message")
@Validated
public class AdminNotifyMessageController {

    /**
     * 站内信服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private NotifyMessageService notifyMessageService;

    // ========== 管理所有的站内信 ==========

    /**
     * 获取站内信。
     *
     * @param id 编号
     * @return 站内信
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得站内信")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public CommonResult<NotifyMessageRespVO> getNotifyMessage(@RequestParam("id") Long id) {
        NotifyMessageDO message = notifyMessageService.getNotifyMessage(id);
        return success(BeanUtils.toBean(message, NotifyMessageRespVO.class));
    }

    /**
     * 获取站内信分页。
     *
     * @param pageVO 管理端站内信分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得站内信分页")
    @PreAuthorize("@ss.hasPermission('system:notify-message:query')")
    public CommonResult<PageResult<NotifyMessageRespVO>> getNotifyMessagePage(@Valid NotifyMessagePageReqVO pageVO) {
        PageResult<NotifyMessageDO> pageResult = notifyMessageService.getNotifyMessagePage(pageVO);
        return success(BeanUtils.toBean(pageResult, NotifyMessageRespVO.class));
    }

    // ========== 查看自己的站内信 ==========

    /**
     * 获取我的站内信分页。
     *
     * @param pageVO 管理端站内信分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/my-page")
    @Operation(summary = "获得我的站内信分页")
    public CommonResult<PageResult<NotifyMessageRespVO>> getMyMyNotifyMessagePage(@Valid NotifyMessageMyPageReqVO pageVO) {
        PageResult<NotifyMessageDO> pageResult = notifyMessageService.getMyMyNotifyMessagePage(pageVO,
                getLoginUserId(), UserTypeEnum.ADMIN.getValue());
        return success(BeanUtils.toBean(pageResult, NotifyMessageRespVO.class));
    }

    /**
     * 标记站内信为已读。
     *
     * @param ids 编号列表
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    @PutMapping("/update-read")
    @Operation(summary = "标记站内信为已读")
    @Parameter(name = "ids", description = "编号列表", required = true, example = "1024,2048")
    public CommonResult<Boolean> updateNotifyMessageRead(@RequestParam("ids") List<Long> ids) {
        notifyMessageService.updateNotifyMessageRead(ids, getLoginUserId(), UserTypeEnum.ADMIN.getValue());
        return success(Boolean.TRUE);
    }

    /**
     * 标记所有站内信为已读。
     *
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    @PutMapping("/update-all-read")
    @Operation(summary = "标记所有站内信为已读")
    public CommonResult<Boolean> updateAllNotifyMessageRead() {
        notifyMessageService.updateAllNotifyMessageRead(getLoginUserId(), UserTypeEnum.ADMIN.getValue());
        return success(Boolean.TRUE);
    }

    /**
     * 获取当前用户的最新站内信列表，默认 10 条。
     *
     * @param size 10
     * @return 管理端站内信列表
     * @since 1.0.0
     */
    @GetMapping("/get-unread-list")
    @Operation(summary = "获取当前用户的最新站内信列表，默认 10 条")
    @Parameter(name = "size", description = "10")
    public CommonResult<List<NotifyMessageRespVO>> getUnreadNotifyMessageList(
            @RequestParam(name = "size", defaultValue = "10") Integer size) {
        List<NotifyMessageDO> list = notifyMessageService.getUnreadNotifyMessageList(
                getLoginUserId(), UserTypeEnum.ADMIN.getValue(), size);
        return success(BeanUtils.toBean(list, NotifyMessageRespVO.class));
    }

    /**
     * 获取当前用户的未读站内信数量。
     *
     * @return 当前用户的未读站内信数量
     * @since 1.0.0
     */
    @GetMapping("/get-unread-count")
    @Operation(summary = "获得当前用户的未读站内信数量")
    @ApiAccessLog(enable = false) // 由于前端会不断轮询该接口，记录日志没有意义
    public CommonResult<Long> getUnreadNotifyMessageCount() {
        return success(notifyMessageService.getUnreadNotifyMessageCount(
                getLoginUserId(), UserTypeEnum.ADMIN.getValue()));
    }

}
