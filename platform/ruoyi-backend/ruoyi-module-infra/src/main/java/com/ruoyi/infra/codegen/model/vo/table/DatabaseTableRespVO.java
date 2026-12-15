package com.ruoyi.infra.codegen.model.vo.table;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端数据库的表定义。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 数据库的表定义 Response VO")
@Data
public class DatabaseTableRespVO {

    /**
     * 表名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "表名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "yuanma")
    private String name;

    /**
     * 备注内容。
     *
     * @since 1.0.0
     */
    @Schema(description = "表描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道源码")
    private String comment;

}
