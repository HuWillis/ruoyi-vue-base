package com.ruoyi.system.dept.model.vo.post;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * 管理端岗位信息的精简。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 岗位信息的精简 Response VO")
@Data
public class PostSimpleRespVO {

    /**
     * 岗位序号。
     *
     * @since 1.0.0
     */
    @Schema(description = "岗位序号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("岗位序号")
    private Long id;

    /**
     * 岗位名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "岗位名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "小土豆")
    @ExcelProperty("岗位名称")
    private String name;

}
