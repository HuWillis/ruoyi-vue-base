package com.ruoyi.system.user.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.exception.ErrorCode;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.common.util.object.ObjectUtils;
import com.ruoyi.common.util.validation.ValidationUtils;
import com.ruoyi.framework.datapermission.core.util.DataPermissionUtils;
import com.ruoyi.infra.config.api.ConfigApi;
import com.ruoyi.system.auth.model.vo.AuthRegisterReqVO;
import com.ruoyi.system.common.constants.DictTypeConstants;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.system.user.model.vo.profile.UserProfileUpdatePasswordReqVO;
import com.ruoyi.system.user.model.vo.profile.UserProfileUpdateReqVO;
import com.ruoyi.system.user.model.vo.UserImportExcelVO;
import com.ruoyi.system.user.model.vo.UserImportRespVO;
import com.ruoyi.system.user.model.vo.UserPageReqVO;
import com.ruoyi.system.user.model.vo.UserSaveReqVO;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.dept.model.entity.UserPostDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.dept.mapper.UserPostMapper;
import com.ruoyi.system.user.mapper.AdminUserMapper;
import com.ruoyi.system.permission.model.enums.RoleCodeEnum;
import com.ruoyi.system.user.messaging.producer.AdminUserProducer;
import com.ruoyi.system.dept.service.DeptService;
import com.ruoyi.system.dept.service.PostService;
import com.ruoyi.system.oauth2.service.OAuth2TokenService;
import com.ruoyi.system.permission.service.PermissionService;
import com.ruoyi.system.permission.service.RoleService;
import com.ruoyi.system.tenant.service.TenantService;
import com.google.common.annotations.VisibleForTesting;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.util.collection.CollectionUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static com.ruoyi.system.common.constants.LogRecordConstants.*;

