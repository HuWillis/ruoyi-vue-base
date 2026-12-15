package com.ruoyi.infra.logger.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.apilog.core.enums.OperateTypeEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * API 访问日志，映射表 {@code infra_api_access_log}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("infra_api_access_log")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiAccessLogDO extends TenantBaseDO {

    /**
     * {@link #requestParams} 的最大长度
     *
     * @since 1.0.0
     */
    public static final Integer REQUEST_PARAMS_MAX_LENGTH = 8000;

    /**
     * {@link #resultMsg} 的最大长度
     *
     * @since 1.0.0
     */
    public static final Integer RESULT_MSG_MAX_LENGTH = 512;

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "api_access_log_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long apiAccessLogId;
    /**
     * 链路追踪编号。
     * <p>
     * 一般来说，通过链路追踪编号，可以将访问日志，错误日志，链路追踪日志，logger 打印日志等，结合在一起，从而进行排错。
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
     * <p>
     * 枚举 {@link UserTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer userType;
    /**
     * 应用名。
     * <p>
     * 目前读取 `spring.application.name` 配置项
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
    private String userIp;
    /**
     * 浏览器 UA。
     *
     * @since 1.0.0
     */
    private String userAgent;

    // ========== 执行相关字段 ==========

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
     * 枚举 {@link OperateTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer operateType;

    /**
     * 开始请求时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime beginTime;
    /**
     * 结束请求时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime endTime;
    /**
     * 执行时长，单位：毫秒。
     *
     * @since 1.0.0
     */
    private Integer duration;

    /**
     * 结果码。
     * <p>
     * 目前使用的 {@link CommonResult#getCode()} 属性
     *
     * @since 1.0.0
     */
    private Integer resultCode;
    /**
     * 结果提示。
     * <p>
     * 目前使用的 {@link CommonResult#getMsg()} 属性
     *
     * @since 1.0.0
     */
    private String resultMsg;

}
