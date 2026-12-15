package com.ruoyi.system.dept.api.dto;

import com.ruoyi.common.enums.CommonStatusEnum;
import lombok.Data;

/**
 * 部门 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class DeptRespDTO {

    /**
     * 部门编号。
     *
     * @since 1.0.0
     */
    private Long id;
    /**
     * 部门名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 父部门编号。
     *
     * @since 1.0.0
     */
    private Long parentId;
    /**
     * 负责人的用户编号。
     *
     * @since 1.0.0
     */
    private Long leaderUserId;
    /**
     * 部门状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;

}
