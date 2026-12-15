package com.ruoyi.system.mail.model.vo.log;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 管理端邮件日志。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 邮件日志 Response VO")
@Data
public class MailLogRespVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "31020")
    private Long id;

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", example = "30883")
    private Long userId;

    /**
     * 用户类型，参见 UserTypeEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户类型，参见 UserTypeEnum 枚举", example = "2")
    private Byte userType;

    /**
     * 接收邮箱地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "接收邮箱地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "user1@example.com, user2@example.com")
    private List<String> toMails;

    /**
     * 抄送邮箱地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "抄送邮箱地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "user3@example.com, user4@example.com")
    private List<String> ccMails;

    /**
     * 密送邮箱地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "密送邮箱地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "user5@example.com, user6@example.com")
    private List<String> bccMails;

    /**
     * 邮箱账号编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "邮箱账号编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "18107")
    private Long accountId;

    /**
     * 发送邮箱地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送邮箱地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "85757@qq.com")
    private String fromMail;

    /**
     * 模板编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "5678")
    private Long templateId;

    /**
     * 模板编码。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "test_01")
    private String templateCode;

    /**
     * 模版发送人名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "模版发送人名称", example = "李四")
    private String templateNickname;

    /**
     * 邮件标题。
     *
     * @since 1.0.0
     */
    @Schema(description = "邮件标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "测试标题")
    private String templateTitle;

    /**
     * 邮件内容。
     *
     * @since 1.0.0
     */
    @Schema(description = "邮件内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "测试内容")
    private String templateContent;

    /**
     * 模板参数。
     *
     * @since 1.0.0
     */
    @Schema(description = "邮件参数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, Object> templateParams;

    /**
     * 发送状态，参见 MailSendStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送状态，参见 MailSendStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Byte sendStatus;

    /**
     * 发送时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送时间")
    private LocalDateTime sendTime;

    /**
     * 发送返回的消息 ID。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送返回的消息 ID", example = "28568")
    private String sendMessageId;

    /**
     * 发送异常。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送异常")
    private String sendException;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
