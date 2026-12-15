package com.ruoyi.system.social.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.social.model.entity.SocialUserBindDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护第三方用户绑定记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface SocialUserBindMapper extends BaseMapperX<SocialUserBindDO> {

    /**
     * 按用户类型和用户编号和社交类型删除记录。
     *
     * @param userType 用户类型
     * @param userId 用户编号
     * @param socialType 社交平台的类型
     * @since 1.0.0
     */
    default void deleteByUserTypeAndUserIdAndSocialType(Integer userType, Long userId, Integer socialType) {
        delete(new LambdaQueryWrapperX<SocialUserBindDO>()
                .eq(SocialUserBindDO::getUserType, userType)
                .eq(SocialUserBindDO::getUserId, userId)
                .eq(SocialUserBindDO::getSocialType, socialType));
    }

    /**
     * 按用户类型和第三方用户编号删除记录。
     *
     * @param userType 用户类型
     * @param socialUserId 第三方用户编号
     * @since 1.0.0
     */
    default void deleteByUserTypeAndSocialUserId(Integer userType, Long socialUserId) {
        delete(new LambdaQueryWrapperX<SocialUserBindDO>()
                .eq(SocialUserBindDO::getUserType, userType)
                .eq(SocialUserBindDO::getSocialUserId, socialUserId));
    }

    /**
     * 按用户类型和第三方用户编号查询记录。
     *
     * @param userType 用户类型
     * @param socialUserId 第三方用户编号
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default SocialUserBindDO selectByUserTypeAndSocialUserId(Integer userType, Long socialUserId) {
        return selectOne(SocialUserBindDO::getUserType, userType,
                SocialUserBindDO::getSocialUserId, socialUserId);
    }

    /**
     * 按用户编号和用户类型查询记录列表。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 社交用户的绑定列表
     * @since 1.0.0
     */
    default List<SocialUserBindDO> selectListByUserIdAndUserType(Long userId, Integer userType) {
        return selectList(new LambdaQueryWrapperX<SocialUserBindDO>()
                .eq(SocialUserBindDO::getUserId, userId)
                .eq(SocialUserBindDO::getUserType, userType));
    }

    /**
     * 按用户编号和用户类型和社交类型查询记录。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @param socialType 社交平台的类型
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default SocialUserBindDO selectByUserIdAndUserTypeAndSocialType(Long userId, Integer userType, Integer socialType) {
        return selectOne(new LambdaQueryWrapperX<SocialUserBindDO>()
                .eq(SocialUserBindDO::getUserId, userId)
                .eq(SocialUserBindDO::getUserType, userType)
                .eq(SocialUserBindDO::getSocialType, socialType));
    }

}
