package com.ruoyi.framework.dict.spi.dto;

import com.ruoyi.common.enums.CommonStatusEnum;
import lombok.Data;

/**
 * 字典数据 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class DictDataRespDTO {

    /**
     * 字典标签。
     *
     * @since 1.0.0
     */
    private String label;
    /**
     * 字典值。
     *
     * @since 1.0.0
     */
    private String value;
    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    private String dictType;
    /**
     * 状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;

}
