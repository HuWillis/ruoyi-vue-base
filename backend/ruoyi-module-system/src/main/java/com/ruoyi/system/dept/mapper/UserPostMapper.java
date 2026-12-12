package com.ruoyi.system.dept.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.dept.model.entity.UserPostDO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 查询和维护用户岗位记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface UserPostMapper extends BaseMapperX<UserPostDO> {

    /**
     * 按用户编号查询记录列表。
     *
     * @param userId 用户编号
     * @return 用户和岗位关联列表
     * @since 1.0.0
     */
    default List<UserPostDO> selectListByUserId(Long userId) {
        return selectList(UserPostDO::getUserId, userId);
    }

    /**
     * 按用户编号和岗位编号删除记录。
     *
     * @param userId 用户编号
     * @param postIds 岗位编号集合
     * @since 1.0.0
     */
    default void deleteByUserIdAndPostId(Long userId, Collection<Long> postIds) {
        delete(new LambdaQueryWrapperX<UserPostDO>()
                .eq(UserPostDO::getUserId, userId)
                .in(UserPostDO::getPostId, postIds));
    }

    /**
     * 按岗位编号集合查询记录列表。
     *
     * @param postIds 岗位编号集合
     * @return 用户和岗位关联列表
     * @since 1.0.0
     */
    default List<UserPostDO> selectListByPostIds(Collection<Long> postIds) {
        return selectList(UserPostDO::getPostId, postIds);
    }

    /**
     * 按用户编号删除记录。
     *
     * @param userId 用户编号
     * @since 1.0.0
     */
    default void deleteByUserId(Long userId) {
        delete(Wrappers.lambdaUpdate(UserPostDO.class).eq(UserPostDO::getUserId, userId));
    }
}
