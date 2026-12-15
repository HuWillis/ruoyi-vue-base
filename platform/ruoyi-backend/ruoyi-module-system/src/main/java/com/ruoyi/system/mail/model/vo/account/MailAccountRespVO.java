package com.ruoyi.system.mail.model.vo.account;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端邮箱账号。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 邮箱账号 Response VO")
@Data
public class MailAccountRespVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    /**
     * 邮箱。
     *
     * @since 1.0.0
     */
    @Schema(description = "邮箱", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyiyuanma@123.com")
    private String mail;

    /**
     * 用户名。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    private String username;

    /**
     * 密码。
     *
     * @since 1.0.0
     */
    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    private String password;

    /**
     * SMTP 服务器域名。
     *
     * @since 1.0.0
     */
    @Schema(description = "SMTP 服务器域名", requiredMode = Schema.RequiredMode.REQUIRED, example = "www.iocoder.cn")
    private String host;

    /**
     * SMTP 服务器端口。
     *
     * @since 1.0.0
     */
    @Schema(description = "SMTP 服务器端口", requiredMode = Schema.RequiredMode.REQUIRED, example = "80")
    private Integer port;

    /**
     * 是否开启 ssl。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否开启 ssl", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean sslEnable;

    /**
     * 是否开启 starttls。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否开启 starttls", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean starttlsEnable;

    /**
     * 超时时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "SMTP 读取超时，单位：毫秒，0 表示不限制", requiredMode = Schema.RequiredMode.REQUIRED, example = "10000")
    private Integer timeout;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
