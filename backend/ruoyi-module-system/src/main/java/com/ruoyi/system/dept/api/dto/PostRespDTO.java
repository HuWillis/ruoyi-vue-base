package com.ruoyi.system.dept.api.dto;

import com.ruoyi.common.enums.CommonStatusEnum;
import lombok.Data;

/**
 * 岗位 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class PostRespDTO {

    /**
     * 岗位序号。
     *
     * @since 1.0.0
     */
    private Long id;
    /**
     * 岗位名称。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 岗位编码。
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 岗位排序。
     *
     * @since 1.0.0
     */
    private Integer sort;
    /**
     * 状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;

}
