package com.ruoyi.workflow.task.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.workflow.task.model.enums.BpmTaskStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * 管理端流程任务的分页。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 流程任务的的分页 Request VO") // 待办、已办，都使用该分页
@Data
public class BpmTaskPageReqVO extends PageParam {

    /**
     * 流程任务名。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程任务名", example = "芋道")
    private String name;

    /**
     * 流程分类。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程分类", example = "1")
    private String category;

    /**
     * 流程定义标识。
     *
     * @since 1.0.0
     */
    @Schema(description = "流程定义的标识", example = "2048")
    private String processDefinitionKey; // 精准匹配

    /**
     * 审批状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "审批状态", example = "1")
    private Integer status; // 仅【已办】使用

    /**
     * 已办筛选可读取历史状态，流程状态迁移仍只使用当前枚举。
     *
     * @return 未筛选或状态已登记时返回 true
     * @since 1.0.0
     */
    @JsonIgnore
    @AssertTrue(message = "审批状态未登记")
    public boolean isStatusValid() {
        return status == null || Arrays.asList(BpmTaskStatusEnum.ARRAYS).contains(status)
                || Arrays.stream(BpmTaskStatusEnum.class.getAnnotation(DictEnum.class).history())
                .anyMatch(item -> item.code().equals(status.toString()));
    }

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

    /**
     * 校验查询区间，避免只提交一端时访问不存在的下标。
     *
     * @return 未筛选或起止时刻完整且有序时返回 true
     * @since 1.0.0
     */
    @JsonIgnore
    @AssertTrue(message = "创建时间需包含有效的开始和结束时间")
    public boolean isCreateTimeValid() {
        return createTime == null || createTime.length == 0 || (createTime.length == 2
                && createTime[0] != null && createTime[1] != null && !createTime[0].isAfter(createTime[1]));
    }

}
