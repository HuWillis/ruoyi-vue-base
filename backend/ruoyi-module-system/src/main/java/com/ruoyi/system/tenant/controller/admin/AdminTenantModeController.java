package com.ruoyi.system.tenant.controller.admin;

import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.tenant.service.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 在两种运行模式下向已登录用户提供当前身份的菜单管理范围。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RestController
@RequestMapping("/system/tenant")
@RequiredArgsConstructor
public class AdminTenantModeController {

    /**
     * 核对当前操作身份对应的租户类型。
     *
     * @since 1.0.0
     */
    private final TenantService tenantService;

    /**
     * 返回当前操作上下文是否允许维护平台目录，供管理页面选择可编辑的字段。
     *
     * @return 仅系统租户自身为真
     * @since 1.0.0
     */
    @GetMapping("/is-platform")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "查询当前操作上下文是否为平台")
    public CommonResult<Boolean> isPlatform() {
        Long id = TenantContextHolder.getTenantId();
        TenantDO tenant = id == null ? null : tenantService.getTenant(id);
        return success(tenant != null && TenantDO.PACKAGE_ID_SYSTEM.equals(tenant.getPackageId()));
    }

}
