package com.ruoyi.system.permission.controller.admin;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.system.permission.model.vo.PermissionAssignRoleDataScopeReqVO;
import com.ruoyi.system.permission.model.vo.PermissionAssignRoleMenuReqVO;
import com.ruoyi.system.permission.model.vo.PermissionAssignUserRoleReqVO;
import com.ruoyi.system.permission.service.PermissionService;
import com.ruoyi.system.tenant.service.TenantService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.Set;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端权限接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 权限")
@RestController("permissionController")
@RequestMapping("/system/permission")
public class AdminPermissionController {

    /**
     * 权限服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PermissionService permissionService;
    /**
     * 租户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantService tenantService;

    /**
     * 获取角色拥有的菜单编号。
     *
     * @param roleId 角色编号
     * @return 匹配记录集合
     * @since 1.0.0
     */
    @Operation(summary = "获得角色拥有的菜单编号")
    @Parameter(name = "roleId", description = "角色编号", required = true)
    @GetMapping("/list-role-menus")
    @PreAuthorize("@ss.hasPermission('system:permission:assign-role-menu')")
    public CommonResult<Set<Long>> getRoleMenuList(@RequestParam("roleId") Long roleId) {
        return success(permissionService.getRoleMenuListByRoleId(roleId));
    }

    /**
     * 赋予角色菜单。
     *
     * @param reqVO 管理端赋予角色菜单
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PostMapping("/assign-role-menu")
    @Operation(summary = "赋予角色菜单")
    @PreAuthorize("@ss.hasPermission('system:permission:assign-role-menu')")
    public CommonResult<Boolean> assignRoleMenu(@Validated @RequestBody PermissionAssignRoleMenuReqVO reqVO) {
        // 开启多租户的情况下，需要过滤掉未开通的菜单
        tenantService.handleTenantMenu(menuIds -> reqVO.getMenuIds().removeIf(menuId -> !CollUtil.contains(menuIds, menuId)));

        // 执行菜单的分配
        permissionService.assignRoleMenu(reqVO.getRoleId(), reqVO.getMenuIds());
        return success(true);
    }

    /**
     * 赋予角色数据权限。
     *
     * @param reqVO 管理端赋予角色数据权限
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PostMapping("/assign-role-data-scope")
    @Operation(summary = "赋予角色数据权限")
    @PreAuthorize("@ss.hasPermission('system:permission:assign-role-data-scope')")
    public CommonResult<Boolean> assignRoleDataScope(@Valid @RequestBody PermissionAssignRoleDataScopeReqVO reqVO) {
        permissionService.assignRoleDataScope(reqVO.getRoleId(), reqVO.getDataScope(), reqVO.getDataScopeDeptIds());
        return success(true);
    }

    /**
     * 获取管理员拥有的角色编号列表。
     *
     * @param userId 用户编号
     * @return 匹配记录集合
     * @since 1.0.0
     */
    @Operation(summary = "获得管理员拥有的角色编号列表")
    @Parameter(name = "userId", description = "用户编号", required = true)
    @GetMapping("/list-user-roles")
    @PreAuthorize("@ss.hasPermission('system:permission:assign-user-role')")
    public CommonResult<Set<Long>> listAdminRoles(@RequestParam("userId") Long userId) {
        return success(permissionService.getUserRoleIdListByUserId(userId));
    }

    /**
     * 赋予用户角色。
     *
     * @param reqVO 管理端赋予用户角色
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @Operation(summary = "赋予用户角色")
    @PostMapping("/assign-user-role")
    @PreAuthorize("@ss.hasPermission('system:permission:assign-user-role')")
    public CommonResult<Boolean> assignUserRole(@Validated @RequestBody PermissionAssignUserRoleReqVO reqVO) {
        permissionService.assignUserRole(reqVO.getUserId(), reqVO.getRoleIds());
        return success(true);
    }

}
