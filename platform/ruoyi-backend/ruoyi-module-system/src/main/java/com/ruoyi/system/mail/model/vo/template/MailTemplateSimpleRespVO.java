package com.ruoyi.system.mail.model.vo.template;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端邮件模版的精简。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 邮件模版的精简 Response VO")
@Data
public class MailTemplateSimpleRespVO {

    /**
     * 模版编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "模版编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    /**
     * 模版名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "模版名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "哒哒哒")
    private String name;

    /**
     * 模版编码。
     *
     * @since 1.0.0
     */
    @Schema(description = "模版编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "mail_001")
    private String code;

}
