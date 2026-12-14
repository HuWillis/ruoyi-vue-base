package com.ruoyi.system.auth.controller.admin;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.apilog.core.annotation.ApiAccessLog;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.framework.security.config.SecurityProperties;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.system.auth.model.vo.AuthLoginRespVO;
import com.ruoyi.system.auth.model.vo.AuthSmsLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthResetPasswordReqVO;
import com.ruoyi.system.auth.model.vo.AuthSocialLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthLoginReqVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodeCreateRespVO;
import com.ruoyi.system.auth.model.vo.AuthPermissionInfoRespVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodeConfirmReqVO;
import com.ruoyi.system.auth.model.vo.AuthRegisterReqVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodePollReqVO;
import com.ruoyi.system.auth.model.vo.AuthSmsSendReqVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodePollRespVO;
import com.ruoyi.system.auth.convert.AuthConvert;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.logger.model.enums.LoginLogTypeEnum;
import com.ruoyi.system.auth.service.AdminAuthQrcodeService;
import com.ruoyi.system.auth.service.AdminAuthService;
import com.ruoyi.system.permission.service.MenuService;
import com.ruoyi.system.permission.service.PermissionService;
import com.ruoyi.system.permission.service.RoleService;
import com.ruoyi.system.social.service.SocialClientService;
import com.ruoyi.system.user.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static com.ruoyi.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理端认证接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 认证")
@RestController("authController")
@RequestMapping("/system/auth")
@Validated
public class AdminAuthController {

    /**
     * 管理后台的认证服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminAuthService authService;
    /**
     * 管理后台扫码登录二维码服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminAuthQrcodeService authQrcodeService;
    /**
     * 后台用户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserService userService;
    /**
     * 角色服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleService roleService;
    /**
     * 菜单服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private MenuService menuService;
    /**
     * 权限服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PermissionService permissionService;
    /**
     * 社交应用服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SocialClientService socialClientService;

    /**
     * 认证令牌读取位置及匿名访问规则。
     *
     * @since 1.0.0
     */
    @Resource
    private SecurityProperties securityProperties;

    /**
     * 使用账号密码登录。
     *
     * @param reqVO 请求参数
     * @return 管理端登录
     * @since 1.0.0
     */
    @PostMapping("/login")
    @PermitAll
    @Operation(summary = "使用账号密码登录")
    public CommonResult<AuthLoginRespVO> login(@RequestBody @Valid AuthLoginReqVO reqVO) {
        return success(authService.login(reqVO));
    }

    /**
     * 登出系统。
     *
     * @param request 当前 HTTP 请求
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PostMapping("/logout")
    @PermitAll
    @Operation(summary = "登出系统")
    public CommonResult<Boolean> logout(HttpServletRequest request) {
        String token = SecurityFrameworkUtils.obtainAuthorization(request,
                securityProperties.getTokenHeader(), securityProperties.getTokenParameter());
        if (StrUtil.isNotBlank(token)) {
            authService.logout(token, LoginLogTypeEnum.LOGOUT_SELF.getType());
        }
        return success(true);
    }

    /**
     * 刷新令牌。
     *
     * @param refreshToken 刷新令牌
     * @return 管理端登录
     * @since 1.0.0
     */
    @PostMapping("/refresh-token")
    @PermitAll
    @Operation(summary = "刷新令牌")
    @Parameter(name = "refreshToken", description = "刷新令牌", required = true)
    public CommonResult<AuthLoginRespVO> refreshToken(@RequestParam("refreshToken") String refreshToken) {
        return success(authService.refreshToken(refreshToken));
    }

    /**
     * 获取登录用户的权限信息。
     * <p>
     * 忽略数据权限，避免因为过滤，导致无法查询用户。
     *
     * @return 登录用户的权限信息
     * @since 1.0.0
     */
    @GetMapping("/get-permission-info")
    @Operation(summary = "获取登录用户的权限信息")
    @DataPermission(enable = false)
    public CommonResult<AuthPermissionInfoRespVO> getPermissionInfo() {
        // 1.1 获得用户信息
        AdminUserDO user = userService.getUser(getLoginUserId());
        if (user == null) {
            return success(null);
        }

        // 1.2 获得角色列表
        Set<Long> roleIds = permissionService.getUserRoleIdListByUserId(getLoginUserId());
        if (CollUtil.isEmpty(roleIds)) {
            return success(AuthConvert.INSTANCE.convert(user, Collections.emptyList(), Collections.emptyList()));
        }
        List<RoleDO> roles = roleService.getRoleList(roleIds);
        roles.removeIf(role -> !CommonStatusEnum.ENABLE.getStatus().equals(role.getStatus())); // 移除禁用的角色

        // 1.3 获得菜单列表
        Set<Long> menuIds = permissionService.getRoleMenuListByRoleId(convertSet(roles, RoleDO::getRoleId));
        List<MenuDO> menuList = menuService.getMenuList(menuIds);
        menuList = menuService.filterDisableMenus(menuList);

        // 2. 拼接结果返回
        return success(AuthConvert.INSTANCE.convert(user, roles, menuList));
    }

