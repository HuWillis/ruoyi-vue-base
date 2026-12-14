package com.ruoyi.system.user.controller.admin;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.system.user.model.vo.profile.UserProfileRespVO;
import com.ruoyi.system.user.model.vo.profile.UserProfileUpdatePasswordReqVO;
import com.ruoyi.system.user.model.vo.profile.UserProfileUpdateReqVO;
import com.ruoyi.system.user.convert.UserConvert;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.dept.model.entity.PostDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.dept.service.DeptService;
import com.ruoyi.system.dept.service.PostService;
import com.ruoyi.system.permission.service.PermissionService;
import com.ruoyi.system.permission.service.RoleService;
import com.ruoyi.system.user.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理端用户个人中心接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 用户个人中心")
@RestController("userProfileController")
@RequestMapping("/system/user/profile")
@Validated
@Slf4j
public class AdminUserProfileController {

    /**
     * 后台用户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserService userService;
    /**
     * 部门服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DeptService deptService;
    /**
     * 岗位服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PostService postService;
    /**
     * 权限服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PermissionService permissionService;
    /**
     * 角色服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private RoleService roleService;

    /**
     * 获取登录用户信息。
     * <p>
     * 关闭数据权限，避免只查看自己时，查询不到部门。
     *
     * @return 登录用户信息
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得登录用户信息")
    @DataPermission(enable = false)
    public CommonResult<UserProfileRespVO> getUserProfile() {
        // 获得用户基本信息
        AdminUserDO user = userService.getUser(getLoginUserId());
        // 获得用户角色
        List<RoleDO> userRoles = roleService.getRoleListFromCache(permissionService.getUserRoleIdListByUserId(user.getUserId()));
        // 获得部门信息
        DeptDO dept = user.getDeptId() != null ? deptService.getDept(user.getDeptId()) : null;
        // 获得岗位信息
        List<PostDO> posts = CollUtil.isNotEmpty(user.getPostIds()) ? postService.getPostList(user.getPostIds()) : null;
        return success(UserConvert.INSTANCE.convert(user, userRoles, dept, posts));
    }

    /**
     * 修改用户个人信息。
     *
     * @param reqVO 管理端用户个人信息更新
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "修改用户个人信息")
    public CommonResult<Boolean> updateUserProfile(@Valid @RequestBody UserProfileUpdateReqVO reqVO) {
        userService.updateUserProfile(getLoginUserId(), reqVO);
        return success(true);
    }

    /**
     * 修改用户个人密码。
     *
     * @param reqVO 管理端用户个人中心更新密码
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update-password")
    @Operation(summary = "修改用户个人密码")
    public CommonResult<Boolean> updateUserProfilePassword(@Valid @RequestBody UserProfileUpdatePasswordReqVO reqVO) {
        userService.updateUserPassword(getLoginUserId(), reqVO);
        return success(true);
    }

}
