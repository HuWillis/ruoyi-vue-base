package com.ruoyi.system.sms.controller.admin;

import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.web.core.util.ServletUtils;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.system.sms.gateway.enums.SmsChannelEnum;
import com.ruoyi.system.sms.service.SmsSendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端短信回调接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 短信回调")
@RestController("smsCallbackController")
@RequestMapping("/system/sms/callback")
public class AdminSmsCallbackController {

    /**
     * 短信发送服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsSendService smsSendService;

    /**
     * 阿里云短信的回调。
     *
     * @param request 当前 HTTP 请求
     * @return 操作完成时返回包含 true 的成功响应
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @PostMapping("/aliyun")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "阿里云短信的回调", description = "参见 https://help.aliyun.com/document_detail/120998.html 文档")
    public CommonResult<Boolean> receiveAliyunSmsStatus(HttpServletRequest request) throws Throwable {
        String text = ServletUtils.getBody(request);
        smsSendService.receiveSmsStatus(SmsChannelEnum.ALIYUN.getCode(), text);
        return success(true);
    }

    /**
     * 腾讯云短信的回调。
     *
     * @param request 当前 HTTP 请求
     * @return 操作完成时返回包含 true 的成功响应
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @PostMapping("/tencent")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "腾讯云短信的回调", description = "参见 https://cloud.tencent.com/document/product/382/52077 文档")
    public CommonResult<Boolean> receiveTencentSmsStatus(HttpServletRequest request) throws Throwable {
        String text = ServletUtils.getBody(request);
        smsSendService.receiveSmsStatus(SmsChannelEnum.TENCENT.getCode(), text);
        return success(true);
    }


    /**
     * 华为云短信的回调。
     *
     * @param requestBody 请求正文
     * @return 操作完成时返回包含 true 的成功响应
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @PostMapping("/huawei")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "华为云短信的回调", description = "参见 https://support.huaweicloud.com/api-msgsms/sms_05_0003.html 文档")
    public CommonResult<Boolean> receiveHuaweiSmsStatus(@RequestBody String requestBody) throws Throwable {
        smsSendService.receiveSmsStatus(SmsChannelEnum.HUAWEI.getCode(), requestBody);
        return success(true);
    }

    /**
     * 七牛云短信的回调。
     *
     * @param requestBody 请求正文
     * @return 操作完成时返回包含 true 的成功响应
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @PostMapping("/qiniu")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "七牛云短信的回调", description = "参见 https://developer.qiniu.com/sms/5910/message-push 文档")
    public CommonResult<Boolean> receiveQiniuSmsStatus(@RequestBody String requestBody) throws Throwable {
        smsSendService.receiveSmsStatus(SmsChannelEnum.QINIU.getCode(), requestBody);
        return success(true);
    }

}