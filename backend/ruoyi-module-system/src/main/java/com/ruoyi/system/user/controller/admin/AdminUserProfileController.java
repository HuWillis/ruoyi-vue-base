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

@Tag(name = "管理后台 - 用户个人中心")
@RestController("userProfileController")
@RequestMapping("/system/user/profile")
@Validated
@Slf4j
public class AdminUserProfileController {

    @Resource
    private AdminUserService userService;
    @Resource
    private DeptService deptService;
    @Resource
    private PostService postService;
    @Resource
    private PermissionService permissionService;
    @Resource
    private RoleService roleService;

    @GetMapping("/get")
    @Operation(summary = "获得登录用户信息")
    @DataPermission(enable = false) // 关闭数据权限，避免只查看自己时，查询不到部门。
    public CommonResult<UserProfileRespVO> getUserProfile() {
        // 获得用户基本信息
        AdminUserDO user = userService.getUser(getLoginUserId());
        // 获得用户角色
        List<RoleDO> userRoles = roleService.getRoleListFromCache(permissionService.getUserRoleIdListByUserId(user.getId()));
        // 获得部门信息
        DeptDO dept = user.getDeptId() != null ? deptService.getDept(user.getDeptId()) : null;
        // 获得岗位信息
        List<PostDO> posts = CollUtil.isNotEmpty(user.getPostIds()) ? postService.getPostList(user.getPostIds()) : null;
        return success(UserConvert.INSTANCE.convert(user, userRoles, dept, posts));
    }

    @PutMapping("/update")
    @Operation(summary = "修改用户个人信息")
    public CommonResult<Boolean> updateUserProfile(@Valid @RequestBody UserProfileUpdateReqVO reqVO) {
        userService.updateUserProfile(getLoginUserId(), reqVO);
        return success(true);
    }

    @PutMapping("/update-password")
    @Operation(summary = "修改用户个人密码")
    public CommonResult<Boolean> updateUserProfilePassword(@Valid @RequestBody UserProfileUpdatePasswordReqVO reqVO) {
        userService.updateUserPassword(getLoginUserId(), reqVO);
        return success(true);
    }

}
