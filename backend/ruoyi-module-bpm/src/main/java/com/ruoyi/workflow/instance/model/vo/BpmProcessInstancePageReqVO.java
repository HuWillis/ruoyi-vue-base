package com.ruoyi.workflow.instance.model.vo;

import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.validation.InEnum;
import com.ruoyi.workflow.instance.model.enums.BpmProcessInstanceStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

/**
 * 管理端流程实例分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程实例分页 Request VO")
@Data
public class BpmProcessInstancePageReqVO extends PageParam {

    /**
     * 流程名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程名称", example = "芋道")
    private String name;

    /**
     * 流程定义标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程定义的标识", example = "2048")
    private String processDefinitionKey; // 精准匹配

    /**
     * 流程实例的状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程实例的状态", example = "1")
    @InEnum(BpmProcessInstanceStatusEnum.class)
    private Integer status;

    /**
     * 流程分类。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类", example = "1")
    private String category;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    /**
     * 结束时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "结束时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] endTime;

    /**
     * 发起人编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "发起用户编号", example = "1024")
    private Long startUserId; // 注意，只有在【流程实例】菜单，才使用该参数

    /**
     * 动态表单字段查询 JSON Str。值为标量时全等匹配；{op, value} 时，op 为 like（模糊，%、_ 为通配符）、。
     *
     * @since 1.0.0
     */
    @Schema(description = "动态表单字段查询 JSON Str。值为标量时全等匹配；{op, value} 时，op 为 like（模糊，%、_ 为通配符）、"
            + "numberRange（数字范围 [最小值, 最大值]）、dateRange（日期区间 [yyyy-MM-dd, yyyy-MM-dd]），范围两端均包含",
            example = "{\"reason\": {\"op\": \"like\", \"value\": \"差旅\"}, \"amount\": {\"op\": \"numberRange\", \"value\": [0, 100]}}")
    private String formFieldsParams; // SpringMVC 在 get 请求下，无法方便的定义 Map 类型的参数，所以通过 String 接收后，逻辑里面转换

}
