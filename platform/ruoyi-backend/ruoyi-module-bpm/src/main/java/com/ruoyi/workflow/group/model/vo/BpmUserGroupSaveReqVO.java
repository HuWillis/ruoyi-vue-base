package com.ruoyi.workflow.group.model.vo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Set;

/**
 * 管理端用户组创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 用户组创建/修改 Request VO")
@Data
public class BpmUserGroupSaveReqVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", example = "1024")
    private Long id;

    /**
     * 组名。
     *
     * @since 1.0.0
     */
    @Schema(description = "组名", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    @NotNull(message = "组名不能为空")
    private String name;

    /**
     * 说明。
     *
     * @since 1.0.0
     */
    @Schema(description = "描述", example = "芋道源码")
    private String description;

    /**
     * 用户编号集合。
     *
     * @since 1.0.0
     */
    @Schema(description = "成员编号数组", requiredMode = Schema.RequiredMode.REQUIRED, example = "1,2,3")
    @NotNull(message = "成员编号数组不能为空")
    private Set<Long> userIds;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}
