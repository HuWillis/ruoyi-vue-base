package com.ruoyi.infra.codegen.model.vo;

import com.ruoyi.infra.codegen.model.vo.column.CodegenColumnSaveReqVO;
import com.ruoyi.infra.codegen.model.vo.table.CodegenTableSaveReqVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 管理端代码生成表和字段的修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 代码生成表和字段的修改 Request VO")
@Data
public class CodegenUpdateReqVO {

    /**
     * 表信息。
     *
     * @since 1.0.0
     */
    @Valid // 校验内嵌的字段
    @NotNull(message = "表定义不能为空")
    private CodegenTableSaveReqVO table;

    /**
     * 列。
     *
     * @since 1.0.0
     */
    @Valid // 校验内嵌的字段
    @NotNull(message = "字段定义不能为空")
    private List<CodegenColumnSaveReqVO> columns;

}