    /**
     * 注册用户。
     *
     * @param registerReqVO 管理端账号注册参数
     * @return 管理端登录
     * @since 1.0.0
     */
    @PostMapping("/register")
    @PermitAll
    @Operation(summary = "注册用户")
    public CommonResult<AuthLoginRespVO> register(@RequestBody @Valid AuthRegisterReqVO registerReqVO) {
        return success(authService.register(registerReqVO));
    }

    // ========== 短信登录相关 ==========

    /**
     * 使用短信验证码登录。
     *
     * @param reqVO 管理端短信验证码的登录
     * @return 管理端登录
     * @since 1.0.0
     */
    @PostMapping("/sms-login")
    @PermitAll
    @Operation(summary = "使用短信验证码登录")
    // 可按需开启限流：https://github.com/YunaiV/ruoyi-vue-pro/issues/851
    public CommonResult<AuthLoginRespVO> smsLogin(@RequestBody @Valid AuthSmsLoginReqVO reqVO) {
        return success(authService.smsLogin(reqVO));
    }

    /**
     * 发送手机验证码。
     *
     * @param reqVO 管理端发送手机验证码
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PostMapping("/send-sms-code")
    @PermitAll
    @Operation(summary = "发送手机验证码")
    public CommonResult<Boolean> sendLoginSmsCode(@RequestBody @Valid AuthSmsSendReqVO reqVO) {
        authService.sendSmsCode(reqVO);
        return success(true);
    }

    /**
     * 重置密码。
     *
     * @param reqVO 管理端短信重置账号密码
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PostMapping("/reset-password")
    @PermitAll
    @Operation(summary = "重置密码")
    public CommonResult<Boolean> resetPassword(@RequestBody @Valid AuthResetPasswordReqVO reqVO) {
        authService.resetPassword(reqVO);
        return success(true);
    }

    // ========== 社交登录相关 ==========

    /**
     * 社交授权的跳转。
     *
     * @param type 社交类型
     * @param redirectUri 回调路径
     * @return 封装处理结果的统一响应
     * @since 1.0.0
     */
    @GetMapping("/social-auth-redirect")
    @PermitAll
    @Operation(summary = "社交授权的跳转")
    @Parameters({
            @Parameter(name = "type", description = "社交类型", required = true),
            @Parameter(name = "redirectUri", description = "回调路径")
    })
    public CommonResult<String> socialLogin(@RequestParam("type") Integer type,
                                            @RequestParam("redirectUri") String redirectUri) {
        return success(socialClientService.getAuthorizeUrl(
                type, UserTypeEnum.ADMIN.getValue(), redirectUri));
    }

    /**
     * 社交快捷登录，使用 code 授权码。
     *
     * @param reqVO 请求参数
     * @return 管理端登录
     * @since 1.0.0
     */
    @PostMapping("/social-login")
    @PermitAll
    @Operation(summary = "社交快捷登录，使用 code 授权码", description = "适合未登录的用户，但是社交账号已绑定用户")
    public CommonResult<AuthLoginRespVO> socialQuickLogin(@RequestBody @Valid AuthSocialLoginReqVO reqVO) {
        return success(authService.socialLogin(reqVO));
    }

    // ========== 扫码登录相关 ==========

    /**
     * 生成扫码登录二维码。
     *
     * @return 扫码登录二维码 响应数据
     * @since 1.0.0
     */
    @PostMapping("/create-qrcode")
    @PermitAll
    @ApiAccessLog(requestEnable = false, responseEnable = false)
    @Operation(summary = "生成扫码登录二维码")
    public CommonResult<AuthQrcodeCreateRespVO> createAuthQrcode() {
        return success(authQrcodeService.createAuthQrcode());
    }

    /**
     * 手机确认扫码登录。
     *
     * @param reqVO 手机确认扫码登录 请求参数
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PostMapping("/confirm-qrcode")
    @Operation(summary = "手机确认扫码登录")
    public CommonResult<Boolean> confirmAuthQrcode(@RequestBody @Valid AuthQrcodeConfirmReqVO reqVO) {
        authQrcodeService.confirmAuthQrcode(reqVO.getQrcodeId(), getLoginUserId());
        return success(true);
    }

    /**
     * 电脑轮询领取扫码登录结果。
     *
     * @param reqVO 电脑轮询领取扫码登录结果 请求参数
     * @return 电脑领取扫码登录结果 响应数据
     * @since 1.0.0
     */
    @PostMapping("/qrcode-login")
    @PermitAll
    @ApiAccessLog(requestEnable = false, responseEnable = false)
    @Operation(summary = "电脑轮询领取扫码登录结果")
    public CommonResult<AuthQrcodePollRespVO> qrcodeLogin(@RequestBody @Valid AuthQrcodePollReqVO reqVO) {
        return success(authService.qrcodeLogin(reqVO));
    }

}
