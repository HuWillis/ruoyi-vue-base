package com.ruoyi.workflow.model.vo;

import com.ruoyi.common.core.KeyValue;
import com.ruoyi.common.validation.InEnum;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.model.enums.BpmAutoApproveTypeEnum;
import com.ruoyi.workflow.model.enums.BpmModelFormTypeEnum;
import com.ruoyi.workflow.model.enums.BpmModelTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * BPM 流程 MetaInfo Response DTO。
 * <p>
 * 主要用于 { Model#setMetaInfo(String)} 的存储
 * <p>
 * 最终，它的字段和
 * {@link com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO}
 * 是一致的
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class BpmModelMetaInfoVO {

    /**
     * 流程图标。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程图标", example = "https://www.iocoder.cn/yudao.jpg")
    @URL(message = "流程图标格式不正确")
    private String icon;

    /**
     * 说明。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程描述", example = "我是描述")
    private String description;

    /**
     * 流程类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @InEnum(BpmModelTypeEnum.class)
    @NotNull(message = "流程类型不能为空")
    private Integer type;

    /**
     * 表单类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @InEnum(BpmModelFormTypeEnum.class)
    @NotNull(message = "表单类型不能为空")
    private Integer formType;
    /**
     * 表单编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单编号", example = "1024")
    private Long formId; // formType 为 NORMAL 使用，必须非空

    /**
     * 自定义表单的提交路径，使用 Vue 的路由地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "自定义表单的提交路径，使用 Vue 的路由地址", example = "/custom/request/create")
    private String formCustomCreatePath; // 表单类型为 CUSTOM 时，必须非空
    /**
     * 自定义表单的查看路径，使用 Vue 的路由地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "自定义表单的查看路径，使用 Vue 的路由地址", example = "/custom/request/view")
    private String formCustomViewPath; // 表单类型为 CUSTOM 时，必须非空

    /**
     * 是否可见。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否可见", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    @NotNull(message = "是否可见不能为空")
    private Boolean visible;

    /**
     * 可发起用户编号数组。
     *
     * @since 1.0.0
     */
    @Schema(description = "可发起用户编号数组", example = "[1,2,3]")
    private List<Long> startUserIds;

    /**
     * 可发起部门编号数组。
     *
     * @since 1.0.0
     */
    @Schema(description = "可发起部门编号数组", example = "[2,4,6]")
    private List<Long> startDeptIds;

    /**
     * 可管理用户编号数组。
     *
     * @since 1.0.0
     */
    @Schema(description = "可管理用户编号数组", requiredMode = Schema.RequiredMode.REQUIRED, example = "[2,4,6]")
    @NotEmpty(message = "可管理用户编号数组不能为空")
    private List<Long> managerUserIds;

    /**
     * 排序值。
     *
     * @since 1.0.0
     */
    @Schema(description = "排序", example = "1")
    private Long sort; // 创建时，后端自动生成

    /**
     * 允许撤销审批中的申请。
     *
     * @since 1.0.0
     */
    @Schema(description = "允许撤销审批中的申请", example = "true")
    private Boolean allowCancelRunningProcess;

    /**
     * 允许允许审批人撤回任务。
     *
     * @since 1.0.0
     */
    @Schema(description = "允许允许审批人撤回任务", example = "false")
    private Boolean allowWithdrawTask;

    /**
     * 流程 ID 规则。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程 ID 规则", example = "{}")
    private ProcessIdRule processIdRule;

    /**
     * 自动去重类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "自动去重类型", example = "1")
    @InEnum(BpmAutoApproveTypeEnum.class)
    private Integer autoApprovalType;

    /**
     * 标题设置。
     *
     * @since 1.0.0
     */
    @Schema(description = "标题设置", example = "{}")
    private TitleSetting titleSetting;

    /**
     * 摘要设置。
     *
     * @since 1.0.0
     */
    @Schema(description = "摘要设置", example = "{}")
    private SummarySetting summarySetting;

    /**
     * 流程前置通知设置。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程前置通知设置", example = "{}")
    private HttpRequestSetting processBeforeTriggerSetting;

    /**
     * 流程后置通知设置。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程后置通知设置", example = "{}")
    private HttpRequestSetting processAfterTriggerSetting;

    /**
     * 任务前置通知设置。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务前置通知设置", example = "{}")
    private HttpRequestSetting taskBeforeTriggerSetting;

    /**
     * 任务后置通知设置。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务后置通知设置", example = "{}")
    private HttpRequestSetting taskAfterTriggerSetting;

    /**
     * 自定义打印模板设置。
     *
     * @since 1.0.0
     */
    @Schema(description = "自定义打印模板设置", example = "{}")
    @Valid
    private PrintTemplateSetting printTemplateSetting;

    /**
     * 流程 ID 规则。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "流程 ID 规则")
    @Data
    @Valid
    public static class ProcessIdRule {

        /**
         * 启用开关。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否启用", example = "false")
        @NotNull(message = "是否启用不能为空")
        private Boolean enable;

        /**
         * 前缀。
         *
         * @since 1.0.0
         */
        @Schema(description = "前缀", example = "XX")
        private String prefix;

        /**
         * 中缀。
         *
         * @since 1.0.0
         */
        @Schema(description = "中缀", example = "20250120")
        private String infix; // 精确到日、精确到时、精确到分、精确到秒

        /**
         * 后缀。
         *
         * @since 1.0.0
         */
        @Schema(description = "后缀", example = "YY")
        private String postfix;

        /**
         * 长度。
         *
         * @since 1.0.0
         */
        @Schema(description = "序列长度", example = "5")
        @NotNull(message = "序列长度不能为空")
        private Integer length;

    }

    /**
     * 标题设置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "标题设置")
    @Data
    @Valid
    public static class TitleSetting {

        /**
         * 启用开关。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否自定义", example = "false")
        @NotNull(message = "是否自定义不能为空")
        private Boolean enable;

        /**
         * 标题。
         *
         * @since 1.0.0
         */
        @Schema(description = "标题", example = "流程标题")
        private String title;

    }

    /**
     * 摘要设置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "摘要设置")
    @Data
    @Valid
    public static class SummarySetting {

        /**
         * 启用开关。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否自定义", example = "false")
        @NotNull(message = "是否自定义不能为空")
        private Boolean enable;

        /**
         * 摘要字段数组。
         *
         * @since 1.0.0
         */
        @Schema(description = "摘要字段数组", example = "[]")
        private List<String> summary;

    }

    /**
     * http 请求通知设置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "http 请求通知设置", example = "{}")
    @Data
    public static class HttpRequestSetting {

        /**
         * 访问地址。
         *
         * @since 1.0.0
         */
        @Schema(description = "请求路径", example = "http://127.0.0.1")
        @NotEmpty(message = "请求 URL 不能为空")
        @URL(message = "请求 URL 格式不正确")
        private String url;

        /**
         * 请求头。
         *
         * @since 1.0.0
         */
        @Schema(description = "请求头参数设置", example = "[]")
        @Valid
        private List<BpmSimpleModelNodeVO.HttpRequestParam> header;

        /**
         * 请求体。
         *
         * @since 1.0.0
         */
        @Schema(description = "请求头参数设置", example = "[]")
        @Valid
        private List<BpmSimpleModelNodeVO.HttpRequestParam> body;

        /**
         * 请求返回处理设置，用于修改流程表单值。
         *
         * <p>
         * key：表示要修改的流程表单字段名(name)
         * value：接口返回的字段名
         *
         * @since 1.0.0
         */
        @Schema(description = "请求返回处理设置", example = "[]")
        private List<KeyValue<String, String>> response;

    }

    /**
     * 自定义打印模板设置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "自定义打印模板设置")
    @Data
    public static class PrintTemplateSetting {

        /**
         * 启用开关。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否自定义打印模板", example = "false")
        @NotNull(message = "是否自定义打印模板不能为空")
        private Boolean enable;

        /**
         * 打印模板。
         *
         * @since 1.0.0
         */
        @Schema(description = "打印模板", example = "<p></p>")
        private String template;

    }

}
