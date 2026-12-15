package com.ruoyi.framework.security.spi.permission.dto;

import lombok.Data;

import java.util.HashSet;
import java.util.Set;

/**
 * 部门的数据权限 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class DeptDataPermissionRespDTO {

    /**
     * 是否可查看全部数据。
     *
     * @since 1.0.0
     */
    private Boolean all;
    /**
     * 是否可查看自己的数据。
     *
     * @since 1.0.0
     */
    private Boolean self;
    /**
     * 可查看的部门编号数组。
     *
     * @since 1.0.0
     */
    private Set<Long> deptIds;

    /**
     * 创建 DeptDataPermissionRespDTO 实例。
     *
     * @since 1.0.0
     */
    public DeptDataPermissionRespDTO() {
        this.all = false;
        this.self = false;
        this.deptIds = new HashSet<>();
    }

}
