package com.ruoyi.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 排序字段 DTO。
 * <p>
 * 类名加了 ing 的原因是，避免和 ES SortField 重名。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SortingField implements Serializable {

    /**
     * 顺序 - 升序。
     *
     * @since 1.0.0
     */
    public static final String ORDER_ASC = "asc";
    /**
     * 顺序 - 降序。
     *
     * @since 1.0.0
     */
    public static final String ORDER_DESC = "desc";

    /**
     * 字段。
     *
     * @since 1.0.0
     */
    private String field;
    /**
     * 顺序。
     *
     * @since 1.0.0
     */
    private String order;

}
