package com.ruoyi.infra.file.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理后台 - 文件 Response VO,不返回 content 字段，太大。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 文件 Response VO,不返回 content 字段，太大")
@Data
public class FileRespVO {

    /**
     * 文件编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    /**
     * 配置编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "配置编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "11")
    private Long configId;

    /**
     * 路径。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi.jpg")
    private String path;

    /**
     * 原文件名。
     *
     * @since 1.0.0
     */
    @Schema(description = "原文件名", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi.jpg")
    private String name;

    /**
     * 访问地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件 URL", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn/yudao.jpg")
    private String url;

    /**
     * 文件MIME类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件MIME类型", example = "application/octet-stream")
    private String type;

    /**
     * 大小。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件大小", example = "2048", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long size;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
