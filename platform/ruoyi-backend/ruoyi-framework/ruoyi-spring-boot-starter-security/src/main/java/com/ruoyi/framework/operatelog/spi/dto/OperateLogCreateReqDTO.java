package com.ruoyi.framework.operatelog.spi.dto;

import com.ruoyi.common.enums.UserTypeEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 系统操作日志 Create Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class OperateLogCreateReqDTO {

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
    @NotNull(message = "用户编号不能为空")
    private Long userId;
    /**
     * 用户类型。
     * <p>
     * 关联 {@link  UserTypeEnum}
     *
     * @since 1.0.0
     */
    @NotNull(message = "用户类型不能为空")
    private Integer userType;
    /**
     * 操作模块类型。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "操作模块类型不能为空")
    private String type;
    /**
     * 操作名。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "操作名不能为空")
    private String subType;
    /**
     * 操作模块业务编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "操作模块业务编号不能为空")
    private Long bizId;
    /**
     * 操作内容，记录整个操作的明细。
     * <p>
     * 例如，修改编号为 1 的用户信息，将性别从男改成女，将姓名从芋道改成源码。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "操作内容不能为空")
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
    @NotEmpty(message = "请求方法名不能为空")
    private String requestMethod;
    /**
     * 请求地址。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "请求地址不能为空")
    private String requestUrl;
    /**
     * 用户 IP。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "用户 IP 不能为空")
    private String userIp;
    /**
     * 浏览器 UA。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "浏览器 UA 不能为空")
    private String userAgent;

}
