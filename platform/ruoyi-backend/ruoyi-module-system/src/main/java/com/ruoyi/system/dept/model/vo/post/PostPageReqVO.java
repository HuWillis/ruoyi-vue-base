package com.ruoyi.system.dept.model.vo.post;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端岗位分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 岗位分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class PostPageReqVO extends PageParam {

    /**
     * 岗位编码，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "岗位编码，模糊匹配", example = "ruoyi")
    private String code;

    /**
     * 岗位名称，模糊匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "岗位名称，模糊匹配", example = "芋道")
    private String name;

    /**
     * 展示状态，参见 CommonStatusEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "展示状态，参见 CommonStatusEnum 枚举类", example = "1")
    private Integer status;

}
