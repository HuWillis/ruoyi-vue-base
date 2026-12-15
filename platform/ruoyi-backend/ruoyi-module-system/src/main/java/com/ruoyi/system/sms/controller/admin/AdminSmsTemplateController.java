package com.ruoyi.system.sms.controller.admin;

import com.ruoyi.framework.apilog.core.annotation.ApiAccessLog;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.excel.core.util.ExcelUtils;
import com.ruoyi.system.sms.model.vo.template.SmsTemplatePageReqVO;
import com.ruoyi.system.sms.model.vo.template.SmsTemplateRespVO;
import com.ruoyi.system.sms.model.vo.template.SmsTemplateSaveReqVO;
import com.ruoyi.system.sms.model.vo.template.SmsTemplateSendReqVO;
import com.ruoyi.system.sms.model.vo.template.SmsTemplateSimpleRespVO;
import com.ruoyi.system.sms.model.entity.SmsTemplateDO;
import com.ruoyi.system.sms.service.SmsSendService;
import com.ruoyi.system.sms.service.SmsTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static com.ruoyi.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端短信模板接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 短信模板")
@RestController("smsTemplateController")
@RequestMapping("/system/sms-template")
public class AdminSmsTemplateController {

    /**
     * 短信模板服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsTemplateService smsTemplateService;
    /**
     * 短信发送服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsSendService smsSendService;

    /**
     * 创建短信模板。
     *
     * @param createReqVO 管理端短信模板创建/修改
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建短信模板")
    @PreAuthorize("@ss.hasPermission('system:sms-template:create')")
    public CommonResult<Long> createSmsTemplate(@Valid @RequestBody SmsTemplateSaveReqVO createReqVO) {
        return success(smsTemplateService.createSmsTemplate(createReqVO));
    }

    /**
     * 更新短信模板。
     *
     * @param updateReqVO 管理端短信模板创建/修改
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "更新短信模板")
    @PreAuthorize("@ss.hasPermission('system:sms-template:update')")
    public CommonResult<Boolean> updateSmsTemplate(@Valid @RequestBody SmsTemplateSaveReqVO updateReqVO) {
        smsTemplateService.updateSmsTemplate(updateReqVO);
        return success(true);
    }

    /**
     * 删除短信模板。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除短信模板")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:sms-template:delete')")
    public CommonResult<Boolean> deleteSmsTemplate(@RequestParam("id") Long id) {
        smsTemplateService.deleteSmsTemplate(id);
        return success(true);
    }

    /**
     * 批量删除短信模板。
     *
     * @param ids 编号列表
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @Operation(summary = "批量删除短信模板")
    @PreAuthorize("@ss.hasPermission('system:sms-template:delete')")
    public CommonResult<Boolean> deleteSmsTemplateList(@RequestParam("ids") List<Long> ids) {
        smsTemplateService.deleteSmsTemplateList(ids);
        return success(true);
    }

    /**
     * 获取短信模板。
     *
     * @param id 编号
     * @return 短信模板
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得短信模板")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:sms-template:query')")
    public CommonResult<SmsTemplateRespVO> getSmsTemplate(@RequestParam("id") Long id) {
        SmsTemplateDO template = smsTemplateService.getSmsTemplate(id);
        return success(BeanUtils.toBean(template, SmsTemplateRespVO.class));
    }

    /**
     * 获取短信模板分页。
     *
     * @param pageVO 管理端短信模板分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得短信模板分页")
    @PreAuthorize("@ss.hasPermission('system:sms-template:query')")
    public CommonResult<PageResult<SmsTemplateRespVO>> getSmsTemplatePage(@Valid SmsTemplatePageReqVO pageVO) {
        PageResult<SmsTemplateDO> pageResult = smsTemplateService.getSmsTemplatePage(pageVO);
        return success(BeanUtils.toBean(pageResult, SmsTemplateRespVO.class));
    }

    /**
     * 获取短信模板精简列表。
     *
     * @return 管理端短信模板的精简列表
     * @since 1.0.0
     */
    @GetMapping({"/list-all-simple", "/simple-list"})
    @Operation(summary = "获得短信模板精简列表", description = "只包含被开启的短信模板，主要用于前端的下拉选项")
    public CommonResult<List<SmsTemplateSimpleRespVO>> getSimpleSmsTemplateList() {
        List<SmsTemplateDO> list = smsTemplateService.getSmsTemplateListByStatus(
                CommonStatusEnum.ENABLE.getStatus());
        return success(BeanUtils.toBean(list, SmsTemplateSimpleRespVO.class));
    }

    /**
     * 导出短信模板 Excel。
     *
     * @param exportReqVO 管理端短信模板分页
     * @param response 用于写入响应头和响应内容的 HTTP 响应
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出短信模板 Excel")
    @PreAuthorize("@ss.hasPermission('system:sms-template:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportSmsTemplateExcel(@Valid SmsTemplatePageReqVO exportReqVO,
                                       HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<SmsTemplateDO> list = smsTemplateService.getSmsTemplatePage(exportReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "短信模板.xls", "数据", SmsTemplateRespVO.class,
                BeanUtils.toBean(list, SmsTemplateRespVO.class));
    }

    /**
     * 发送短信。
     *
     * @param sendReqVO 管理端短信模板的发送
     * @return 封装处理结果的统一响应
     * @since 1.0.0
     */
    @PostMapping("/send-sms")
    @Operation(summary = "发送短信")
    @PreAuthorize("@ss.hasPermission('system:sms-template:send-sms')")
    public CommonResult<Long> sendSms(@Valid @RequestBody SmsTemplateSendReqVO sendReqVO) {
        return success(smsSendService.sendSingleSmsToAdmin(sendReqVO.getMobile(), null,
                sendReqVO.getTemplateCode(), sendReqVO.getTemplateParams()));
    }

}
