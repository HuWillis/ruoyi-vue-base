package com.ruoyi.system.user.convert;

import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.common.util.collection.MapUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.dept.model.vo.DeptSimpleRespVO;
import com.ruoyi.system.dept.model.vo.post.PostSimpleRespVO;
import com.ruoyi.system.permission.model.vo.role.RoleSimpleRespVO;
import com.ruoyi.system.user.model.vo.profile.UserProfileRespVO;
import com.ruoyi.system.user.model.vo.UserRespVO;
import com.ruoyi.system.user.model.vo.UserSimpleRespVO;
import com.ruoyi.system.dept.model.entity.DeptDO;
import com.ruoyi.system.dept.model.entity.PostDO;
import com.ruoyi.system.permission.model.entity.RoleDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;

/**
 * 转换用户相关的数据对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface UserConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    UserConvert INSTANCE = Mappers.getMapper(UserConvert.class);

    /**
     * 将源数据逐项转换为列表。
     *
     * @param list 数据列表
     * @param deptMap 部门映射表
     * @return 管理端用户信息列表
     * @since 1.0.0
     */
    default List<UserRespVO> convertList(List<AdminUserDO> list, Map<Long, DeptDO> deptMap) {
        return CollectionUtils.convertList(list, user -> convert(user, deptMap.get(user.getDeptId())));
    }

    /**
     * 转换源对象并映射目标字段。
     *
     * @param user 管理后台的用户持久化对象
     * @param dept 部门表
     * @return 管理端用户信息
     * @since 1.0.0
     */
    default UserRespVO convert(AdminUserDO user, DeptDO dept) {
        UserRespVO userVO = BeanUtils.toBean(user, UserRespVO.class);
        if (dept != null) {
            userVO.setDeptName(dept.getName());
        }
        return userVO;
    }

    /**
     * 转换精简列表。
     *
     * @param list 数据列表
     * @param deptMap 部门映射表
     * @return 管理端用户精简信息列表
     * @since 1.0.0
     */
    default List<UserSimpleRespVO> convertSimpleList(List<AdminUserDO> list, Map<Long, DeptDO> deptMap) {
        return CollectionUtils.convertList(list, user -> {
            UserSimpleRespVO userVO = BeanUtils.toBean(user, UserSimpleRespVO.class);
            MapUtils.findAndThen(deptMap, user.getDeptId(), dept -> userVO.setDeptName(dept.getName()));
            return userVO;
        });
    }

    /**
     * 转换源对象并映射目标字段。
     *
     * @param user 管理后台的用户持久化对象
     * @param userRoles 用户角色
     * @param dept 部门表
     * @param posts 所属岗位数组
     * @return 管理端用户个人中心信息
     * @since 1.0.0
     */
    default UserProfileRespVO convert(AdminUserDO user, List<RoleDO> userRoles,
                                      DeptDO dept, List<PostDO> posts) {
        UserProfileRespVO userVO = BeanUtils.toBean(user, UserProfileRespVO.class);
        userVO.setRoles(BeanUtils.toBean(userRoles, RoleSimpleRespVO.class));
        userVO.setDept(BeanUtils.toBean(dept, DeptSimpleRespVO.class));
        userVO.setPosts(BeanUtils.toBean(posts, PostSimpleRespVO.class));
        return userVO;
    }

}
