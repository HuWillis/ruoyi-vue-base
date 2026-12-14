package com.ruoyi.system.mail.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.framework.mybatis.core.type.StringListTypeHandler;
import com.ruoyi.system.mail.model.enums.MailSendStatusEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 邮箱日志持久化对象，映射表 {@code system_mail_log}。
 * <p>
 * 记录每一次邮件的发送
 * <p>
 * 上游版本记录为 2022-03-21。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_mail_log", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MailLogDO extends TenantBaseDO implements Serializable {

    /**
     * 日志编号，自增。
     *
     * @since 1.0.0
     */
    @TableId(value = "mail_log_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long mailLogId;

    /**
     * 用户编码。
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
     * 接收邮箱地址。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> toMails;
    /**
     * 接收邮箱地址。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> ccMails;
    /**
     * 密送邮箱地址。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> bccMails;

    /**
     * 邮箱账号编号。
     * <p>
     * 关联 {@link MailAccountDO#getMailAccountId()}
     *
     * @since 1.0.0
     */
    private Long accountId;
    /**
     * 发送邮箱地址。
     * <p>
     * 冗余 {@link MailAccountDO#getMail()}
     *
     * @since 1.0.0
     */
    private String fromMail;

    // ========= 模板相关字段 =========
    /**
     * 模版编号。
     * <p>
     * 关联 {@link MailTemplateDO#getMailTemplateId()}
     *
     * @since 1.0.0
     */
    private Long templateId;
    /**
     * 模版编码。
     * <p>
     * 冗余 {@link MailTemplateDO#getCode()}
     *
     * @since 1.0.0
     */
    private String templateCode;
    /**
     * 模版发送人名称。
     * <p>
     * 冗余 {@link MailTemplateDO#getNickname()}
     *
     * @since 1.0.0
     */
    private String templateNickname;
    /**
     * 模版标题。
     *
     * @since 1.0.0
     */
    private String templateTitle;
    /**
     * 模版内容。
     * <p>
     * 基于 {@link MailTemplateDO#getContent()} 格式化后的内容
     *
     * @since 1.0.0
     */
    private String templateContent;
    /**
     * 模版参数。
     * <p>
     * 基于 {@link MailTemplateDO#getParams()} 输入后的参数
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> templateParams;

    // ========= 发送相关字段 =========
    /**
     * 发送状态。
     * <p>
     * 枚举 {@link MailSendStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer sendStatus;
    /**
     * 发送时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime sendTime;
    /**
     * 发送返回的消息 ID。
     *
     * @since 1.0.0
     */
    private String sendMessageId;
    /**
     * 发送异常。
     *
     * @since 1.0.0
     */
    private String sendException;

}
