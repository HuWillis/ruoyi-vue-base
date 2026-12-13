package com.ruoyi.framework.web.core.util;

import cn.hutool.core.util.NumberUtil;
import com.ruoyi.common.enums.TerminalEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.web.config.WebProperties;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 专属于 web 包的工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class WebFrameworkUtils {

    /**
     * 请求中保存登录用户编号的属性名。
     *
     * @since 1.0.0
     */
    private static final String REQUEST_ATTRIBUTE_LOGIN_USER_ID = "login_user_id";
    /**
     * 请求中保存登录用户类型的属性名。
     *
     * @since 1.0.0
     */
    private static final String REQUEST_ATTRIBUTE_LOGIN_USER_TYPE = "login_user_type";

    /**
     * 请求中保存统一响应对象的属性名。
     *
     * @since 1.0.0
     */
    private static final String REQUEST_ATTRIBUTE_COMMON_RESULT = "common_result";

    /**
     * 请求头租户编号。
     *
     * @since 1.0.0
     */
    public static final String HEADER_TENANT_ID = "tenant-id";
    /**
     * 请求头访问租户编号。
     *
     * @since 1.0.0
     */
    public static final String HEADER_VISIT_TENANT_ID = "visit-tenant-id";

    /**
     * 终端的 Header。
     *
     * @see com.ruoyi.common.enums.TerminalEnum
     * @since 1.0.0
     */
    public static final String HEADER_TERMINAL = "terminal";

    /**
     * 配置属性。
     *
     * @since 1.0.0
     */
    private static WebProperties properties;

    /**
     * 创建 WebFrameworkUtils 实例并初始化Web配置属性。
     *
     * @param webProperties Web配置属性
     * @since 1.0.0
     */
    public WebFrameworkUtils(WebProperties webProperties) {
        WebFrameworkUtils.properties = webProperties;
    }

    /**
     * 获取租户编号，从 header 中。
     * <p>
     * 考虑到其它 framework 组件也会使用到租户编号，所以不得不放在 WebFrameworkUtils 统一提供
     *
     * @param request 请求
     * @return 租户编号
     * @since 1.0.0
     */
    public static Long getTenantId(HttpServletRequest request) {
        String tenantId = request.getHeader(HEADER_TENANT_ID);
        return NumberUtil.isNumber(tenantId) ? Long.valueOf(tenantId) : null;
    }

    /**
     * 获取访问的租户编号，从 header 中。
     * <p>
     * 考虑到其它 framework 组件也会使用到租户编号，所以不得不放在 WebFrameworkUtils 统一提供
     *
     * @param request 请求
     * @return 租户编号
     * @since 1.0.0
     */
    public static Long getVisitTenantId(HttpServletRequest request) {
        String tenantId = request.getHeader(HEADER_VISIT_TENANT_ID);
        return NumberUtil.isNumber(tenantId)? Long.valueOf(tenantId) : null;
    }

    /**
     * 设置登录用户编号。
     *
     * @param request 请求对象
     * @param userId 用户编号
     * @since 1.0.0
     */
    public static void setLoginUserId(ServletRequest request, Long userId) {
        request.setAttribute(REQUEST_ATTRIBUTE_LOGIN_USER_ID, userId);
    }

    /**
     * 设置用户类型。
     *
     * @param request 请求
     * @param userType 用户类型
     * @since 1.0.0
     */
    public static void setLoginUserType(ServletRequest request, Integer userType) {
        request.setAttribute(REQUEST_ATTRIBUTE_LOGIN_USER_TYPE, userType);
    }

    /**
     * 获取当前用户的编号，从请求中。
     * <p>
     * 注意：该方法仅限于 framework 框架使用！！！
     *
     * @param request 请求
     * @return 用户编号
     * @since 1.0.0
     */
    public static Long getLoginUserId(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        return (Long) request.getAttribute(REQUEST_ATTRIBUTE_LOGIN_USER_ID);
    }

    /**
     * 获取当前用户的类型。
     * <p>
     * 注意：该方法仅限于 web 相关的 framework 组件使用！！！
     *
     * @param request 请求
     * @return 用户编号
     * @since 1.0.0
     */
    public static Integer getLoginUserType(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        // 1. 优先，从 Attribute 中获取
        Integer userType = (Integer) request.getAttribute(REQUEST_ATTRIBUTE_LOGIN_USER_TYPE);
        if (userType != null) {
            return userType;
        }
        // 2. 其次，基于 URL 前缀的约定
        if (request.getServletPath().startsWith(properties.getAdminApi().getPrefix())) {
            return UserTypeEnum.ADMIN.getValue();
        }
        if (request.getServletPath().startsWith(properties.getAppApi().getPrefix())) {
            return UserTypeEnum.MEMBER.getValue();
        }
        return null;
    }

    /**
     * 获取登录用户类型。
     *
     * @return 登录用户类型
     * @since 1.0.0
     */
    public static Integer getLoginUserType() {
        HttpServletRequest request = getRequest();
        return getLoginUserType(request);
    }

    /**
     * 获取登录用户编号。
     *
     * @return 登录用户编号
     * @since 1.0.0
     */
    public static Long getLoginUserId() {
        HttpServletRequest request = getRequest();
        return getLoginUserId(request);
    }

    /**
     * 识别发起请求的终端类型。
     *
     * @return 客户端的终端类型
     * @since 1.0.0
     */
    public static Integer getTerminal() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return TerminalEnum.UNKNOWN.getTerminal();
        }
        String terminalValue = request.getHeader(HEADER_TERMINAL);
        return NumberUtil.parseInt(terminalValue, TerminalEnum.UNKNOWN.getTerminal());
    }

    /**
     * 设置通用结果。
     *
     * @param request 请求对象
     * @param result 处理结果
     * @since 1.0.0
     */
    public static void setCommonResult(ServletRequest request, CommonResult<?> result) {
        request.setAttribute(REQUEST_ATTRIBUTE_COMMON_RESULT, result);
    }

    /**
     * 获取通用结果。
     *
     * @param request 请求对象
     * @return 通用结果
     * @since 1.0.0
     */
    public static CommonResult<?> getCommonResult(ServletRequest request) {
        return (CommonResult<?>) request.getAttribute(REQUEST_ATTRIBUTE_COMMON_RESULT);
    }

    /**
     * 获取请求对象。
     *
     * @return 请求对象，未匹配时为 null
     * @since 1.0.0
     */
    @SuppressWarnings("PatternVariableCanBeUsed")
    public static HttpServletRequest getRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes)) {
            return null;
        }
        ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) requestAttributes;
        return servletRequestAttributes.getRequest();
    }

}
