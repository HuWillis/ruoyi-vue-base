package com.ruoyi.common.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分页查询结果，包含当前页数据和符合条件的记录总数。
 *
 * @param <T> 分页记录类型
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "分页结果")
@Data
public final class PageResult<T> implements Serializable {

    /**
     * 符合查询条件的记录总数。
     *
     * @since 1.0.0
     */
    @Schema(description = "总量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long total;

    /**
     * 当前页的记录列表。
     *
     * @since 1.0.0
     */
    @Schema(description = "数据", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<T> list;

    /**
     * 创建待填充分页数据的结果对象。
     *
     * @since 1.0.0
     */
    public PageResult() {
    }

    /**
     * 使用当前页数据和总记录数构造分页结果。
     *
     * @param list 当前页的记录列表
     * @param total 满足查询条件的记录总数
     * @since 1.0.0
     */
    public PageResult(List<T> list, Long total) {
        this.list = list;
        this.total = total;
    }

    /**
     * 保留总记录数并将当前页初始化为空列表。
     *
     * @param total 满足查询条件的记录总数
     * @since 1.0.0
     */
    public PageResult(Long total) {
        this.list = new ArrayList<>();
        this.total = total;
    }

    /**
     * 构造不含记录的分页结果。
     *
     * @param <T> 分页记录类型
     * @return 当前页记录列表为空的分页结果
     * @since 1.0.0
     */
    public static <T> PageResult<T> empty() {
        return new PageResult<>(0L);
    }

    /**
     * 构造不含记录的分页结果。
     *
     * @param <T> 分页记录类型
     * @param total 满足查询条件的记录总数
     * @return 当前页记录列表为空的分页结果
     * @since 1.0.0
     */
    public static <T> PageResult<T> empty(Long total) {
        return new PageResult<>(total);
    }

}
