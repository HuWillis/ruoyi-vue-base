package com.ruoyi.common.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 分页查询参数。普通请求从第 1 页开始，每页允许 1 至 200 条记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description="分页参数")
@Data
public class PageParam implements Serializable {

    /**
     * 未指定页码时从第 1 页开始查询。
     *
     * @since 1.0.0
     */
    private static final Integer PAGE_NO = 1;
    /**
     * 未指定每页条数时返回 10 条记录。
     *
     * @since 1.0.0
     */
    private static final Integer PAGE_SIZE = 10;

    /**
     * 导出等服务端调用使用的非分页标记，值为 -1。
     *
     * @since 1.0.0
     */
    public static final Integer PAGE_SIZE_NONE = -1;

    /**
     * 页码，从 1 开始，默认第 1 页。
     *
     * @since 1.0.0
     */
    @Schema(description = "页码，从 1 开始", requiredMode = Schema.RequiredMode.REQUIRED,example = "1")
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码最小值为 1")
    private Integer pageNo = PAGE_NO;

    /**
     * 每页条数，普通查询范围为 1 至 200，默认 10 条。
     *
     * @since 1.0.0
     */
    @Schema(description = "每页条数，最大值为 200", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数最小值为 1")
    @Max(value = 200, message = "每页条数最大值为 200")
    private Integer pageSize = PAGE_SIZE;

}
