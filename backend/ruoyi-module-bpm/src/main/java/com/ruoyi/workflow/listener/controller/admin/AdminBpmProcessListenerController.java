package com.ruoyi.workflow.listener.controller.admin;

import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.workflow.listener.model.vo.BpmProcessListenerPageReqVO;
import com.ruoyi.workflow.listener.model.vo.BpmProcessListenerRespVO;
import com.ruoyi.workflow.listener.model.vo.BpmProcessListenerSaveReqVO;
import com.ruoyi.workflow.listener.model.entity.BpmProcessListenerDO;
import com.ruoyi.workflow.listener.service.BpmProcessListenerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端BPM 流程监听器接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - BPM 流程监听器")
@RestController("bpmProcessListenerController")
@RequestMapping("/bpm/process-listener")
@Validated
public class AdminBpmProcessListenerController {

    /**
     * BPM 流程监听器服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessListenerService processListenerService;

    /**
     * 创建流程监听器。
     *
     * @param createReqVO 管理端BPM 流程监听器新增/修改
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建流程监听器")
    @PreAuthorize("@ss.hasPermission('bpm:process-listener:create')")
    public CommonResult<Long> createProcessListener(@Valid @RequestBody BpmProcessListenerSaveReqVO createReqVO) {
        return success(processListenerService.createProcessListener(createReqVO));
    }

    /**
     * 更新流程监听器。
     *
     * @param updateReqVO 管理端BPM 流程监听器新增/修改
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "更新流程监听器")
    @PreAuthorize("@ss.hasPermission('bpm:process-listener:update')")
    public CommonResult<Boolean> updateProcessListener(@Valid @RequestBody BpmProcessListenerSaveReqVO updateReqVO) {
        processListenerService.updateProcessListener(updateReqVO);
        return success(true);
    }

    /**
     * 删除流程监听器。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除流程监听器")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('bpm:process-listener:delete')")
    public CommonResult<Boolean> deleteProcessListener(@RequestParam("id") Long id) {
        processListenerService.deleteProcessListener(id);
        return success(true);
    }

    /**
     * 获取流程监听器。
     *
     * @param id 编号
     * @return 流程监听器
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得流程监听器")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bpm:process-listener:query')")
    public CommonResult<BpmProcessListenerRespVO> getProcessListener(@RequestParam("id") Long id) {
        BpmProcessListenerDO processListener = processListenerService.getProcessListener(id);
        return success(BeanUtils.toBean(processListener, BpmProcessListenerRespVO.class));
    }

    /**
     * 获取流程监听器分页。
     *
     * @param pageReqVO 管理端BPM 流程监听器分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得流程监听器分页")
    @PreAuthorize("@ss.hasPermission('bpm:process-listener:query')")
    public CommonResult<PageResult<BpmProcessListenerRespVO>> getProcessListenerPage(
            @Valid BpmProcessListenerPageReqVO pageReqVO) {
        PageResult<BpmProcessListenerDO> pageResult = processListenerService.getProcessListenerPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, BpmProcessListenerRespVO.class));
    }

}