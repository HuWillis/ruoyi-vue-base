package com.ruoyi.system.permission.api.dto;

import com.ruoyi.common.enums.CommonStatusEnum;
import lombok.Data;

/**
 * 角色 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class RoleRespDTO {

    /**
     * 角色编号。
     *
     * @since 1.0.0
     */
    private Long id;
    /**
     * 角色名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 角色编码。
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 显示顺序。
     *
     * @since 1.0.0
     */
    private Integer sort;
    /**
     * 角色状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;

}
