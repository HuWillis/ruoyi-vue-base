package com.ruoyi.system.user.service;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.system.auth.model.vo.AuthRegisterReqVO;
import com.ruoyi.system.user.model.vo.profile.UserProfileUpdatePasswordReqVO;
import com.ruoyi.system.user.model.vo.profile.UserProfileUpdateReqVO;
import com.ruoyi.system.user.model.vo.UserImportExcelVO;
import com.ruoyi.system.user.model.vo.UserImportRespVO;
import com.ruoyi.system.user.model.vo.UserPageReqVO;
import com.ruoyi.system.user.model.vo.UserSaveReqVO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import jakarta.validation.Valid;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台用户服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface AdminUserService {

    /**
     * 创建用户。
     *
     * @param createReqVO 用户信息
     * @return 用户编号
     * @since 1.0.0
     */
    Long createUser(@Valid UserSaveReqVO createReqVO);

    /**
     * 注册用户。
     *
     * @param registerReqVO 用户信息
     * @return 用户信息
     * @since 1.0.0
     */
    AdminUserDO registerUser(@Valid AuthRegisterReqVO registerReqVO);

    /**
     * 修改用户。
     *
     * @param updateReqVO 用户信息
     * @since 1.0.0
     */
    void updateUser(@Valid UserSaveReqVO updateReqVO);

    /**
     * 更新用户的最后登陆信息。
     *
     * @param id 用户编号
     * @param loginIp 登陆 IP
     * @since 1.0.0
     */
    void updateUserLogin(Long id, String loginIp);

    /**
     * 修改用户个人信息。
     *
     * @param id 用户编号
     * @param reqVO 用户个人信息
     * @since 1.0.0
     */
    void updateUserProfile(Long id, @Valid UserProfileUpdateReqVO reqVO);

    /**
     * 修改用户个人密码。
     *
     * @param id 用户编号
     * @param reqVO 更新用户个人密码
     * @since 1.0.0
     */
    void updateUserPassword(Long id, @Valid UserProfileUpdatePasswordReqVO reqVO);

    /**
     * 修改密码。
     *
     * @param id 用户编号
     * @param password 密码
     * @since 1.0.0
     */
    void updateUserPassword(Long id, String password);

    /**
     * 修改状态。
     *
     * @param id 用户编号
     * @param status 状态
     * @since 1.0.0
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 删除用户。
     *
     * @param id 用户编号
     * @since 1.0.0
     */
    void deleteUser(Long id);

    /**
     * 批量删除用户。
     *
     * @param ids 用户编号数组
     * @since 1.0.0
     */
    void deleteUserList(List<Long> ids);

    /**
     * 通过用户名查询用户。
     *
     * @param username 用户名
     * @return 用户信息
     * @since 1.0.0
     */
    AdminUserDO getUserByUsername(String username);

    /**
     * 通过手机号获取用户。
     *
     * @param mobile 手机号
     * @return 用户信息
     * @since 1.0.0
     */
    AdminUserDO getUserByMobile(String mobile);

    /**
     * 获取用户分页列表。
     *
     * @param reqVO 分页条件
     * @return 分页列表
     * @since 1.0.0
     */
    PageResult<AdminUserDO> getUserPage(UserPageReqVO reqVO);

    /**
     * 通过用户编号 查询用户。
     *
     * @param id 用户编号
     * @return 用户信息
     * @since 1.0.0
     */
    AdminUserDO getUser(Long id);

    /**
     * 获取指定部门的用户列表。
     *
     * @param deptIds 部门数组
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserDO> getUserListByDeptIds(Collection<Long> deptIds);

    /**
     * 获取指定岗位的用户列表。
     *
     * @param postIds 岗位数组
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserDO> getUserListByPostIds(Collection<Long> postIds);

    /**
     * 获取用户列表。
     *
     * @param ids 用户编号数组
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserDO> getUserList(Collection<Long> ids);


    /**
     * 获取全部用户列表。
     *
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserDO> getUserListAll();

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

    /**
     * 校验用户存在且未被禁用。
     *
     * @param id 用户编号
     * @return 有效的用户
     * @since 1.0.0
     */
    AdminUserDO validateUser(Long id);

    /**
     * 在授权事务中锁定用户，防止并发保存各自基于过期的角色集合计算差集。
     *
     * @param id 用户编号
     * @since 1.0.0
     */
    void lockEnabledUser(Long id);

    /**
     * 获取用户 Map。
     *
     * @param ids 用户编号数组
     * @return 用户 Map
     * @since 1.0.0
     */
    default Map<Long, AdminUserDO> getUserMap(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new HashMap<>();
        }
        return CollectionUtils.convertMap(getUserList(ids), AdminUserDO::getUserId);
    }

    /**
     * 获取用户列表，基于昵称模糊匹配。
     *
     * @param nickname 昵称
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserDO> getUserListByNickname(String nickname);

    /**
     * 批量导入用户。
     *
     * @param importUsers 导入用户列表
     * @param isUpdateSupport 是否支持更新
     * @return 导入结果
     * @since 1.0.0
     */
    UserImportRespVO importUserList(List<UserImportExcelVO> importUsers, boolean isUpdateSupport);

    /**
     * 获取指定状态的用户列表。
     *
     * @param status 状态
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserDO> getUserListByStatus(Integer status);

    /**
     * 获取指定状态和部门的用户列表。
     *
     * @param status 状态
     * @param deptId 部门编号，{@code null} 表示不筛选部门
     * @return 用户列表
     * @since 1.0.0
     */
    List<AdminUserDO> getUserListByStatus(Integer status, @Nullable Long deptId);

    /**
     * 判断密码是否匹配。
     *
     * @param rawPassword 未加密的密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     * @since 1.0.0
     */
    boolean isPasswordMatch(String rawPassword, String encodedPassword);

}
