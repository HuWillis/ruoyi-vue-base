package com.ruoyi.system.notify.model.entity;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.system.mail.model.entity.MailTemplateDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

/**
 * 站内信持久化对象，映射表 {@code system_notify_message}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_notify_message", autoResultMap = true)
@KeySequence("system_notify_message_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotifyMessageDO extends BaseDO {

    /**
     * 站内信编号，自增。
     *
     * @since 1.0.0
     */
    @TableId
    private Long id;
    /**
     * 用户编号。
     *
     * 关联 MemberUserDO 的 id 字段、或者 AdminUserDO 的 id 字段
     *
     * @since 1.0.0
     */
    private Long userId;
    /**
     * 用户类型。
     *
     * 枚举 {@link UserTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer userType;

    // ========= 模板相关字段 =========

    /**
     * 模版编号。
     *
     * 关联 {@link NotifyTemplateDO#getId()}
     *
     * @since 1.0.0
     */
    private Long templateId;
    /**
     * 模版编码。
     *
     * 关联 {@link NotifyTemplateDO#getCode()}
     *
     * @since 1.0.0
     */
    private String templateCode;
    /**
     * 模版类型。
     *
     * 冗余 {@link NotifyTemplateDO#getType()}
     *
     * @since 1.0.0
     */
    private Integer templateType;
    /**
     * 模版发送人名称。
     *
     * 冗余 {@link NotifyTemplateDO#getNickname()}
     *
     * @since 1.0.0
     */
    private String templateNickname;
    /**
     * 模版内容。
     *
     * 基于 {@link NotifyTemplateDO#getContent()} 格式化后的内容
     *
     * @since 1.0.0
     */
    private String templateContent;
    /**
     * 模版参数。
     *
     * 基于 {@link NotifyTemplateDO#getParams()} 输入后的参数
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> templateParams;

    // ========= 读取相关字段 =========

    /**
     * 是否已读。
     *
     * @since 1.0.0
     */
    private Boolean readStatus;
    /**
     * 阅读时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime readTime;

}
