package com.ruoyi.infra.logger.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.infra.logger.model.enums.ApiErrorLogProcessStatusEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * API 异常数据，映射表 {@code infra_api_error_log}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("infra_api_error_log")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiErrorLogDO extends TenantBaseDO {

    /**
     * {@link #requestParams} 的最大长度
     *
     * @since 1.0.0
     */
    public static final Integer REQUEST_PARAMS_MAX_LENGTH = 8000;

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "api_error_log_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long apiErrorLogId;
    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 链路追踪编号。
     * <p>
     * 一般来说，通过链路追踪编号，可以将访问日志，错误日志，链路追踪日志，logger 打印日志等，结合在一起，从而进行排错。
     *
     * @since 1.0.0
     */
    private String traceId;
    /**
     * 用户类型。
     * <p>
     * 枚举 {@link UserTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer userType;
    /**
     * 应用名。
     * <p>
     * 目前读取 spring.application.name
     *
     * @since 1.0.0
     */
    private String applicationName;

    // ========== 请求相关字段 ==========

    /**
     * 请求方法名。
     *
     * @since 1.0.0
     */
    private String requestMethod;
    /**
     * 访问地址。
     *
     * @since 1.0.0
     */
    private String requestUrl;
    /**
     * 请求参数。
     * <p>
     * query: Query String
     * body: Quest Body
     *
     * @since 1.0.0
     */
    private String requestParams;
    /**
     * 用户 IP。
     *
     * @since 1.0.0
     */
    private String userIp;
    /**
     * 浏览器 UA。
     *
     * @since 1.0.0
     */
    private String userAgent;

    // ========== 异常相关字段 ==========

    /**
     * 异常发生时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime exceptionTime;
    /**
     * 异常名。
     * <p>
     * {@link Throwable#getClass()} 的类全名
     *
     * @since 1.0.0
     */
    private String exceptionName;
    /**
     * 异常导致的消息。
     * <p>
     * {@link cn.hutool.core.exceptions.ExceptionUtil#getMessage(Throwable)}
     *
     * @since 1.0.0
     */
    private String exceptionMessage;
    /**
     * 异常导致的根消息。
     * <p>
     * {@link cn.hutool.core.exceptions.ExceptionUtil#getRootCauseMessage(Throwable)}
     *
     * @since 1.0.0
     */
    private String exceptionRootCauseMessage;
    /**
     * 异常的栈轨迹。
     * <p>
     * {@link org.apache.commons.lang3.exception.ExceptionUtils#getStackTrace(Throwable)}
     *
     * @since 1.0.0
     */
    private String exceptionStackTrace;
    /**
     * 异常发生的类全名。
     * <p>
     * {@link StackTraceElement#getClassName()}
     *
     * @since 1.0.0
     */
    private String exceptionClassName;
    /**
     * 异常发生的类文件。
     * <p>
     * {@link StackTraceElement#getFileName()}
     *
     * @since 1.0.0
     */
    private String exceptionFileName;
    /**
     * 异常发生的方法名。
     * <p>
     * {@link StackTraceElement#getMethodName()}
     *
     * @since 1.0.0
     */
    private String exceptionMethodName;
    /**
     * 异常发生的方法所在行。
     * <p>
     * {@link StackTraceElement#getLineNumber()}
     *
     * @since 1.0.0
     */
    private Integer exceptionLineNumber;

    // ========== 处理相关字段 ==========

    /**
     * 处理状态。
     * <p>
     * 枚举 {@link ApiErrorLogProcessStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer processStatus;
    /**
     * 处理时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime processTime;
    /**
     * 处理用户编号。
     * <p>
     * 关联管理员用户主键 user_id。
     *
     * @since 1.0.0
     */
    private Long processUserId;

}
