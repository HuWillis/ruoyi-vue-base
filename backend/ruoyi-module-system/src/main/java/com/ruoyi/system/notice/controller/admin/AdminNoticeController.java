package com.ruoyi.system.notice.controller.admin;

import cn.hutool.core.lang.Assert;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.infra.sse.api.SseSenderApi;
import com.ruoyi.infra.websocket.api.WebSocketSenderApi;
import com.ruoyi.system.notice.model.vo.NoticePageReqVO;
import com.ruoyi.system.notice.model.vo.NoticeRespVO;
import com.ruoyi.system.notice.model.vo.NoticeSaveReqVO;
import com.ruoyi.system.notice.model.entity.NoticeDO;
import com.ruoyi.system.notice.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ruoyi.common.exception.enums.GlobalErrorCodeConstants.BAD_REQUEST;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception0;
import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端通知公告接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 通知公告")
@RestController("noticeController")
@RequestMapping("/system/notice")
@Validated
public class AdminNoticeController {

    /**
     * WebSocket传输方式标识。
     *
     * @since 1.0.0
     */
    private static final String TRANSPORT_WEBSOCKET = "WEBSOCKET";
    /**
     * SSE传输方式标识。
     *
     * @since 1.0.0
     */
    private static final String TRANSPORT_SSE = "SSE";

    /**
     * 通知公告服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private NoticeService noticeService;

    /**
     * WebSocket 发送器的跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private WebSocketSenderApi webSocketSenderApi;
    /**
     * SSE 发送器的跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SseSenderApi sseSenderApi;

    /**
     * 创建通知公告。
     *
     * @param createReqVO 管理端通知公告创建/修改
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建通知公告")
    @PreAuthorize("@ss.hasPermission('system:notice:create')")
    public CommonResult<Long> createNotice(@Valid @RequestBody NoticeSaveReqVO createReqVO) {
        Long noticeId = noticeService.createNotice(createReqVO);
        return success(noticeId);
    }

    /**
     * 修改通知公告。
     *
     * @param updateReqVO 管理端通知公告创建/修改
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "修改通知公告")
    @PreAuthorize("@ss.hasPermission('system:notice:update')")
    public CommonResult<Boolean> updateNotice(@Valid @RequestBody NoticeSaveReqVO updateReqVO) {
        noticeService.updateNotice(updateReqVO);
        return success(true);
    }

    /**
     * 删除通知公告。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除通知公告")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:notice:delete')")
    public CommonResult<Boolean> deleteNotice(@RequestParam("id") Long id) {
        noticeService.deleteNotice(id);
        return success(true);
    }

    /**
     * 批量删除通知公告。
     *
     * @param ids 编号列表
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除通知公告")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('system:notice:delete')")
    public CommonResult<Boolean> deleteNoticeList(@RequestParam("ids") List<Long> ids) {
        noticeService.deleteNoticeList(ids);
        return success(true);
    }

    /**
     * 获取通知公告列表。
     *
     * @param pageReqVO 管理端通知公告分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获取通知公告列表")
    @PreAuthorize("@ss.hasPermission('system:notice:query')")
    public CommonResult<PageResult<NoticeRespVO>> getNoticePage(@Validated NoticePageReqVO pageReqVO) {
        PageResult<NoticeDO> pageResult = noticeService.getNoticePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, NoticeRespVO.class));
    }

    /**
     * 获取通知公告。
     *
     * @param id 编号
     * @return 通知公告
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得通知公告")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:notice:query')")
    public CommonResult<NoticeRespVO> getNotice(@RequestParam("id") Long id) {
        NoticeDO notice = noticeService.getNotice(id);
        return success(BeanUtils.toBean(notice, NoticeRespVO.class));
    }

    /**
     * 推送通知公告。
     *
     * @param id 编号
     * @param transport 推送方式，可选 WEBSOCKET、SSE；为空时使用 WEBSOCKET（兼容旧版本）
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PostMapping("/push")
    @Operation(summary = "推送通知公告", description = "按指定的 WebSocket 或 SSE 连接方式，发送给在线的用户")
    @Parameters({
            @Parameter(name = "id", description = "编号", required = true, example = "1024"),
            @Parameter(name = "transport", description = "推送方式，可选 WEBSOCKET、SSE；为空时使用 WEBSOCKET（兼容旧版本）", example = "SSE")
    })
    @PreAuthorize("@ss.hasPermission('system:notice:update')")
    public CommonResult<Boolean> push(@RequestParam("id") Long id,
                                      @RequestParam(value = "transport", defaultValue = TRANSPORT_WEBSOCKET) String transport) {
        NoticeDO notice = noticeService.getNotice(id);
        Assert.notNull(notice, "公告不能为空");
        // 通过 SSE 或 WebSocket 推送给在线的用户
        if (TRANSPORT_SSE.equals(transport)) {
            sseSenderApi.sendObject(UserTypeEnum.ADMIN.getValue(), "notice-push", notice);
        } else if (TRANSPORT_WEBSOCKET.equals(transport)) {
            webSocketSenderApi.sendObject(UserTypeEnum.ADMIN.getValue(), "notice-push", notice);
        } else {
            throw exception0(BAD_REQUEST.getCode(), "推送方式必须是 WEBSOCKET 或 SSE");
        }
        return success(true);
    }

}
