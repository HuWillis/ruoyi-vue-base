package com.ruoyi.system.dict.model.vo.type;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端字典类型精简信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 字典类型精简信息 Response VO")
@Data
public class DictTypeSimpleRespVO {

    /**
     * 字典类型编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典类型编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long id;

    /**
     * 字典类型名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典类型名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String name;

    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "sys_common_sex")
    private String type;

}
