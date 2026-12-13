package com.ruoyi.system.user.api;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 供其他模块查询后台用户及校验用户有效性的接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface AdminUserApi {

    /**
     * 通过用户编号 查询用户。
     *
     * @param id 用户编号
     * @return 用户信息
     * @since 1.0.0
     */
    AdminUserRespDTO getUser(Long id);

    /**
     * 通过手机号查询用户。
     *
     * @param mobile 手机号
     * @return 用户信息
     * @since 1.0.0
     */
    AdminUserRespDTO getUserByMobile(String mobile);

    /**
     * 通过用户编号 查询用户下属。
     *
     * @param id 用户编号
     * @return 用户下属用户列表
     * @since 1.0.0
     */
    List<AdminUserRespDTO> getUserListBySubordinate(Long id);

    /**
     * 通过用户编号 查询用户列表。
     *
     * @param ids 用户编号集合
     * @return 用户信息
     * @since 1.0.0
     */
    List<AdminUserRespDTO> getUserList(Collection<Long> ids);

    /**
     * 获取指定部门的用户列表。
     *
     * @param deptIds 部门数组
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserRespDTO> getUserListByDeptIds(Collection<Long> deptIds);

    /**
     * 获取指定岗位的用户列表。
     *
     * @param postIds 岗位数组
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserRespDTO> getUserListByPostIds(Collection<Long> postIds);

    /**
     * 根据昵称模糊搜索用户。
     *
     * @param nickname 昵称关键词
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserRespDTO> getUserListByNickname(String nickname);

    /**
     * 获取指定状态的用户列表。
     *
     * @param status 用户状态
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserRespDTO> getUserListByStatus(Integer status);

    /**
     * 获取用户 Map。
     *
     * @param ids 用户编号数组
     * @return 用户 Map
     * @since 1.0.0
     */
    default Map<Long, AdminUserRespDTO> getUserMap(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        List<AdminUserRespDTO> users = getUserList(ids);
        return CollectionUtils.convertMap(users, AdminUserRespDTO::getId);
    }

    /**
     * 校验用户是否有效。如下情况，视为无效：
     * <p>
     * 1. 用户编号不存在
     * 2. 用户被禁用
     *
     * @param id 用户编号
     * @return 有效的用户信息
     * @since 1.0.0
     */
    AdminUserRespDTO validateUser(Long id);

    /**
     * 校验用户列表是否有效。如下情况，视为无效：
     * <p>
     * 1. 用户编号不存在
     * 2. 用户被禁用
     *
     * @param ids 用户编号数组
     * @since 1.0.0
     */
    void validateUserList(Collection<Long> ids);

}
