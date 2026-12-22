package com.ruoyi.system.dict.model.vo.data;

import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.excel.core.convert.DictConvert;
import com.ruoyi.system.common.constants.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;

/**
 * 管理端字典数据信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 字典数据信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DictDataRespVO {

    /**
     * 字典数据编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典数据编号，标准默认项为空", example = "1024")
    @ExcelProperty("字典编码")
    private Long id;

    /**
     * 排序值。
     *
     * @since 1.0.0
     */
    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("字典排序")
    private Integer sort;

    /**
     * 显示名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典标签", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    @ExcelProperty("字典标签")
    private String label;

    /**
     * 字典值。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典值", requiredMode = Schema.RequiredMode.REQUIRED, example = "iocoder")
    @ExcelProperty("字典键值")
    private String value;

    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "sys_common_sex")
    @ExcelProperty("字典类型")
    private String dictType;

    /**
     * 状态,见 CommonStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态,见 CommonStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

    /**
     * 颜色类型,default、primary、success、info、warning、danger。
     *
     * @since 1.0.0
     */
    @Schema(description = "颜色类型,default、primary、success、info、warning、danger", example = "default")
    private String colorType;

    /**
     * css 样式。
     *
     * @since 1.0.0
     */
    @Schema(description = "css 样式", example = "btn-visible")
    private String cssClass;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "我是一个角色")
    private String remark;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间，标准默认项为空", example = "时间戳格式")
    private LocalDateTime createTime;

    /** 仅已登记的标准编码可修改或恢复展示。 */
    @Schema(description = "是否为已登记的标准项")
    private Boolean standard;

    /** 未定制的标准项也有版本，动态项和未登记的历史编码为空。 */
    @Schema(description = "标准项的展示版本，保存和恢复默认时原样传回")
    private String displayVersion;

}
