package com.ruoyi.infra.job.model.vo.log;

import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.excel.core.convert.DictConvert;
import com.ruoyi.infra.common.constants.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;

/**
 * 管理端定时任务日志。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 定时任务日志 Response VO")
@Data
@ExcelIgnoreUnannotated
public class JobLogRespVO {

    /**
     * 日志编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "日志编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("日志编号")
    private Long id;

    /**
     * 任务编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("任务编号")
    private Long jobId;

    /**
     * 处理器的名字。
     *
     * @since 1.0.0
     */
    @Schema(description = "处理器的名字", requiredMode = Schema.RequiredMode.REQUIRED, example = "sysUserSessionTimeoutJob")
    @ExcelProperty("处理器的名字")
    private String handlerName;

    /**
     * 处理器的参数。
     *
     * @since 1.0.0
     */
    @Schema(description = "处理器的参数", example = "ruoyi")
    @ExcelProperty("处理器的参数")
    private String handlerParam;

    /**
     * 第几次执行。
     *
     * @since 1.0.0
     */
    @Schema(description = "第几次执行", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("第几次执行")
    private Integer executeIndex;

    /**
     * 起始时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "开始执行时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("开始执行时间")
    private LocalDateTime beginTime;

    /**
     * 结束时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "结束执行时间")
    @ExcelProperty("结束执行时间")
    private LocalDateTime endTime;

    /**
     * 执行时长。
     *
     * @since 1.0.0
     */
    @Schema(description = "执行时长", example = "123")
    @ExcelProperty("执行时长")
    private Integer duration;

    /**
     * 任务状态，参见 JobLogStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "任务状态，参见 JobLogStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "任务状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.JOB_LOG_STATUS)
    private Integer status;

    /**
     * 处理结果。
     *
     * @since 1.0.0
     */
    @Schema(description = "结果数据", example = "执行成功")
    @ExcelProperty("结果数据")
    private String result;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}
