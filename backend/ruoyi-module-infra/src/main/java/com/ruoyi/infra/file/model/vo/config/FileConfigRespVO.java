package com.ruoyi.infra.file.model.vo.config;

import com.ruoyi.infra.file.storage.client.FileClientConfig;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端文件配置。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 文件配置 Response VO")
@Data
public class FileConfigRespVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    /**
     * 配置名。
     *
     * @since 1.0.0
     */
    @Schema(description = "配置名", requiredMode = Schema.RequiredMode.REQUIRED, example = "S3 - 阿里云")
    private String name;

    /**
     * 存储器，参见 FileStorageEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "存储器，参见 FileStorageEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer storage;

    /**
     * 是否为主配置。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否为主配置", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    private Boolean master;

    /**
     * 配置项。
     *
     * @since 1.0.0
     */
    @Schema(description = "存储配置", requiredMode = Schema.RequiredMode.REQUIRED)
    private FileClientConfig config;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "我是备注")
    private String remark;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
