package com.ruoyi.system.user.service;

import com.ruoyi.system.user.api.AdminUserApi;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.framework.datapermission.core.util.DataPermissionUtils;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.dept.service.DeptService;
import com.ruoyi.system.user.service.AdminUserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;

/**
 * 后台用户跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class AdminUserApiImpl implements AdminUserApi {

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
     * {@inheritDoc}
     * <p>
     * 忽略数据权限，避免因为过滤，导致无法查询用户。
     *
     * @since 1.0.0
     */
    @Override
    @DataPermission(enable = false)
    public AdminUserRespDTO getUser(Long id) {
        AdminUserDO user = userService.getUser(id);
        return BeanUtils.toBean(user, AdminUserRespDTO.class);
    }

    /**
     * {@inheritDoc}
     * <p>
     * 忽略数据权限，指定手机号的 API 查询用于跨模块数据拼接。
     *
     * @since 1.0.0
     */
    @Override
    @DataPermission(enable = false)
    public AdminUserRespDTO getUserByMobile(String mobile) {
        AdminUserDO user = userService.getUserByMobile(mobile);
        return BeanUtils.toBean(user, AdminUserRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserRespDTO> getUserListBySubordinate(Long id) {
        // 1.1 获取用户负责的部门
        List<DeptDO> depts = deptService.getDeptListByLeaderUserId(id);
        if (CollUtil.isEmpty(depts)) {
            return Collections.emptyList();
        }
        // 1.2 获取所有子部门
        Set<Long> deptIds = convertSet(depts, DeptDO::getDeptId);
        List<DeptDO> childDeptList = deptService.getChildDeptList(deptIds);
        if (CollUtil.isNotEmpty(childDeptList)) {
            deptIds.addAll(convertSet(childDeptList, DeptDO::getDeptId));
        }

        // 2. 获取部门对应的用户信息
        List<AdminUserDO> users = userService.getUserListByDeptIds(deptIds);
        users.removeIf(item -> ObjUtil.equal(item.getUserId(), id)); // 排除自己
        return BeanUtils.toBean(users, AdminUserRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserRespDTO> getUserList(Collection<Long> ids) {
        return DataPermissionUtils.executeIgnore(() -> { // 禁用数据权限。原因是，一般基于指定 id 的 API 查询，都是数据拼接为主
            List<AdminUserDO> users = userService.getUserList(ids);
            return BeanUtils.toBean(users, AdminUserRespDTO.class);
        });
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserRespDTO> getUserListByDeptIds(Collection<Long> deptIds) {
        List<AdminUserDO> users = userService.getUserListByDeptIds(deptIds);
        return BeanUtils.toBean(users, AdminUserRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserRespDTO> getUserListByPostIds(Collection<Long> postIds) {
        List<AdminUserDO> users = userService.getUserListByPostIds(postIds);
        return BeanUtils.toBean(users, AdminUserRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserRespDTO> getUserListByNickname(String nickname) {
        List<AdminUserDO> users = userService.getUserListByNickname(nickname);
        return BeanUtils.toBean(users, AdminUserRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserRespDTO> getUserListByStatus(Integer status) {
        List<AdminUserDO> users = userService.getUserListByStatus(status);
        return BeanUtils.toBean(users, AdminUserRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public AdminUserRespDTO validateUser(Long id) {
        AdminUserDO user = userService.validateUser(id);
        return BeanUtils.toBean(user, AdminUserRespDTO.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateUserList(Collection<Long> ids) {
        userService.validateUserList(ids);
    }

}
