package com.ruoyi.infra.codegen.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理后台 - 代码生成预览 Response VO，注意，每个文件都是一个该对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 代码生成预览 Response VO，注意，每个文件都是一个该对象")
@Data
public class CodegenPreviewRespVO {

    /**
     * 文件路径。
     *
     * @since 1.0.0
     */
    @Schema(description = "文件路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "java/com/ruoyi/adminserver/modules/system/controller/test/SysTestDemoController.java")
    private String filePath;

    /**
     * 代码。
     *
     * @since 1.0.0
     */
    @Schema(description = "代码", requiredMode = Schema.RequiredMode.REQUIRED, example = "Hello World")
    private String code;

}
