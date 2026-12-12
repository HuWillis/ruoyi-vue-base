package com.ruoyi.system.sms.model.vo.template;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 管理端短信模板创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 短信模板创建/修改 Request VO")
@Data
public class SmsTemplateSaveReqVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", example = "1024")
    private Long id;

    /**
     * 短信类型，参见 SmsTemplateTypeEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信类型，参见 SmsTemplateTypeEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "短信类型不能为空")
    private Integer type;

    /**
     * 开启状态，参见 CommonStatusEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "开启状态，参见 CommonStatusEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "开启状态不能为空")
    private Integer status;

    /**
     * 模板编码。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "test_01")
    @NotNull(message = "模板编码不能为空")
    private String code;

    /**
     * 模板名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    @NotNull(message = "模板名称不能为空")
    private String name;

    /**
     * 模板内容。
     *
     * @since 1.0.0
     */
    @Schema(description = "模板内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "你好，{name}。你长的太{like}啦！")
    @NotNull(message = "模板内容不能为空")
    private String content;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "哈哈哈")
    private String remark;

    /**
     * 短信 API 的模板编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信 API 的模板编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "4383920")
    @NotNull(message = "短信 API 的模板编号不能为空")
    private String apiTemplateId;

    /**
     * 渠道编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "短信渠道编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "短信渠道编号不能为空")
    private Long channelId;

}
