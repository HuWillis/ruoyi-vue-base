package com.ruoyi.system.logger.api.dto;

import org.dromara.core.trans.anno.Trans;
import org.dromara.core.trans.constant.TransType;
import org.dromara.core.trans.vo.VO;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统操作日志 Resp DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class OperateLogRespDTO implements VO {

    /**
     * 日志编号。
     *
     * @since 1.0.0
     */
    private Long id;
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
    @Trans(type = TransType.SIMPLE, targetClassName = "com.ruoyi.system.user.model.entity.AdminUserDO",
            fields = "nickname", ref = "userName")
    private Long userId;
    /**
     * 用户名称。
     *
     * @since 1.0.0
     */
    private String userName;
    /**
     * 用户类型。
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
     * 操作内容。
     *
     * @since 1.0.0
     */
    private String action;
    /**
     * 拓展字段。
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

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime createTime;

}
