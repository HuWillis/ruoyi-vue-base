package com.ruoyi.infra.logger.model.vo.apiaccesslog;

import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.excel.core.convert.DictConvert;
import com.ruoyi.infra.common.constants.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;

/**
 * 管理端API 访问日志。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - API 访问日志 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ApiAccessLogRespVO {

    /**
     * 日志主键。
     *
     * @since 1.0.0
     */
    @Schema(description = "日志主键", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @ExcelProperty("日志主键")
    private Long id;

    /**
     * 链路追踪编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "链路追踪编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "66600cb6-7852-11eb-9439-0242ac130002")
    @ExcelProperty("链路追踪编号")
    private String traceId;

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "666")
    @ExcelProperty("用户编号")
    private Long userId;

    /**
     * 用户类型，参见 UserTypeEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户类型，参见 UserTypeEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty(value = "用户类型", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.USER_TYPE)
    private Integer userType;

    /**
     * 应用名。
     *
     * @since 1.0.0
     */
    @Schema(description = "应用名", requiredMode = Schema.RequiredMode.REQUIRED, example = "dashboard")
    @ExcelProperty("应用名")
    private String applicationName;

    /**
     * 请求方法名。
     *
     * @since 1.0.0
     */
    @Schema(description = "请求方法名", requiredMode = Schema.RequiredMode.REQUIRED, example = "GET")
    @ExcelProperty("请求方法名")
    private String requestMethod;

    /**
     * 请求地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "请求地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "/xxx/yyy")
    @ExcelProperty("请求地址")
    private String requestUrl;

    /**
     * 请求参数。
     *
     * @since 1.0.0
     */
    @Schema(description = "请求参数")
    @ExcelProperty("请求参数")
    private String requestParams;

    /**
     * 响应结果。
     *
     * @since 1.0.0
     */
    @Schema(description = "响应结果")
    @ExcelProperty("响应结果")
    private String responseBody;

    /**
     * 用户IP地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户 IP", requiredMode = Schema.RequiredMode.REQUIRED, example = "127.0.0.1")
    @ExcelProperty("用户 IP")
    private String userIp;

    /**
     * 客户端标识串。
     *
     * @since 1.0.0
     */
    @Schema(description = "浏览器 UA", requiredMode = Schema.RequiredMode.REQUIRED, example = "Mozilla/5.0")
    @ExcelProperty("浏览器 UA")
    private String userAgent;

    /**
     * 操作模块。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作模块", requiredMode = Schema.RequiredMode.REQUIRED, example = "商品模块")
    @ExcelProperty("操作模块")
    private String operateModule;

    /**
     * 操作名。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作名", requiredMode = Schema.RequiredMode.REQUIRED, example = "创建商品")
    @ExcelProperty("操作名")
    private String operateName;

    /**
     * 操作分类。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作分类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "操作分类", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.OPERATE_TYPE)
    private Integer operateType;

    /**
     * 起始时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "开始请求时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("开始请求时间")
    private LocalDateTime beginTime;

    /**
     * 结束时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "结束请求时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("结束请求时间")
    private LocalDateTime endTime;

    /**
     * 执行时长。
     *
     * @since 1.0.0
     */
    @Schema(description = "执行时长", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
    @ExcelProperty("执行时长")
    private Integer duration;

    /**
     * 结果码。
     *
     * @since 1.0.0
     */
    @Schema(description = "结果码", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @ExcelProperty("结果码")
    private Integer resultCode;

    /**
     * 结果提示。
     *
     * @since 1.0.0
     */
    @Schema(description = "结果提示", example = "芋道源码，牛逼！")
    @ExcelProperty("结果提示")
    private String resultMsg;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

}
