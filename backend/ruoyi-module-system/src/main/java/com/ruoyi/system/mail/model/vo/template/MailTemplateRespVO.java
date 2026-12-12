package com.ruoyi.system.mail.model.vo.template;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端邮件末班。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 邮件末班 Response VO")
@Data
public class MailTemplateRespVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    /**
     * 模版名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "模版名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "测试名字")
    private String name;

    /**
     * 模版编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "模版编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "test")
    private String code;

    /**
     * 发送的邮箱账号编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送的邮箱账号编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long accountId;

    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    @Schema(description = "发送人名称", example = "芋头")
    private String nickname;

    /**
     * 标题。
     *
     * @since 1.0.0
     */
    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "注册成功")
    private String title;

    /**
     * 内容。
     *
     * @since 1.0.0
     */
    @Schema(description = "内容", requiredMode = Schema.RequiredMode.REQUIRED, example = "你好，注册成功啦")
    private String content;

    /**
     * 参数集合。
     *
     * @since 1.0.0
     */
    @Schema(description = "参数数组", example = "name,code")
    private List<String> params;

    /**
     * 状态，参见 CommonStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态，参见 CommonStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "奥特曼")
    private String remark;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
