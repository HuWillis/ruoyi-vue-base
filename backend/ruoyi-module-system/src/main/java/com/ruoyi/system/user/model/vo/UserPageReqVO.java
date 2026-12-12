package com.ruoyi.system.user.model.vo;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端用户分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 用户分页 Request VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UserPageReqVO extends PageParam {

    /**
     * 用户账号，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户账号，模糊匹配", example = "ruoyi")
    private String username;

    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    @Schema(description = "手机号码，模糊匹配", example = "ruoyi")
    private String mobile;

    /**
     * 展示状态，参见 CommonStatusEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "展示状态，参见 CommonStatusEnum 枚举类", example = "1")
    private Integer status;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", example = "[2022-07-01 00:00:00, 2022-07-01 23:59:59]")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    /**
     * 部门编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门编号，同时筛选子部门", example = "1024")
    private Long deptId;

    /**
     * 角色编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "角色编号", example = "1024")
    private Long roleId;

}
