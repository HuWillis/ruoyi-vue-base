package com.ruoyi.framework.apilog.spi.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * API 访问日志。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class ApiAccessLogCreateReqDTO {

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
    private String requestParams;
    /**
     * 响应结果。
     *
     * @since 1.0.0
     */
    private String responseBody;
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
     * 操作模块。
     *
     * @since 1.0.0
     */
    private String operateModule;
    /**
     * 操作名。
     *
     * @since 1.0.0
     */
    private String operateName;
    /**
     * 操作分类。
     * <p>
     * 枚举，参见 OperateTypeEnum 类
     *
     * @since 1.0.0
     */
    private Integer operateType;

    /**
     * 开始请求时间。
     *
     * @since 1.0.0
     */
    @NotNull(message = "开始请求时间不能为空")
    private LocalDateTime beginTime;
    /**
     * 结束请求时间。
     *
     * @since 1.0.0
     */
    @NotNull(message = "结束请求时间不能为空")
    private LocalDateTime endTime;
    /**
     * 执行时长，单位：毫秒。
     *
     * @since 1.0.0
     */
    @NotNull(message = "执行时长不能为空")
    private Integer duration;
    /**
     * 结果码。
     *
     * @since 1.0.0
     */
    @NotNull(message = "错误码不能为空")
    private Integer resultCode;
    /**
     * 结果提示。
     *
     * @since 1.0.0
     */
    private String resultMsg;

}
