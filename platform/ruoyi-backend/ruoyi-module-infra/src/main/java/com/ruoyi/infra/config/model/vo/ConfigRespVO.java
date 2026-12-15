package com.ruoyi.infra.config.model.vo;

import com.ruoyi.common.enums.CommonDictTypeConstants;
import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.excel.core.convert.DictConvert;
import com.ruoyi.infra.common.constants.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;

/**
 * 管理端参数配置信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 参数配置信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ConfigRespVO {

    /**
     * 参数配置序号。
     *
     * @since 1.0.0
     */
    @Schema(description = "参数配置序号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("参数配置序号")
    private Long id;

    /**
     * 参数分类。
     *
     * @since 1.0.0
     */
    @Schema(description = "参数分类", requiredMode = Schema.RequiredMode.REQUIRED, example = "biz")
    @ExcelProperty("参数分类")
    private String category;

    /**
     * 参数名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "参数名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "数据库名")
    @ExcelProperty("参数名称")
    private String name;

    /**
     * 参数键名。
     *
     * @since 1.0.0
     */
    @Schema(description = "参数键名", requiredMode = Schema.RequiredMode.REQUIRED, example = "yunai.db.username")
    @ExcelProperty("参数键名")
    private String key;

    /**
     * 参数键值。
     *
     * @since 1.0.0
     */
    @Schema(description = "参数键值", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("参数键值")
    private String value;

    /**
     * 参数类型，参见 SysConfigTypeEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "参数类型，参见 SysConfigTypeEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "参数类型", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.CONFIG_TYPE)
    private Integer type;

    /**
     * 是否可见。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否可见", requiredMode = Schema.RequiredMode.REQUIRED, example = "true")
    @ExcelProperty(value = "是否可见", converter = DictConvert.class)
    @DictFormat(CommonDictTypeConstants.BOOLEAN_STRING)
    private Boolean visible;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "备注一下很帅气！")
    @ExcelProperty("备注")
    private String remark;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "时间戳格式")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
