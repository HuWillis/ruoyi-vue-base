package com.ruoyi.infra.file.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端文件创建。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 文件创建 Request VO")
@Data
public class FileCreateReqVO {

    /**
     * 配置编号。
     *
     * @since 1.0.0
     */
    @NotNull(message = "文件配置编号不能为空")
    @Schema(description = "文件配置编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "11")
    private Long configId;

    /**
     * 路径。
     *
     * @since 1.0.0
     */
    @NotNull(message = "文件路径不能为空")
    @Schema(description = "文件路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi.jpg")
    private String path;

    /**
     * 原文件名。
     *
     * @since 1.0.0
     */
    @NotNull(message = "原文件名不能为空")
    @Schema(description = "原文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi.jpg")
    private String name;

    /**
     * 访问地址。
     *
     * @since 1.0.0
     */
    @NotNull(message = "文件 URL不能为空")
    @Schema(description = "文件 URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn/yudao.jpg")
    private String url;

    /**
     * 文件 MIME 类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件 MIME 类型", example = "application/octet-stream")
    private String type;

    /**
     * 大小。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件大小", example = "2048", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long size;

}
