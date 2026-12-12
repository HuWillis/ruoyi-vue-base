package com.ruoyi.system.ip.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 地区节点 响应数据。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "地区节点 Response VO")
@Data
public class AreaNodeRespVO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "110000")
    private Integer id;

    /**
     * 名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京")
    private String name;

    /**
     * 子节点。
     *
     * @since 1.0.0
     */
    private List<AreaNodeRespVO> children;

}
