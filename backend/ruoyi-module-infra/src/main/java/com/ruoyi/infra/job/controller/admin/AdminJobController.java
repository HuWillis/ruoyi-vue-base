package com.ruoyi.infra.job.controller.admin;

import com.ruoyi.infra.job.service.TenantJobDispatcher;
import com.ruoyi.framework.apilog.core.annotation.ApiAccessLog;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.excel.core.util.ExcelUtils;
import com.ruoyi.framework.quartz.core.util.CronUtils;
import com.ruoyi.infra.job.model.vo.JobPageReqVO;
import com.ruoyi.infra.job.model.vo.JobRespVO;
import com.ruoyi.infra.job.model.vo.JobSaveReqVO;
import com.ruoyi.infra.job.model.entity.JobDO;
import com.ruoyi.infra.job.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.quartz.SchedulerException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static com.ruoyi.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端定时任务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 定时任务")
@RestController("jobController")
@RequestMapping("/infra/job")
@Validated
public class AdminJobController {

    /**
     * 定时任务服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private JobService jobService;

    /**
     * 创建定时任务。
     *
     * @param createReqVO 管理端定时任务创建/修改
     * @return 包含新记录编号的成功响应
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建定时任务")
    @PreAuthorize("@ss.hasPermission('infra:job:create')")
    public CommonResult<Long> createJob(@Valid @RequestBody JobSaveReqVO createReqVO)
            throws SchedulerException {
        return success(jobService.createJob(createReqVO));
    }

    /**
     * 更新定时任务。
     *
     * @param updateReqVO 管理端定时任务创建/修改
     * @return 操作完成时返回包含 true 的成功响应
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "更新定时任务")
    @PreAuthorize("@ss.hasPermission('infra:job:update')")
    public CommonResult<Boolean> updateJob(@Valid @RequestBody JobSaveReqVO updateReqVO)
            throws SchedulerException {
        jobService.updateJob(updateReqVO);
        return success(true);
    }

    /**
     * 更新定时任务的状态。
     *
     * @param id 编号
     * @param status 状态
     * @return 操作完成时返回包含 true 的成功响应
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @PutMapping("/update-status")
    @Operation(summary = "更新定时任务的状态")
    @Parameters({
            @Parameter(name = "id", description = "编号", required = true, example = "1024"),
            @Parameter(name = "status", description = "状态", required = true, example = "1"),
    })
    @PreAuthorize("@ss.hasPermission('infra:job:update')")
    public CommonResult<Boolean> updateJobStatus(@RequestParam(value = "id") Long id, @RequestParam("status") Integer status)
            throws SchedulerException {
        jobService.updateJobStatus(id, status);
        return success(true);
    }

    /**
     * 删除定时任务。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除定时任务")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('infra:job:delete')")
    public CommonResult<Boolean> deleteJob(@RequestParam("id") Long id)
            throws SchedulerException {
        jobService.deleteJob(id);
        return success(true);
    }

    /**
     * 批量删除定时任务。
     *
     * @param ids 编号列表
     * @return 操作完成时返回包含 true 的成功响应
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除定时任务")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:job:delete')")
    public CommonResult<Boolean> deleteJobList(@RequestParam("ids") List<Long> ids)
            throws SchedulerException {
        jobService.deleteJobList(ids);
        return success(true);
    }

    /**
     * 触发定时任务。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @PutMapping("/trigger")
    @Operation(summary = "触发定时任务")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('infra:job:trigger')")
    public CommonResult<Boolean> triggerJob(@RequestParam("id") Long id) throws SchedulerException {
        jobService.triggerJob(id);
        return success(true);
    }

    /**
     * 同步定时任务。
     *
     * @return 操作完成时返回包含 true 的成功响应
     * @throws SchedulerException 底层操作失败时抛出
     * @since 1.0.0
     */
    @PostMapping("/sync")
    @Operation(summary = "同步定时任务")
    @PreAuthorize("@ss.hasPermission('infra:job:create')")
    public CommonResult<Boolean> syncJob() throws SchedulerException {
        jobService.syncJob();
        return success(true);
    }

    /**
     * 获取定时任务。
     *
     * @param id 编号
     * @return 定时任务
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得定时任务")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('infra:job:query')")
    public CommonResult<JobRespVO> getJob(@RequestParam("id") Long id) {
        JobDO job = jobService.getJob(id);
        return success(BeanUtils.toBean(job, JobRespVO.class));
    }

    /**
     * 获取定时任务分页。
     *
     * @param pageVO 管理端定时任务分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得定时任务分页")
    @PreAuthorize("@ss.hasPermission('infra:job:query')")
    public CommonResult<PageResult<JobRespVO>> getJobPage(@Valid JobPageReqVO pageVO) {
        PageResult<JobDO> pageResult = jobService.getJobPage(pageVO);
        return success(BeanUtils.toBean(pageResult, JobRespVO.class));
    }

    /**
     * 导出定时任务 Excel。
     *
     * @param exportReqVO 管理端定时任务分页
     * @param response 用于写入响应头和响应内容的 HTTP 响应
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出定时任务 Excel")
    @PreAuthorize("@ss.hasPermission('infra:job:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportJobExcel(@Valid JobPageReqVO exportReqVO,
                               HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<JobDO> list = jobService.getJobPage(exportReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "定时任务.xls", "数据", JobRespVO.class,
                BeanUtils.toBean(list, JobRespVO.class));
    }

    /**
     * 获取定时任务的下 n 次执行时间。
     *
     * @param id 编号
     * @param count 数量
     * @return 匹配记录列表
     * @since 1.0.0
     */
    @GetMapping("/get_next_times")
    @Operation(summary = "获得定时任务的下 n 次执行时间")
    @Parameters({
            @Parameter(name = "id", description = "编号", required = true, example = "1024"),
            @Parameter(name = "count", description = "数量", example = "5")
    })
    @PreAuthorize("@ss.hasPermission('infra:job:query')")
    public CommonResult<List<LocalDateTime>> getJobNextTimes(
            @RequestParam("id") Long id,
            @RequestParam(value = "count", required = false, defaultValue = "5") Integer count) {
        JobDO job = jobService.getJob(id);
        if (job == null) {
            return success(Collections.emptyList());
        }
        return success(CronUtils.getNextTimes(job.getCronExpression(), count));
    }

    /**
     * 租户任务处理器策略。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantJobDispatcher dispatcher;

    /**
     * 返回租户任务表单允许选择的处理器。
     *
     * @return 可选处理器名称
     * @since 1.0.0
     */
    @GetMapping("/tenant-handlers")
    @Operation(summary = "查询租户任务处理器")
    @PreAuthorize("@ss.hasAnyPermissions('infra:job:create', 'infra:job:update')")
    public CommonResult<List<String>> getTenantHandlers() {
        return success(dispatcher.availableHandlers());
    }

}
