package com.ruoyi.system.sms.model.entity;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.system.sms.model.enums.SmsReceiveStatusEnum;
import com.ruoyi.system.sms.model.enums.SmsSendStatusEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 短信日志持久化对象，映射表 {@code system_sms_log}。
 * <p>
 * 上游版本记录为 2021-01-25。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_sms_log", autoResultMap = true)
@KeySequence("system_sms_log_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TenantIgnore
public class SmsLogDO extends BaseDO {

    /**
     * 自增编号。
     *
     * @since 1.0.0
     */
    private Long id;

    // ========= 渠道相关字段 =========

    /**
     * 短信渠道编号。
     * <p>
     * 关联 {@link SmsChannelDO#getId()}
     *
     * @since 1.0.0
     */
    private Long channelId;
    /**
     * 短信渠道编码。
     * <p>
     * 冗余 {@link SmsChannelDO#getCode()}
     *
     * @since 1.0.0
     */
    private String channelCode;

    // ========= 模板相关字段 =========

    /**
     * 模板编号。
     * <p>
     * 关联 {@link SmsTemplateDO#getId()}
     *
     * @since 1.0.0
     */
    private Long templateId;
    /**
     * 模板编码。
     * <p>
     * 冗余 {@link SmsTemplateDO#getCode()}
     *
     * @since 1.0.0
     */
    private String templateCode;
    /**
     * 短信类型。
     * <p>
     * 冗余 {@link SmsTemplateDO#getType()}
     *
     * @since 1.0.0
     */
    private Integer templateType;
    /**
     * 基于 {@link SmsTemplateDO#getContent()} 格式化后的内容。
     *
     * @since 1.0.0
     */
    private String templateContent;
    /**
     * 基于 {@link SmsTemplateDO#getParams()} 输入后的参数。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> templateParams;
    /**
     * 短信 API 的模板编号。
     * <p>
     * 冗余 {@link SmsTemplateDO#getApiTemplateId()}
     *
     * @since 1.0.0
     */
    private String apiTemplateId;

    // ========= 手机相关字段 =========

    /**
     * 手机号。
     *
     * @since 1.0.0
     */
    private String mobile;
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

    // ========= 发送相关字段 =========

    /**
     * 发送状态。
     * <p>
     * 枚举 {@link SmsSendStatusEnum}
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
     * 短信 API 发送结果的编码。
     * <p>
     * 由于第三方的错误码可能是字符串，所以使用 String 类型
     *
     * @since 1.0.0
     */
    private String apiSendCode;
    /**
     * 短信 API 发送失败的提示。
     *
     * @since 1.0.0
     */
    private String apiSendMsg;
    /**
     * 短信 API 发送返回的唯一请求 ID。
     * <p>
     * 用于和短信 API 进行定位于排错
     *
     * @since 1.0.0
     */
    private String apiRequestId;
    /**
     * 短信 API 发送返回的序号。
     * <p>
     * 用于和短信 API 平台的发送记录关联
     *
     * @since 1.0.0
     */
    private String apiSerialNo;

    // ========= 接收相关字段 =========

    /**
     * 接收状态。
     * <p>
     * 枚举 {@link SmsReceiveStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer receiveStatus;
    /**
     * 接收时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime receiveTime;
    /**
     * 短信 API 接收结果的编码。
     *
     * @since 1.0.0
     */
    private String apiReceiveCode;
    /**
     * 短信 API 接收结果的提示。
     *
     * @since 1.0.0
     */
    private String apiReceiveMsg;

}
