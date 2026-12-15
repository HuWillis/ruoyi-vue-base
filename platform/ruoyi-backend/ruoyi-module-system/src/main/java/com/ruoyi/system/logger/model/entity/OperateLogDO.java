package com.ruoyi.system.logger.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志表，映射表 {@code system_operate_log}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_operate_log", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class OperateLogDO extends TenantBaseDO {

    /**
     * 日志主键。
     *
     * @since 1.0.0
     */
    @TableId(value = "operate_log_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long operateLogId;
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
     * <p>
     * 关联 MemberUserDO 的 id 属性，或者 AdminUserDO 的 id 属性
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 用户类型。
     * <p>
     * 关联 {@link  UserTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer userType;
    /**
     * 操作模块类型。
     *
     * @since 1.0.0
     */
    private String type;
    /**
     * 操作名。
     *
     * @since 1.0.0
     */
    private String subType;
    /**
     * 操作模块业务编号。
     *
     * @since 1.0.0
     */
    private Long bizId;
    /**
     * 日志内容，记录整个操作的明细。
     * <p>
     * 例如，修改编号为 1 的用户信息，将性别从男改成女，将姓名从芋道改成源码。
     *
     * @since 1.0.0
     */
    private String action;
    /**
     * 拓展字段，有些复杂的业务，需要记录一些字段 ( JSON 格式 )。
     * <p>
     * 例如，记录订单编号，{ orderId: "1"}
     *
     * @since 1.0.0
     */
    private String extra;

    /**
     * 请求方法名。
     *
     * @since 1.0.0
     */
    private String requestMethod;
    /**
     * 请求地址。
     *
     * @since 1.0.0
     */
    private String requestUrl;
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

}
