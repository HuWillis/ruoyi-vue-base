package com.ruoyi.system.dict.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户 App - 字典数据信息 响应数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "用户 App - 字典数据信息 Response VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppDictDataRespVO {

    /**
     * 字典数据编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户记录编号，标准项可为空。按 dictType 和 value 标识选项",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED, example = "1024")
    private Long id;

    /**
     * 显示名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典标签", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String label;

    /**
     * 字典值。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典值", requiredMode = Schema.RequiredMode.REQUIRED, example = "iocoder")
    private String value;

    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "sys_common_sex")
    private String dictType;

}
