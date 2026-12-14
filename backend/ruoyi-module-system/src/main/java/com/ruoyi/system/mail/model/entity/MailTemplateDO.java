package com.ruoyi.system.mail.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 邮件模版持久化对象，映射表 {@code system_mail_template}。
 * <p>
 * 上游版本记录为 2022-03-21。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_mail_template", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
public class MailTemplateDO extends TenantBaseDO {

    /**
     * 主键。
     *
     * @since 1.0.0
     */
    @TableId(value = "mail_template_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long mailTemplateId;
    /**
     * 模版名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 模版编号。
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 发送的邮箱账号编号。
     * <p>
     * 关联 {@link MailAccountDO#getMailAccountId()}
     *
     * @since 1.0.0
     */
    private Long accountId;

    /**
     * 发送人名称。
     *
     * @since 1.0.0
     */
    private String nickname;
    /**
     * 标题。
     *
     * @since 1.0.0
     */
    private String title;
    /**
     * 内容。
     *
     * @since 1.0.0
     */
    private String content;
    /**
     * 参数数组(自动根据内容生成)。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> params;
    /**
     * 状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;

}
