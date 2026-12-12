package com.ruoyi.infra.logger.controller.admin;

import com.ruoyi.framework.apilog.core.annotation.ApiAccessLog;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.excel.core.util.ExcelUtils;
import com.ruoyi.infra.logger.model.vo.apiaccesslog.ApiAccessLogPageReqVO;
import com.ruoyi.infra.logger.model.vo.apiaccesslog.ApiAccessLogRespVO;
import com.ruoyi.infra.logger.model.entity.ApiAccessLogDO;
import com.ruoyi.infra.logger.service.ApiAccessLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

import static com.ruoyi.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端API 访问日志接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - API 访问日志")
@RestController("apiAccessLogController")
@RequestMapping("/infra/api-access-log")
@Validated
public class AdminApiAccessLogController {

    /**
     * API 访问日志服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ApiAccessLogService apiAccessLogService;

    /**
     * 获取 API 访问日志。
     *
     * @param id 编号
     * @return API 访问日志
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得 API 访问日志")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('infra:api-access-log:query')")
    public CommonResult<ApiAccessLogRespVO> getApiAccessLog(@RequestParam("id") Long id) {
        ApiAccessLogDO apiAccessLog = apiAccessLogService.getApiAccessLog(id);
        return success(BeanUtils.toBean(apiAccessLog, ApiAccessLogRespVO.class));
    }

    /**
     * 获取API 访问日志分页。
     *
     * @param pageReqVO 管理端API 访问日志分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得API 访问日志分页")
    @PreAuthorize("@ss.hasPermission('infra:api-access-log:query')")
    public CommonResult<PageResult<ApiAccessLogRespVO>> getApiAccessLogPage(@Valid ApiAccessLogPageReqVO pageReqVO) {
        PageResult<ApiAccessLogDO> pageResult = apiAccessLogService.getApiAccessLogPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ApiAccessLogRespVO.class));
    }

    /**
     * 导出API 访问日志 Excel。
     *
     * @param exportReqVO 管理端API 访问日志分页
     * @param response 用于写入响应头和响应内容的 HTTP 响应
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出API 访问日志 Excel")
    @PreAuthorize("@ss.hasPermission('infra:api-access-log:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportApiAccessLogExcel(@Valid ApiAccessLogPageReqVO exportReqVO,
                                        HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ApiAccessLogDO> list = apiAccessLogService.getApiAccessLogPage(exportReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "API 访问日志.xls", "数据", ApiAccessLogRespVO.class,
                BeanUtils.toBean(list, ApiAccessLogRespVO.class));
    }

}
