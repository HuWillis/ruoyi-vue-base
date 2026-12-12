package com.ruoyi.infra.sse.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端SSE 演示消息发送。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - SSE 演示消息发送 Request VO")
@Data
public class SseDemoSendReqVO {

    /**
     * 接收人编号，为空时发送给所有管理员。
     *
     * @since 1.0.0
     */
    @Schema(description = "接收人编号，为空时发送给所有管理员", example = "1")
    private Long toUserId;

    /**
     * 文本。
     *
     * @since 1.0.0
     */
    @Schema(description = "消息内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "你好，SSE")
    @NotEmpty(message = "消息内容不能为空")
    @Size(max = 500, message = "消息内容不能超过 500 个字符")
    private String text;

}
