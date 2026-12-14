package com.ruoyi.system.tenant.controller.admin;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import com.ruoyi.framework.tenant.core.web.PlatformOnly;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackagePageReqVO;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackageRespVO;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackageSaveReqVO;
import com.ruoyi.system.tenant.model.vo.packages.TenantPackageSimpleRespVO;
import com.ruoyi.system.tenant.model.entity.TenantPackageDO;
import com.ruoyi.system.tenant.service.TenantPackageService;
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
 * 管理端租户套餐接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 租户套餐")
@PlatformOnly
@ConditionalOnProperty(prefix = "ruoyi.tenant", value = "enable", matchIfMissing = true)
@RestController("tenantPackageController")
@RequestMapping("/system/tenant-package")
@Validated
public class AdminTenantPackageController {

    /**
     * 租户套餐服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantPackageService tenantPackageService;

    /**
     * 创建租户套餐。
     *
     * @param createReqVO 管理端租户套餐创建/修改
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建租户套餐")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:create')")
    public CommonResult<Long> createTenantPackage(@Valid @RequestBody TenantPackageSaveReqVO createReqVO) {
        return success(tenantPackageService.createTenantPackage(createReqVO));
    }

    /**
     * 更新租户套餐。
     *
     * @param updateReqVO 管理端租户套餐创建/修改
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "更新租户套餐")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:update')")
    public CommonResult<Boolean> updateTenantPackage(@Valid @RequestBody TenantPackageSaveReqVO updateReqVO) {
        tenantPackageService.updateTenantPackage(updateReqVO);
        return success(true);
    }

    /**
     * 删除租户套餐。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除租户套餐")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('system:tenant-package:delete')")
    public CommonResult<Boolean> deleteTenantPackage(@RequestParam("id") Long id) {
        tenantPackageService.deleteTenantPackage(id);
        return success(true);
    }

    /**
     * 批量删除租户套餐。
     *
     * @param ids 编号列表
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete-list")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @Operation(summary = "批量删除租户套餐")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:delete')")
    public CommonResult<Boolean> deleteTenantPackageList(@RequestParam("ids") List<Long> ids) {
        tenantPackageService.deleteTenantPackageList(ids);
        return success(true);
    }

    /**
     * 获取租户套餐。
     *
     * @param id 编号
     * @return 租户套餐
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得租户套餐")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:query')")
    public CommonResult<TenantPackageRespVO> getTenantPackage(@RequestParam("id") Long id) {
        TenantPackageDO tenantPackage = tenantPackageService.getTenantPackage(id);
        return success(BeanUtils.toBean(tenantPackage, TenantPackageRespVO.class));
    }

    /**
     * 获取租户套餐分页。
     *
     * @param pageVO 管理端租户套餐分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得租户套餐分页")
    @PreAuthorize("@ss.hasPermission('system:tenant-package:query')")
    public CommonResult<PageResult<TenantPackageRespVO>> getTenantPackagePage(@Valid TenantPackagePageReqVO pageVO) {
        PageResult<TenantPackageDO> pageResult = tenantPackageService.getTenantPackagePage(pageVO);
        return success(BeanUtils.toBean(pageResult, TenantPackageRespVO.class));
    }

    /**
     * 获取租户套餐精简信息列表。
     *
     * @return 管理端租户套餐精简列表
     * @since 1.0.0
     */
    @GetMapping({"/get-simple-list", "simple-list"})
    @Operation(summary = "获取租户套餐精简信息列表", description = "只包含被开启的租户套餐，主要用于前端的下拉选项")
    public CommonResult<List<TenantPackageSimpleRespVO>> getTenantPackageList() {
        List<TenantPackageDO> list = tenantPackageService.getTenantPackageListByStatus(CommonStatusEnum.ENABLE.getStatus());
        return success(BeanUtils.toBean(list, TenantPackageSimpleRespVO.class));
    }

}
