package com.ruoyi.system.mail.model.vo.account;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 管理端邮箱账号创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 邮箱账号创建/修改 Request VO")
@Data
public class MailAccountSaveReqVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", example = "1024")
    private Long id;

    /**
     * 邮箱。
     *
     * @since 1.0.0
     */
    @Schema(description = "邮箱", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyiyuanma@123.com")
    @NotNull(message = "邮箱不能为空")
    @Email(message = "必须是 Email 格式")
    private String mail;

    /**
     * 用户名。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    @NotNull(message = "用户名不能为空")
    private String username;

    /**
     * 密码。
     *
     * @since 1.0.0
     */
    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    @NotNull(message = "密码必填")
    private String password;

    /**
     * SMTP 服务器域名。
     *
     * @since 1.0.0
     */
    @Schema(description = "SMTP 服务器域名", requiredMode = Schema.RequiredMode.REQUIRED, example = "www.iocoder.cn")
    @NotNull(message = "SMTP 服务器域名不能为空")
    private String host;

    /**
     * SMTP 服务器端口。
     *
     * @since 1.0.0
     */
    @Schema(description = "SMTP 服务器端口", requiredMode = Schema.RequiredMode.REQUIRED, example = "80")
    @NotNull(message = "SMTP 服务器端口不能为空")
    private Integer port;

    /**
     * 是否开启 ssl。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否开启 ssl", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    @NotNull(message = "是否开启 ssl 必填")
    private Boolean sslEnable;

    /**
     * 是否开启 starttls。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否开启 starttls", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    @NotNull(message = "是否开启 starttls 必填")
    private Boolean starttlsEnable;

    /**
     * 超时时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "SMTP 读取超时，单位：毫秒，0 表示不限制", requiredMode = Schema.RequiredMode.REQUIRED, example = "10000")
    @NotNull(message = "SMTP 读取超时不能为空")
    @Min(value = 0, message = "SMTP 读取超时不能小于 0")
    @Max(value = 65535, message = "SMTP 读取超时不能大于 65535")
    private Integer timeout;

}
