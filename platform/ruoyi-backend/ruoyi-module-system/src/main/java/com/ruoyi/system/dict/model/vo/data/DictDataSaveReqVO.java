package com.ruoyi.system.dict.model.vo.data;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.validation.InEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 管理端字典数据创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 字典数据创建/修改 Request VO")
@Data
public class DictDataSaveReqVO {

    /**
     * 字典数据编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典数据编号", example = "1024")
    private Long id;

    /** 编辑时从标准项读取的展示版本，旧调用方可省略。 */
    @Schema(description = "保存标准展示时原样传回的版本标识")
    @Size(max = 64)
    private String displayVersion;

    /**
     * 排序值。
     *
     * @since 1.0.0
     */
    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "显示顺序不能为空")
    private Integer sort;

    /**
     * 显示名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典标签", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    @NotBlank(message = "字典标签不能为空")
    @Size(max = 100, message = "字典标签长度不能超过100个字符")
    private String label;

    /**
     * 字典值。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典值", requiredMode = Schema.RequiredMode.REQUIRED, example = "iocoder")
    @NotBlank(message = "字典键值不能为空")
    @Size(max = 100, message = "字典键值长度不能超过100个字符")
    private String value;

    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "字典类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "sys_common_sex")
    @NotBlank(message = "字典类型不能为空")
    @Size(max = 100, message = "字典类型长度不能超过100个字符")
    private String dictType;

    /**
     * 状态,见 CommonStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态,见 CommonStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    @InEnum(value = CommonStatusEnum.class, message = "修改状态必须是 {value}")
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

}
