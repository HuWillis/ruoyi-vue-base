package com.ruoyi.system.mail.model.vo.account;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端邮箱账号分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 邮箱账号分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MailAccountPageReqVO extends PageParam {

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
    @Schema(description = "用户名" , requiredMode = Schema.RequiredMode.REQUIRED , example = "ruoyi")
    private String username;

}
