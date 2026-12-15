package com.ruoyi.system.tenant.model.vo;

import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.excel.core.convert.DictConvert;
import com.ruoyi.system.common.constants.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端租户。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 租户 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TenantRespVO {

    /**
     * 租户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("租户编号")
    private Long id;

    /**
     * 租户名。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    @ExcelProperty("租户名")
    private String name;

    /**
     * 联系人。
     *
     * @since 1.0.0
     */
    @Schema(description = "联系人", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("联系人")
    private String contactName;

    /**
     * 联系手机。
     *
     * @since 1.0.0
     */
    @Schema(description = "联系手机", example = "15601691300")
    @ExcelProperty("联系手机")
    private String contactMobile;

    /**
     * 租户状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

    /**
     * 绑定域名数组。
     *
     * @since 1.0.0
     */
    @Schema(description = "绑定域名数组", example = "https://www.iocoder.cn")
    private List<String> websites;

    /**
     * 租户套餐编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户套餐编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long packageId;

    /**
     * 过期时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "过期时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime expireTime;

    /**
     * 账号数量。
     *
     * @since 1.0.0
     */
    @Schema(description = "账号数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Integer accountCount;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
