package com.ruoyi.system.mail.controller.admin;

import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.mail.model.vo.log.MailLogPageReqVO;
import com.ruoyi.system.mail.model.vo.log.MailLogRespVO;
import com.ruoyi.system.mail.model.entity.MailLogDO;
import com.ruoyi.system.mail.service.MailLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端邮件日志接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 邮件日志")
@RestController("mailLogController")
@RequestMapping("/system/mail-log")
public class AdminMailLogController {

    /**
     * 邮件日志服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private MailLogService mailLogService;

    /**
     * 获取邮箱日志分页。
     *
     * @param pageVO 管理端邮箱日志分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得邮箱日志分页")
    @PreAuthorize("@ss.hasPermission('system:mail-log:query')")
    public CommonResult<PageResult<MailLogRespVO>> getMailLogPage(@Valid MailLogPageReqVO pageVO) {
        PageResult<MailLogDO> pageResult = mailLogService.getMailLogPage(pageVO);
        return success(BeanUtils.toBean(pageResult, MailLogRespVO.class));
    }

    /**
     * 获取邮箱日志。
     *
     * @param id 编号
     * @return 邮箱日志
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得邮箱日志")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:mail-log:query')")
    public CommonResult<MailLogRespVO> getMailTemplate(@RequestParam("id") Long id) {
        MailLogDO log = mailLogService.getMailLog(id);
        return success(BeanUtils.toBean(log, MailLogRespVO.class));
    }

}
