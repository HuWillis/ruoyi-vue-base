package com.ruoyi.system.logger.api.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 登录日志创建 Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class LoginLogCreateReqDTO {

    /**
     * 日志类型。
     *
     * @since 1.0.0
     */
    @NotNull(message = "日志类型不能为空")
    private Integer logType;
    /**
     * 链路追踪编号。
     *
     * @since 1.0.0
     */
    private String traceId;

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 用户类型。
     *
     * @since 1.0.0
     */
    @NotNull(message = "用户类型不能为空")
    private Integer userType;
    /**
     * 用户账号。
     *
     * 不再强制校验 username 非空，因为 Member 社交登录时，此时暂时没有 username(mobile）！
     *
     * @since 1.0.0
     */
    private String username;

    /**
     * 登录结果。
     *
     * @since 1.0.0
     */
    @NotNull(message = "登录结果不能为空")
    private Integer result;

    /**
     * 用户 IP。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "用户 IP 不能为空")
    private String userIp;
    /**
     * 浏览器 UserAgent。
     *
     * 允许空，原因：Job 过期登出时，是无法传递 UserAgent 的
     *
     * @since 1.0.0
     */
    private String userAgent;

}
