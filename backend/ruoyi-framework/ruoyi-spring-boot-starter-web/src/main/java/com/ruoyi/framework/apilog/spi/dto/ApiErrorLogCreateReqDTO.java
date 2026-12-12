package com.ruoyi.framework.apilog.spi.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * API 错误日志。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class ApiErrorLogCreateReqDTO {

    /**
     * 链路编号。
     *
     * @since 1.0.0
     */
    private String traceId;
    /**
     * 账号编号。
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 用户类型。
     *
     * @since 1.0.0
     */
    private Integer userType;
    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    @NotNull(message = "应用名不能为空")
    private String applicationName;

    /**
     * 请求方法名。
     *
     * @since 1.0.0
     */
    @NotNull(message = "http 请求方法不能为空")
    private String requestMethod;
    /**
     * 访问地址。
     *
     * @since 1.0.0
     */
    @NotNull(message = "访问地址不能为空")
    private String requestUrl;
    /**
     * 请求参数。
     *
     * @since 1.0.0
     */
    @NotNull(message = "请求参数不能为空")
    private String requestParams;
    /**
     * 用户 IP。
     *
     * @since 1.0.0
     */
    @NotNull(message = "ip 不能为空")
    private String userIp;
    /**
     * 浏览器 UA。
     *
     * @since 1.0.0
     */
    @NotNull(message = "User-Agent 不能为空")
    private String userAgent;

    /**
     * 异常时间。
     *
     * @since 1.0.0
     */
    @NotNull(message = "异常时间不能为空")
    private LocalDateTime exceptionTime;
    /**
     * 异常名。
     *
     * @since 1.0.0
     */
    @NotNull(message = "异常名不能为空")
    private String exceptionName;
    /**
     * 异常发生的类全名。
     *
     * @since 1.0.0
     */
    @NotNull(message = "异常发生的类全名不能为空")
    private String exceptionClassName;
    /**
     * 异常发生的类文件。
     *
     * @since 1.0.0
     */
    @NotNull(message = "异常发生的类文件不能为空")
    private String exceptionFileName;
    /**
     * 异常发生的方法名。
     *
     * @since 1.0.0
     */
    @NotNull(message = "异常发生的方法名不能为空")
    private String exceptionMethodName;
    /**
     * 异常发生的方法所在行。
     *
     * @since 1.0.0
     */
    @NotNull(message = "异常发生的方法所在行不能为空")
    private Integer exceptionLineNumber;
    /**
     * 异常的栈轨迹异常的栈轨迹。
     *
     * @since 1.0.0
     */
    @NotNull(message = "异常的栈轨迹不能为空")
    private String exceptionStackTrace;
    /**
     * 异常导致的根消息。
     *
     * @since 1.0.0
     */
    @NotNull(message = "异常导致的根消息不能为空")
    private String exceptionRootCauseMessage;
    /**
     * 异常导致的消息。
     *
     * @since 1.0.0
     */
    @NotNull(message = "异常导致的消息不能为空")
    private String exceptionMessage;


}