/**
 * 管理后台用户的创建、维护、权限关联与导入。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service("adminUserService")
@Slf4j
public class AdminUserServiceImpl implements AdminUserService {

    /**
     * 新建用户时读取初始密码的系统配置键。
     *
     * @since 1.0.0
     */
    static final String USER_INIT_PASSWORD_KEY = "system.user.init-password";

    /**
     * 控制后台账号自助注册的系统配置键。
     *
     * @since 1.0.0
     */
    static final String USER_REGISTER_ENABLED_KEY = "system.user.register-enabled";

    /**
     * 后台用户数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserMapper userMapper;

    /**
     * 按当前租户校验用户可选的字典编码。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataApi dictDataApi;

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
     * 密码编码器。
     *
     * @since 1.0.0
     */
    @Resource
    private PasswordEncoder passwordEncoder;
    /**
     * 租户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 延迟，避免循环依赖报错
    private TenantService tenantService;
    /**
     * OAuth2 令牌服务。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 懒加载，避免循环依赖
    private OAuth2TokenService oauth2TokenService;

    /**
     * 用户岗位数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private UserPostMapper userPostMapper;

    /**
     * 参数配置跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ConfigApi configApi;

    /**
     * 后台用户生产者。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserProducer adminUserProducer;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    @LogRecord(type = SYSTEM_USER_TYPE, subType = SYSTEM_USER_CREATE_SUB_TYPE, bizNo = "{{#user.userId}}",
            success = SYSTEM_USER_CREATE_SUCCESS)
    public Long createUser(UserSaveReqVO createReqVO) {
        loadAccountQuota().check(0);
        // 1.2 校验正确性
        validateUserForCreateOrUpdate(null, createReqVO.getUsername(),
                createReqVO.getMobile(), createReqVO.getEmail(), createReqVO.getDeptId(), createReqVO.getPostIds());
        validateSexChange(null, createReqVO.getSex());
        // 2.1 插入用户
        AdminUserDO user = BeanUtils.toBean(createReqVO, AdminUserDO.class);
        user.setStatus(CommonStatusEnum.ENABLE.getStatus()); // 默认开启
        user.setPassword(encodePassword(createReqVO.getPassword())); // 加密密码
        userMapper.insert(user.setUserId(null));
        // 2.2 插入关联岗位
        if (CollectionUtil.isNotEmpty(user.getPostIds())) {
            userPostMapper.insertBatch(convertList(user.getPostIds(),
                    postId -> new UserPostDO().setUserId(user.getUserId()).setPostId(postId)));
        }

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("user", user);
        return user.getUserId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public AdminUserDO registerUser(AuthRegisterReqVO registerReqVO) {
        // 1.1 校验是否开启注册
        if (ObjUtil.notEqual(configApi.getConfigValueByKey(USER_REGISTER_ENABLED_KEY), "true")) {
            throw exception(USER_REGISTER_DISABLED);
        }
        loadAccountQuota().check(0);
        // 1.3 校验正确性
        validateUserForCreateOrUpdate(null, registerReqVO.getUsername(), null, null, null, null);

        // 2. 插入用户
        AdminUserDO user = BeanUtils.toBean(registerReqVO, AdminUserDO.class);
        user.setStatus(CommonStatusEnum.ENABLE.getStatus()); // 默认开启
        user.setPassword(encodePassword(registerReqVO.getPassword())); // 加密密码
        userMapper.insert(user);
        return user;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    @LogRecord(type = SYSTEM_USER_TYPE, subType = SYSTEM_USER_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = SYSTEM_USER_UPDATE_SUCCESS)
    public void updateUser(UserSaveReqVO updateReqVO) {
        updateReqVO.setPassword(null); // 特殊：此处不更新密码
        // 1. 校验正确性
        AdminUserDO oldUser = validateUserForCreateOrUpdate(updateReqVO.getId(), updateReqVO.getUsername(),
                updateReqVO.getMobile(), updateReqVO.getEmail(), updateReqVO.getDeptId(), updateReqVO.getPostIds());
        validateSexChange(oldUser, updateReqVO.getSex());

        // 2.1 更新用户
        AdminUserDO updateObj = BeanUtils.toBean(updateReqVO, AdminUserDO.class);
        if (userMapper.updateById(updateObj) == 0) {
            throw exception(USER_NOT_EXISTS);
        }
        // 省略或 null 保留原岗位，显式空集合同时清空岗位快照与关联。
        if (updateObj.getPostIds() != null) {
            updateUserPost(updateReqVO.getId(), updateObj.getPostIds());
        }
        // 2.3 昵称 / 头像变化时，发送消息供下游订阅（如 IM 模块推 FRIEND_INFO_UPDATED）
        publishUserProfileUpdatedIfChanged(oldUser, updateReqVO.getNickname(), updateReqVO.getAvatar());

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, BeanUtils.toBean(oldUser, UserSaveReqVO.class));
        LogRecordContext.putVariable("user", oldUser);
    }

    /**
     * 更新用户行已取得行锁，按 READ_COMMITTED 读取等待期间提交的岗位关联。
     *
     * @param userId 用户编号
     * @param postIds 保存后的完整岗位集合
     * @since 1.0.0
     */
    private void updateUserPost(Long userId, Set<Long> postIds) {
        Set<Long> dbPostIds = convertSet(userPostMapper.selectListByUserId(userId), UserPostDO::getPostId);
        Collection<Long> createPostIds = CollUtil.subtract(postIds, dbPostIds);
        Collection<Long> deletePostIds = CollUtil.subtract(dbPostIds, postIds);
        // 执行新增和删除。对于已经授权的岗位，不用做任何处理
        if (!CollectionUtil.isEmpty(createPostIds)) {
            userPostMapper.insertBatch(convertList(createPostIds,
                    postId -> new UserPostDO().setUserId(userId).setPostId(postId)));
        }
        if (!CollectionUtil.isEmpty(deletePostIds)) {
            userPostMapper.deleteByUserIdAndPostId(userId, deletePostIds);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateUserLogin(Long id, String loginIp) {
        userMapper.updateById(new AdminUserDO().setUserId(id).setLoginIp(loginIp).setLoginDate(LocalDateTime.now()));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateUserProfile(Long id, UserProfileUpdateReqVO reqVO) {
        // 1. 校验正确性
        AdminUserDO oldUser = validateUserExists(id);
        validateEmailUnique(id, reqVO.getEmail());
        validateMobileUnique(id, reqVO.getMobile());
        validateSexChange(oldUser, reqVO.getSex());

        // 2. 执行更新
        userMapper.updateById(BeanUtils.toBean(reqVO, AdminUserDO.class).setUserId(id));

        // 3. 昵称 / 头像变化时，发送消息供下游订阅（如 IM 模块推 FRIEND_INFO_UPDATED）
        publishUserProfileUpdatedIfChanged(oldUser, reqVO.getNickname(), reqVO.getAvatar());
    }

    /**
     * 仅当 nickname 或 avatar 跟旧值不一致时，发送 AdminUserProfileUpdateMessage。
     *
     * @param oldUser 管理后台的用户持久化对象
     * @param newNickname 新昵称
     * @param newAvatar 更新后的头像地址
     * @since 1.0.0
     */
    private void publishUserProfileUpdatedIfChanged(AdminUserDO oldUser, String newNickname, String newAvatar) {
        boolean nicknameChanged = newNickname != null && !ObjUtil.equal(oldUser.getNickname(), newNickname);
        boolean avatarChanged = newAvatar != null && !ObjUtil.equal(oldUser.getAvatar(), newAvatar);
        if (!nicknameChanged && !avatarChanged) {
            return;
        }
        adminUserProducer.sendUserProfileUpdateMessage(oldUser.getUserId(),
                nicknameChanged ? newNickname : null,
                avatarChanged ? newAvatar : null);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateUserPassword(Long id, UserProfileUpdatePasswordReqVO reqVO) {
        // 校验旧密码密码
        validateOldPassword(id, reqVO.getOldPassword());
        // 执行更新
        AdminUserDO updateObj = new AdminUserDO().setUserId(id);
        updateObj.setPassword(encodePassword(reqVO.getNewPassword())); // 加密密码
        userMapper.updateById(updateObj);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @LogRecord(type = SYSTEM_USER_TYPE, subType = SYSTEM_USER_UPDATE_PASSWORD_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_USER_UPDATE_PASSWORD_SUCCESS)
    public void updateUserPassword(Long id, String password) {
        // 1. 校验用户存在
        AdminUserDO user = validateUserExists(id);

        // 2. 更新密码
        AdminUserDO updateObj = new AdminUserDO();
        updateObj.setUserId(id);
        updateObj.setPassword(encodePassword(password)); // 加密密码
        userMapper.updateById(updateObj);

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("nickname", user.getNickname());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    // MySQL 默认的 REPEATABLE_READ 会沿用首次查询的快照，可能漏掉账号校验后、状态更新前提交的令牌。
    // READ_COMMITTED 让撤权查询读取当时已提交的令牌，将这些令牌一并作废。
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void updateUserStatus(Long id, Integer status) {
        // 1.1 校验用户存在
        validateUserExists(id);
        // 1.2 管理员不能禁用
        if (CommonStatusEnum.isDisable(status)) {
            validateUserNotAdmin(id, USER_ADMIN_NOT_ALLOW_DISABLE);
        }

        // 2. 更新状态
        AdminUserDO updateObj = new AdminUserDO();
        updateObj.setUserId(id);
        updateObj.setStatus(status);
        int updated = userMapper.updateById(updateObj);

        // 3. 如果是禁用用户，则删除其 Token 信息
        if (updated > 0 && CommonStatusEnum.isDisable(status)) {
            oauth2TokenService.removeAdminUserTokens(Collections.singletonList(id));
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    // MySQL 默认的 REPEATABLE_READ 会沿用首次查询的快照，可能漏掉账号校验后、状态更新前提交的令牌。
    // READ_COMMITTED 让撤权查询读取当时已提交的令牌，将这些令牌一并作废。
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    @LogRecord(type = SYSTEM_USER_TYPE, subType = SYSTEM_USER_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = SYSTEM_USER_DELETE_SUCCESS)
    public void deleteUser(Long id) {
        // 1.1 校验用户存在
        AdminUserDO user = validateUserExists(id);
        // 1.2 管理员不能删除
        validateUserNotAdmin(id, USER_ADMIN_NOT_ALLOW_DELETE);

        // 2.1 删除用户
        if (userMapper.deleteById(id) == 0) {
            throw exception(USER_NOT_EXISTS);
        }
        oauth2TokenService.removeAdminUserTokens(Collections.singletonList(id));
        // 2.2 删除用户关联数据
        permissionService.processUserDeleted(id);
        // 2.2 删除用户岗位
        userPostMapper.deleteByUserId(id);

        // 3. 记录操作日志上下文
        LogRecordContext.putVariable("user", user);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    // MySQL 默认的 REPEATABLE_READ 会沿用首次查询的快照，可能漏掉账号校验后、状态更新前提交的令牌。
    // READ_COMMITTED 让撤权查询读取当时已提交的令牌，将这些令牌一并作废。
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public void deleteUserList(List<Long> ids) {
        // 1. 校验不能删除管理员
        ids.forEach(id -> validateUserNotAdmin(id, USER_ADMIN_NOT_ALLOW_DELETE));

        // 2. 删除用户并记录实际受影响的账号，避免账号数据权限变化时误撤权
        List<Long> deletedUserIds = new ArrayList<>();
        ids.stream().filter(Objects::nonNull).distinct().sorted().forEach(id -> {
            if (userMapper.deleteById(id) > 0) {
                deletedUserIds.add(id);
            }
        });
        oauth2TokenService.removeAdminUserTokens(deletedUserIds);

        // 3. 批量删除用户关联数据
        deletedUserIds.forEach(id -> {
            permissionService.processUserDeleted(id);
            userPostMapper.deleteByUserId(id);
        });
    }

    /**
     * 校验用户不后台。
     *
     * @param id 编号
     * @param errorCode 错误码
     * @since 1.0.0
     */
    private void validateUserNotAdmin(Long id, ErrorCode errorCode) {
        Set<Long> roleIds = permissionService.getUserRoleIdListByUserId(id);
        if (CollUtil.isEmpty(roleIds)) {
            return;
        }
        for (RoleDO role : roleService.getRoleList(roleIds)) {
            if (ObjectUtils.equalsAny(role.getCode(),
                    RoleCodeEnum.SUPER_ADMIN.getCode(), RoleCodeEnum.TENANT_ADMIN.getCode())) {
                throw exception(errorCode);
            }
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public AdminUserDO getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public AdminUserDO getUserByMobile(String mobile) {
        return userMapper.selectByMobile(mobile);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<AdminUserDO> getUserPage(UserPageReqVO reqVO) {
        // 如果有角色编号，查询角色对应的用户编号
        Set<Long> userIds = null;
        if (reqVO.getRoleId() != null) {
            userIds = permissionService.getUserRoleIdListByRoleId(singleton(reqVO.getRoleId()));
            if (CollUtil.isEmpty(userIds)) {
                return PageResult.empty();
            }
        }

        // 分页查询
        return userMapper.selectPage(reqVO, getDeptCondition(reqVO.getDeptId()), userIds);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public AdminUserDO getUser(Long id) {
        return userMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserDO> getUserListByDeptIds(Collection<Long> deptIds) {
        if (CollUtil.isEmpty(deptIds)) {
            return Collections.emptyList();
        }
        return userMapper.selectListByDeptIds(deptIds);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserDO> getUserListByPostIds(Collection<Long> postIds) {
        if (CollUtil.isEmpty(postIds)) {
            return Collections.emptyList();
        }
        Set<Long> userIds = convertSet(userPostMapper.selectListByPostIds(postIds), UserPostDO::getUserId);
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        return userMapper.selectByIds(userIds);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserDO> getUserList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return userMapper.selectByIds(ids);
    }

    /**
     * 查询全部用户。
     *
     * @return 管理后台的用户列表
     * @since 1.0.0
     */
    public List<AdminUserDO> getUserListAll() {
        return userMapper.selectList();
    }


    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public AdminUserDO validateUser(Long id) {
        return requireEnabledUser(userMapper.selectById(id));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void lockEnabledUser(Long id) {
        requireEnabledUser(userMapper.selectOneForUpdate(AdminUserDO::getUserId, id));
    }

    /**
     * 保证普通校验和授权锁定对不存在或停用的用户返回相同错误。
     *
     * @param user 当前租户的用户记录
     * @return 已启用的用户
     * @since 1.0.0
     */
    private AdminUserDO requireEnabledUser(AdminUserDO user) {
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        if (!CommonStatusEnum.ENABLE.getStatus().equals(user.getStatus())) {
            throw exception(USER_IS_DISABLE, user.getNickname());
        }
        return user;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validateUserList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        // 获得岗位信息
        List<AdminUserDO> users = userMapper.selectByIds(ids);
        Map<Long, AdminUserDO> userMap = CollectionUtils.convertMap(users, AdminUserDO::getUserId);
        ids.forEach(id -> {
            AdminUserDO user = userMap.get(id);
            if (user == null) {
                throw exception(USER_NOT_EXISTS);
            }
            if (!CommonStatusEnum.ENABLE.getStatus().equals(user.getStatus())) {
                throw exception(USER_IS_DISABLE, user.getNickname());
            }
        });
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserDO> getUserListByNickname(String nickname) {
        return userMapper.selectListByNickname(nickname);
    }

    /**
     * 获取部门条件：查询指定部门的子部门编号集合，包括自身。
     *
     * @param deptId 部门编号
     * @return 部门编号集合
     * @since 1.0.0
     */
    private Set<Long> getDeptCondition(Long deptId) {
        if (deptId == null) {
            return Collections.emptySet();
        }
        Set<Long> deptIds = convertSet(deptService.getChildDeptList(deptId), DeptDO::getDeptId);
        deptIds.add(deptId); // 包括自身
        return deptIds;
    }

    /**
     * 校验新增或更新时的用户信息。
     *
     * @param id 编号
     * @param username 用户账号
     * @param mobile 手机号码
     * @param email 电子邮箱
     * @param deptId 部门编号
     * @param postIds 岗位编号集合
     * @return 管理后台的用户持久化对象
     * @since 1.0.0
     */
    private AdminUserDO validateUserForCreateOrUpdate(Long id, String username, String mobile, String email,
                                               Long deptId, Set<Long> postIds) {
        // 关闭数据权限，避免因为没有数据权限，查询不到数据，进而导致唯一校验不正确
        return DataPermissionUtils.executeIgnore(() -> {
            // 校验用户存在
            AdminUserDO user = validateUserExists(id);
            // 校验用户名唯一
            validateUsernameUnique(id, username);
            // 校验手机号唯一
            validateMobileUnique(id, mobile);
            // 校验邮箱唯一
            validateEmailUnique(id, email);
            // 校验部门处于开启状态
            deptService.validateDeptList(CollectionUtils.singleton(deptId));
            // 校验岗位处于开启状态
            postService.validatePostList(postIds);
            return user;
        });
    }

    /**
     * 校验用户是否存在。
     *
     * @param id 编号
     * @return 管理后台的用户持久化对象，无结果时为 null
     * @since 1.0.0
     */
    @VisibleForTesting
    AdminUserDO validateUserExists(Long id) {
        if (id == null) {
            return null;
        }
        AdminUserDO user = userMapper.selectById(id);
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        return user;
    }

    /**
     * 校验用户名是否唯一。
     *
     * @param id 编号
     * @param username 用户账号
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateUsernameUnique(Long id, String username) {
        if (StrUtil.isBlank(username)) {
            return;
        }
        AdminUserDO user = userMapper.selectByUsername(username);
        if (user == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的用户
        if (id == null) {
            throw exception(USER_USERNAME_EXISTS);
        }
        if (!user.getUserId().equals(id)) {
            throw exception(USER_USERNAME_EXISTS);
        }
    }

    /**
     * 校验电子邮箱是否唯一。
     *
     * @param id 编号
     * @param email 电子邮箱
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateEmailUnique(Long id, String email) {
        if (StrUtil.isBlank(email)) {
            return;
        }
        AdminUserDO user = userMapper.selectByEmail(email);
        if (user == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的用户
        if (id == null) {
            throw exception(USER_EMAIL_EXISTS);
        }
        if (!user.getUserId().equals(id)) {
            throw exception(USER_EMAIL_EXISTS);
        }
    }

    /**
     * 校验手机号是否唯一。
     *
     * @param id 编号
     * @param mobile 手机号码
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateMobileUnique(Long id, String mobile) {
        if (StrUtil.isBlank(mobile)) {
            return;
        }
        AdminUserDO user = userMapper.selectByMobile(mobile);
        if (user == null) {
            return;
        }
        // 如果 id 为空，说明不用比较是否为相同 id 的用户
        if (id == null) {
            throw exception(USER_MOBILE_EXISTS);
        }
        if (!user.getUserId().equals(id)) {
            throw exception(USER_MOBILE_EXISTS);
        }
    }

    /**
     * 校验旧密码。
     *
     * @param id 用户 id
     * @param oldPassword 旧密码
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateOldPassword(Long id, String oldPassword) {
        AdminUserDO user = userMapper.selectById(id);
        if (user == null) {
            throw exception(USER_NOT_EXISTS);
        }
        if (!isPasswordMatch(oldPassword, user.getPassword())) {
            throw exception(USER_PASSWORD_FAILED);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    // MySQL 默认的 REPEATABLE_READ 会沿用首次查询的快照，可能漏掉账号校验后、状态更新前提交的令牌。
    // READ_COMMITTED 让撤权查询读取当时已提交的令牌，将这些令牌一并作废。
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public UserImportRespVO importUserList(List<UserImportExcelVO> importUsers, boolean isUpdateSupport) {
        if (CollUtil.isEmpty(importUsers)) {
            throw exception(USER_IMPORT_LIST_IS_EMPTY);
        }
        // 1.2 初始化密码不能为空
        String initPassword = configApi.getConfigValueByKey(USER_INIT_PASSWORD_KEY);
        if (StrUtil.isEmpty(initPassword)) {
            throw exception(USER_IMPORT_INIT_PASSWORD);
        }

        // 2. 遍历，逐个创建 or 更新
        UserImportRespVO respVO = UserImportRespVO.builder().createUsernames(new ArrayList<>())
                .updateUsernames(new ArrayList<>()).failureUsernames(new LinkedHashMap<>()).build();
        AtomicInteger index = new AtomicInteger(1);
        Set<Long> disabledUserIds = new LinkedHashSet<>();
        AccountQuota quota = loadAccountQuota();
        Set<Integer> validatedSexCodes = new HashSet<>();
        importUsers.forEach(importUser -> {
            int currentIndex = index.getAndIncrement();
            // 2.1.1 校验字段是否符合要求
            try {
                ValidationUtils.validate(BeanUtils.toBean(importUser, UserSaveReqVO.class).setPassword(initPassword));
            } catch (ConstraintViolationException ex) {
                String key = StrUtil.blankToDefault(importUser.getUsername(), "第 " + currentIndex + " 行");
                respVO.getFailureUsernames().put(key, ex.getMessage());
                return;
            }
            // 按登录名定位本次导入的用户。更新时排除本人，仍需校验其他用户的联系方式。
            AdminUserDO existUser = userMapper.selectByUsername(importUser.getUsername());
            if (existUser != null && !isUpdateSupport) {
                respVO.getFailureUsernames().put(importUser.getUsername(), USER_USERNAME_EXISTS.getMsg());
                return;
            }
            try {
                if (existUser == null) {
                    quota.check(respVO.getCreateUsernames().size());
                }
                Long userId = existUser == null ? null : existUser.getUserId();
                validateUserForCreateOrUpdate(userId, null, importUser.getMobile(), importUser.getEmail(),
                        importUser.getDeptId(), null);
                Integer sex = importUser.getSex();
                // 只复用已通过校验的编码，保留历史值的行不能为后续新增行放行。
                if (!validatedSexCodes.contains(sex) && validateSexChange(existUser, sex)) {
                    validatedSexCodes.add(sex);
                }
            } catch (ServiceException ex) {
                respVO.getFailureUsernames().put(importUser.getUsername(), ex.getMessage());
                return;
            }

            // 2.2.1 新增用户
            if (existUser == null) {
                userMapper.insert(BeanUtils.toBean(importUser, AdminUserDO.class)
                        .setPassword(encodePassword(initPassword)).setPostIds(new HashSet<>())); // 设置默认密码及空岗位编号数组
                respVO.getCreateUsernames().add(importUser.getUsername());
                return;
            }
            // 2.2.2 校验管理员不能禁用
            if (CommonStatusEnum.isDisable(importUser.getStatus())) {
                try {
                    validateUserNotAdmin(existUser.getUserId(), USER_ADMIN_NOT_ALLOW_DISABLE);
                } catch (ServiceException ex) {
                    respVO.getFailureUsernames().put(importUser.getUsername(), ex.getMessage());
                    return;
                }
            }
            // 2.2.3 更新用户
            AdminUserDO updateUser = BeanUtils.toBean(importUser, AdminUserDO.class);
            updateUser.setUserId(existUser.getUserId());
            if (userMapper.updateById(updateUser) == 0) {
                respVO.getFailureUsernames().put(importUser.getUsername(), USER_NOT_EXISTS.getMsg());
                return;
            }
            if (CommonStatusEnum.isDisable(importUser.getStatus())) {
                disabledUserIds.add(existUser.getUserId());
            }
            respVO.getUpdateUsernames().add(importUser.getUsername());
        });
        oauth2TokenService.removeAdminUserTokens(disabledUserIds);
        return respVO;
    }

    /** 在租户行锁内统计整个租户的账号数，忽略部门可见范围，保留租户过滤。 */
    private AccountQuota loadAccountQuota() {
        AccountQuota quota = new AccountQuota();
        tenantService.handleTenantInfo(tenant -> {
            quota.limit = tenant.getAccountCount();
            quota.used = DataPermissionUtils.executeIgnore(() -> userMapper.selectCount());
        });
        return quota;
    }

    /** 同一事务内的账号额度快照，批量导入只统计一次。 */
    private static final class AccountQuota {

        /** 单租户关闭配额时不设上限。 */
        private Integer limit;
        /** 本次写入之前已占用的名额。 */
        private long used;

        /** 更新已有账号和失败行不占用新名额。 */
        private void check(int created) {
            if (limit != null && used + created >= limit) {
                throw exception(USER_COUNT_MAX, limit);
            }
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserDO> getUserListByStatus(Integer status) {
        return getUserListByStatus(status, null);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<AdminUserDO> getUserListByStatus(Integer status, Long deptId) {
        return userMapper.selectListByStatusAndDeptId(status, deptId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean isPasswordMatch(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * 对密码进行加密。
     *
     * @param password 密码
     * @return 加密后的密码
     * @since 1.0.0
     */
    private String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }

    /**
     * 仅在明确提交新值时校验。更新其他资料时允许沿用历史编码。
     *
     * @param current 原用户，新增时为空
     * @param sex 待写入的性别编码
     * @return 本次是否通过了字典校验
     * @since 1.0.0
     */
    private boolean validateSexChange(AdminUserDO current, Integer sex) {
        if (sex == null || (current != null && sex.equals(current.getSex()))) {
            return false;
        }
        dictDataApi.validateDictDataList(DictTypeConstants.USER_SEX, Collections.singleton(sex.toString()));
        return true;
    }

}
