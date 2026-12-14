package com.ruoyi.system.user.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.user.model.vo.UserPageReqVO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 查询和维护后台用户记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface AdminUserMapper extends BaseMapperX<AdminUserDO> {

    /**
     * 按用户账号查询记录。
     *
     * @param username 用户账号
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default AdminUserDO selectByUsername(String username) {
        return selectOne(AdminUserDO::getUsername, username);
    }

    /**
     * 按电子邮箱查询记录。
     *
     * @param email 电子邮箱
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default AdminUserDO selectByEmail(String email) {
        return selectOne(AdminUserDO::getEmail, email);
    }

    /**
     * 按手机号码查询记录。
     *
     * @param mobile 手机号码
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default AdminUserDO selectByMobile(String mobile) {
        return selectOne(AdminUserDO::getMobile, mobile);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端用户分页
     * @param deptIds 部门编号集合
     * @param userIds 用户编号集合
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<AdminUserDO> selectPage(UserPageReqVO reqVO, Collection<Long> deptIds, Collection<Long> userIds) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AdminUserDO>()
                .likeIfPresent(AdminUserDO::getUsername, reqVO.getUsername())
                .likeIfPresent(AdminUserDO::getMobile, reqVO.getMobile())
                .eqIfPresent(AdminUserDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(AdminUserDO::getCreateTime, reqVO.getCreateTime())
                .inIfPresent(AdminUserDO::getDeptId, deptIds)
                .inIfPresent(AdminUserDO::getUserId, userIds)
                .orderByDesc(AdminUserDO::getUserId));
    }

    /**
     * 按用户昵称查询记录列表。
     *
     * @param nickname 用户昵称
     * @return 管理后台的用户列表
     * @since 1.0.0
     */
    default List<AdminUserDO> selectListByNickname(String nickname) {
        return selectList(new LambdaQueryWrapperX<AdminUserDO>().like(AdminUserDO::getNickname, nickname));
    }

    /**
     * 按状态查询记录列表。
     *
     * @param status 状态
     * @return 管理后台的用户列表
     * @since 1.0.0
     */
    default List<AdminUserDO> selectListByStatus(Integer status) {
        return selectListByStatusAndDeptId(status, null);
    }

    /**
     * 按状态和部门编号查询记录列表。
     *
     * @param status 状态
     * @param deptId 部门编号
     * @return 管理后台的用户列表
     * @since 1.0.0
     */
    default List<AdminUserDO> selectListByStatusAndDeptId(Integer status, Long deptId) {
        return selectList(new LambdaQueryWrapperX<AdminUserDO>()
                .eq(AdminUserDO::getStatus, status)
                .eqIfPresent(AdminUserDO::getDeptId, deptId));
    }

    /**
     * 按部门编号集合查询记录列表。
     *
     * @param deptIds 部门编号集合
     * @return 管理后台的用户列表
     * @since 1.0.0
     */
    default List<AdminUserDO> selectListByDeptIds(Collection<Long> deptIds) {
        return selectList(AdminUserDO::getDeptId, deptIds);
    }

}
