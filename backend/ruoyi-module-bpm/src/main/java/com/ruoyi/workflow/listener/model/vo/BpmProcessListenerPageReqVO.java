package com.ruoyi.workflow.listener.model.vo;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端BPM 流程监听器分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - BPM 流程监听器分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class BpmProcessListenerPageReqVO extends PageParam {

    /**
     * 监听器名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "监听器名字", example = "赵六")
    private String name;

    /**
     * 监听器类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "监听器类型", example = "execution")
    private String type;

    /**
     * 事件对象。
     *
     * @since 1.0.0
     */
    @Schema(description = "监听事件", example = "start")
    private String event;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态", example = "1")
    @InEnum(CommonStatusEnum.class)
    private Integer status;

}