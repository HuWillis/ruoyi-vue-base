package com.ruoyi.infra.sse.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端SSE 配置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - SSE 配置 Response VO")
@Data
public class SseConfigRespVO {

    /**
     * SSE 是否开启。
     *
     * @since 1.0.0
     */
    @Schema(description = "SSE 是否开启", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
    private Boolean sseEnabled;

    /**
     * SSE 接口路径前缀。
     *
     * @since 1.0.0
     */
    @Schema(description = "SSE 接口路径前缀", example = "/infra/sse")
    private String ssePath;

    /**
     * SSE 心跳间隔，单位：毫秒。
     *
     * @since 1.0.0
     */
    @Schema(description = "SSE 心跳间隔，单位：毫秒", example = "25000")
    private Long sseHeartbeatInterval;

    /**
     * SSE 重连间隔，单位：毫秒。
     *
     * @since 1.0.0
     */
    @Schema(description = "SSE 重连间隔，单位：毫秒", example = "5000")
    private Long sseRetryInterval;

    /**
     * WebSocket 是否开启，通知推送弹窗选择推送方式使用。
     *
     * @since 1.0.0
     */
    @Schema(description = "WebSocket 是否开启，通知推送弹窗选择推送方式使用", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean websocketEnabled;

}
