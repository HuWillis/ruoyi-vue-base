package com.ruoyi.system.mail.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * 邮件发送 Request DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class MailSendSingleToUserReqDTO {

    /**
     * 用户编号。
     * <p>
     * 如果非空，则加载对应用户的邮箱，添加到 {@link #toMails} 中
     *
     * @since 1.0.0
     */
    private Long userId;

    /**
     * 收件邮箱。
     *
     * @since 1.0.0
     */
    private List<@Email String> toMails;
    /**
     * 抄送邮箱。
     *
     * @since 1.0.0
     */
    private List<@Email String> ccMails;
    /**
     * 密送邮箱。
     *
     * @since 1.0.0
     */
    private List<@Email String> bccMails;


    /**
     * 邮件模板编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "邮件模板编号不能为空")
    private String templateCode;
    /**
     * 邮件模板参数。
     *
     * @since 1.0.0
     */
    private Map<String, Object> templateParams;

    /**
     * 附件。
     *
     * @since 1.0.0
     */
    private File[] attachments;

}
