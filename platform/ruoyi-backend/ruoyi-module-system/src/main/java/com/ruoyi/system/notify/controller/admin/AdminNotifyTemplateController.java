package com.ruoyi.system.notify.controller.admin;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplatePageReqVO;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplateRespVO;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplateSaveReqVO;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplateSendReqVO;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplateSimpleRespVO;
import com.ruoyi.system.notify.model.entity.NotifyTemplateDO;
import com.ruoyi.system.notify.service.NotifySendService;
import com.ruoyi.system.notify.service.NotifyTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端站内信模版接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 站内信模版")
@RestController("notifyTemplateController")
@RequestMapping("/system/notify-template")
@Validated
public class AdminNotifyTemplateController {

    /**
     * 站内信模版服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private NotifyTemplateService notifyTemplateService;

    /**
     * 站内信发送服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private NotifySendService notifySendService;

    /**
     * 创建站内信模版。
     *
     * @param createReqVO 管理端站内信模版创建/修改
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建站内信模版")
    @PreAuthorize("@ss.hasPermission('system:notify-template:create')")
    public CommonResult<Long> createNotifyTemplate(@Valid @RequestBody NotifyTemplateSaveReqVO createReqVO) {
        return success(notifyTemplateService.createNotifyTemplate(createReqVO));
    }

    /**
     * 更新站内信模版。
     *
     * @param updateReqVO 管理端站内信模版创建/修改
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "更新站内信模版")
    @PreAuthorize("@ss.hasPermission('system:notify-template:update')")
    public CommonResult<Boolean> updateNotifyTemplate(@Valid @RequestBody NotifyTemplateSaveReqVO updateReqVO) {
        notifyTemplateService.updateNotifyTemplate(updateReqVO);
        return success(true);
    }

    /**
     * 删除站内信模版。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除站内信模版")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:notify-template:delete')")
    public CommonResult<Boolean> deleteNotifyTemplate(@RequestParam("id") Long id) {
        notifyTemplateService.deleteNotifyTemplate(id);
        return success(true);
    }

    /**
     * 批量删除站内信模版。
     *
     * @param ids 编号列表
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除站内信模版")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('system:notify-template:delete')")
    public CommonResult<Boolean> deleteNotifyTemplateList(@RequestParam("ids") List<Long> ids) {
        notifyTemplateService.deleteNotifyTemplateList(ids);
        return success(true);
    }

    /**
     * 获取站内信模版。
     *
     * @param id 编号
     * @return 站内信模版
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得站内信模版")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:notify-template:query')")
    public CommonResult<NotifyTemplateRespVO> getNotifyTemplate(@RequestParam("id") Long id) {
        NotifyTemplateDO template = notifyTemplateService.getNotifyTemplate(id);
        return success(BeanUtils.toBean(template, NotifyTemplateRespVO.class));
    }

    /**
     * 获取站内信模版分页。
     *
     * @param pageVO 管理端站内信模版分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得站内信模版分页")
    @PreAuthorize("@ss.hasPermission('system:notify-template:query')")
    public CommonResult<PageResult<NotifyTemplateRespVO>> getNotifyTemplatePage(@Valid NotifyTemplatePageReqVO pageVO) {
        PageResult<NotifyTemplateDO> pageResult = notifyTemplateService.getNotifyTemplatePage(pageVO);
        return success(BeanUtils.toBean(pageResult, NotifyTemplateRespVO.class));
    }

    /**
     * 获取站内信模版精简列表。
     *
     * @return 管理端站内信模版的精简列表
     * @since 1.0.0
     */
    @GetMapping({"/list-all-simple", "/simple-list"})
    @Operation(summary = "获得站内信模版精简列表", description = "只包含被开启的站内信模版，主要用于前端的下拉选项")
    public CommonResult<List<NotifyTemplateSimpleRespVO>> getSimpleNotifyTemplateList() {
        List<NotifyTemplateDO> list = notifyTemplateService.getNotifyTemplateListByStatus(
                CommonStatusEnum.ENABLE.getStatus());
        return success(BeanUtils.toBean(list, NotifyTemplateSimpleRespVO.class));
    }

    /**
     * 发送站内信。
     *
     * @param sendReqVO 管理端站内信模板的发送
     * @return 封装处理结果的统一响应
     * @since 1.0.0
     */
    @PostMapping("/send-notify")
    @Operation(summary = "发送站内信")
    @PreAuthorize("@ss.hasPermission('system:notify-template:send-notify')")
    public CommonResult<Long> sendNotify(@Valid @RequestBody NotifyTemplateSendReqVO sendReqVO) {
        if (UserTypeEnum.MEMBER.getValue().equals(sendReqVO.getUserType())) {
            return success(notifySendService.sendSingleNotifyToMember(sendReqVO.getUserId(),
                    sendReqVO.getTemplateCode(), sendReqVO.getTemplateParams()));
        } else {
            return success(notifySendService.sendSingleNotifyToAdmin(sendReqVO.getUserId(),
                    sendReqVO.getTemplateCode(), sendReqVO.getTemplateParams()));
        }
    }
}
