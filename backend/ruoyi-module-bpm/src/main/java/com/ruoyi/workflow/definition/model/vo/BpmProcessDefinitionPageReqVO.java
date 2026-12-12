package com.ruoyi.workflow.definition.model.vo;

import com.ruoyi.common.model.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 管理端流程定义分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程定义分页 Request VO")
@Data
public class BpmProcessDefinitionPageReqVO extends PageParam {

    /**
     * 标识-精准匹配。
     *
     * @since 1.0.0
     */
    @Schema(description = "标识-精准匹配", example = "process1641042089407")
    private String key;

}
