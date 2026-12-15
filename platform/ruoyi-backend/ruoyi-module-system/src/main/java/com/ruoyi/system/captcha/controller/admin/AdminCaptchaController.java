package com.ruoyi.system.captcha.controller.admin;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.web.core.util.ServletUtils;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端验证码接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 验证码")
@RestController("adminCaptchaController")
@RequestMapping("/system/captcha")
public class AdminCaptchaController {

    /**
     * 验证码服务。
     *
     * @since 1.0.0
     */
    @Resource
    private CaptchaService captchaService;

    /**
     * 获取验证码。
     *
     * @param data 数据
     * @param request 当前 HTTP 请求
     * @return 验证码
     * @since 1.0.0
     */
    @PostMapping({"/get"})
    @Operation(summary = "获得验证码")
    @PermitAll
    @TenantIgnore
    public ResponseModel get(@RequestBody CaptchaVO data, HttpServletRequest request) {
        assert request.getRemoteHost() != null;
        data.setBrowserInfo(getRemoteId(request));
        return captchaService.get(data);
    }

    /**
     * 校验验证码。
     *
     * @param data 数据
     * @param request 当前 HTTP 请求
     * @return 校验结果
     * @since 1.0.0
     */
    @PostMapping("/check")
    @Operation(summary = "校验验证码")
    @PermitAll
    @TenantIgnore
    public ResponseModel check(@RequestBody CaptchaVO data, HttpServletRequest request) {
        data.setBrowserInfo(getRemoteId(request));
        return captchaService.check(data);
    }

    /**
     * 获取远程编号。
     *
     * @param request 当前 HTTP 请求
     * @return 远程编号
     * @since 1.0.0
     */
    public static String getRemoteId(HttpServletRequest request) {
        String ip = ServletUtils.getClientIP(request);
        String ua = request.getHeader("user-agent");
        if (StrUtil.isNotBlank(ip)) {
            return ip + ua;
        }
        return request.getRemoteAddr() + ua;
    }

}
