package com.ruoyi.infra.codegen.model.vo;

import com.ruoyi.infra.codegen.model.vo.column.CodegenColumnRespVO;
import com.ruoyi.infra.codegen.model.vo.table.CodegenTableRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 管理端代码生成表和字段的明细。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 代码生成表和字段的明细 Response VO")
@Data
public class CodegenDetailRespVO {

    /**
     * 表信息。
     *
     * @since 1.0.0
     */
    @Schema(description = "表定义")
    private CodegenTableRespVO table;

    /**
     * 字段定义。
     *
     * @since 1.0.0
     */
    @Schema(description = "字段定义")
    private List<CodegenColumnRespVO> columns;

}
