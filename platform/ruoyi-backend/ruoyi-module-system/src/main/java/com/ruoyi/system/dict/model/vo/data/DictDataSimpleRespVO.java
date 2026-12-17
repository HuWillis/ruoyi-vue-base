package com.ruoyi.system.dict.model.vo.data;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端数据字典精简。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 数据字典精简 Response VO")
@Data
public class DictDataSimpleRespVO {

    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "gender")
    private String dictType;

    /**
     * 字典键值。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典键值", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String value;

    /**
     * 显示名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典标签", requiredMode = Schema.RequiredMode.REQUIRED, example = "男")
    private String label;

    /**
     * 颜色类型，default、primary、success、info、warning、danger。
     *
     * @since 1.0.0
     */
    @Schema(description = "颜色类型，default、primary、success、info、warning、danger", example = "default")
    private String colorType;

    /**
     * css 样式。
     *
     * @since 1.0.0
     */
    @Schema(description = "css 样式", example = "btn-visible")
    private String cssClass;

    /** 停用项仅供历史记录回显。 */
    @Schema(description = "状态，0 启用，1 停用")
    private Integer status;

}
