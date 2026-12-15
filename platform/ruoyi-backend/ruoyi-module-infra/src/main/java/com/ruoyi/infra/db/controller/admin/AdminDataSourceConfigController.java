package com.ruoyi.infra.db.controller.admin;

import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.infra.db.model.vo.DataSourceConfigRespVO;
import com.ruoyi.infra.db.model.vo.DataSourceConfigSaveReqVO;
import com.ruoyi.infra.db.model.entity.DataSourceConfigDO;
import com.ruoyi.infra.db.service.DataSourceConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端数据源配置接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 数据源配置")
@RestController("dataSourceConfigController")
@RequestMapping("/infra/data-source-config")
@Validated
public class AdminDataSourceConfigController {

    /**
     * 数据源配置服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DataSourceConfigService dataSourceConfigService;

    /**
     * 创建数据源配置。
     *
     * @param createReqVO 管理端数据源配置创建/修改
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建数据源配置")
    @PreAuthorize("@ss.hasPermission('infra:data-source-config:create')")
    public CommonResult<Long> createDataSourceConfig(@Valid @RequestBody DataSourceConfigSaveReqVO createReqVO) {
        return success(dataSourceConfigService.createDataSourceConfig(createReqVO));
    }

    /**
     * 更新数据源配置。
     *
     * @param updateReqVO 管理端数据源配置创建/修改
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "更新数据源配置")
    @PreAuthorize("@ss.hasPermission('infra:data-source-config:update')")
    public CommonResult<Boolean> updateDataSourceConfig(@Valid @RequestBody DataSourceConfigSaveReqVO updateReqVO) {
        dataSourceConfigService.updateDataSourceConfig(updateReqVO);
        return success(true);
    }

    /**
     * 删除数据源配置。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除数据源配置")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('infra:data-source-config:delete')")
    public CommonResult<Boolean> deleteDataSourceConfig(@RequestParam("id") Long id) {
        dataSourceConfigService.deleteDataSourceConfig(id);
        return success(true);
    }

    /**
     * 批量删除数据源配置。
     *
     * @param ids 编号列表
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除数据源配置")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:data-source-config:delete')")
    public CommonResult<Boolean> deleteDataSourceConfigList(@RequestParam("ids") List<Long> ids) {
        dataSourceConfigService.deleteDataSourceConfigList(ids);
        return success(true);
    }

    /**
     * 获取数据源配置。
     *
     * @param id 编号
     * @return 数据源配置
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得数据源配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('infra:data-source-config:query')")
    public CommonResult<DataSourceConfigRespVO> getDataSourceConfig(@RequestParam("id") Long id) {
        DataSourceConfigDO config = dataSourceConfigService.getDataSourceConfig(id);
        return success(BeanUtils.toBean(config, DataSourceConfigRespVO.class));
    }

    /**
     * 获取数据源配置列表。
     *
     * @return 管理端数据源配置列表
     * @since 1.0.0
     */
    @GetMapping("/list")
    @Operation(summary = "获得数据源配置列表")
    @PreAuthorize("@ss.hasPermission('infra:data-source-config:query')")
    public CommonResult<List<DataSourceConfigRespVO>> getDataSourceConfigList() {
        List<DataSourceConfigDO> list = dataSourceConfigService.getDataSourceConfigList();
        return success(BeanUtils.toBean(list, DataSourceConfigRespVO.class));
    }

}
