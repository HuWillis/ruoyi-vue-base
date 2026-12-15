package com.ruoyi.workflow.instance.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 管理端流程实例的打印数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程实例的打印数据 Response VO")
@Data
public class BpmProcessPrintDataRespVO {

    /**
     * 流程实例。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例数据")
    private BpmProcessInstanceRespVO processInstance;

    /**
     * 是否开启自定义打印模板。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否开启自定义打印模板", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean printTemplateEnable;

    /**
     * 自定义打印模板 HTML。
     *
     * @since 1.0.0
     */
    @Schema(description = "自定义打印模板 HTML")
    private String printTemplateHtml;

    /**
     * 审批任务列表。
     *
     * @since 1.0.0
     */
    @Schema(description = "审批任务列表")
    private List<Task> tasks;

    /**
     * 流程任务。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "流程任务")
    @Data
    public static class Task {

        /**
         * 流程任务的编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "流程任务的编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        private String id;

        /**
         * 任务名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
        private String name;

        /**
         * 签名 URL。
         *
         * @since 1.0.0
         */
        @Schema(description = "签名 URL", example = "https://www.iocoder.cn/sign.png")
        private String signPicUrl;

        /**
         * 说明。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务描述", requiredMode = Schema.RequiredMode.REQUIRED)
        private String description; // 该字段由后端拼接

    }

}
