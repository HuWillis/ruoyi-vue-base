package com.ruoyi.system.dept.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端部门信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 部门信息 Response VO")
@Data
public class DeptRespVO {

    /**
     * 部门编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门编号", example = "1024")
    private Long id;

    /**
     * 部门名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    private String name;

    /**
     * 上级编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "父部门 ID", example = "1024")
    private Long parentId;

    /**
     * 排序值。
     *
     * @since 1.0.0
     */
    @Schema(description = "显示顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Integer sort;

    /**
     * 负责人的用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "负责人的用户编号", example = "2048")
    private Long leaderUserId;

    /**
     * 联系电话。
     *
     * @since 1.0.0
     */
    @Schema(description = "联系电话", example = "15601691000")
    private String phone;

    /**
     * 邮箱。
     *
     * @since 1.0.0
     */
    @Schema(description = "邮箱", example = "ruoyi@iocoder.cn")
    private String email;

    /**
     * 状态,见 CommonStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态,见 CommonStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "时间戳格式")
    private LocalDateTime createTime;

}
