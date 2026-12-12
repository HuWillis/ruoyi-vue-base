package com.ruoyi.workflow.listener.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端BPM 流程监听器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - BPM 流程监听器 Response VO")
@Data
public class BpmProcessListenerRespVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "13089")
    private Long id;

    /**
     * 监听器名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "监听器名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    private String name;

    /**
     * 监听器类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "监听器类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "execution")
    private String type;

    /**
     * 监听器状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "监听器状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    /**
     * 事件对象。
     *
     * @since 1.0.0
     */
    @Schema(description = "监听事件", requiredMode = Schema.RequiredMode.REQUIRED, example = "start")
    private String event;

    /**
     * 监听器值类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "监听器值类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "class")
    private String valueType;

    /**
     * 监听器值。
     *
     * @since 1.0.0
     */
    @Schema(description = "监听器值", requiredMode = Schema.RequiredMode.REQUIRED)
    private String value;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}