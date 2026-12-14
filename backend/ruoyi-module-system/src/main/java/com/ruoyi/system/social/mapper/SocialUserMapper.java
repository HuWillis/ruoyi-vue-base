package com.ruoyi.system.social.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.social.model.vo.user.SocialUserPageReqVO;
import com.ruoyi.system.social.model.entity.SocialUserDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护第三方用户记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface SocialUserMapper extends BaseMapperX<SocialUserDO> {

    /**
     * 按类型、编码和状态查询记录。
     *
     * @param type 类型
     * @param code 编码
     * @param state 状态
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default SocialUserDO selectByTypeAndCodeAnState(Integer type, String code, String state) {
        return selectOne(SocialUserDO::getType, type,
                SocialUserDO::getCode, code,
                SocialUserDO::getState, state);
    }

    /**
     * 按类型和OpenID查询记录。
     *
     * @param type 类型
     * @param openid 社交 OpenID
     * @return 社交（三方）用户
     * @since 1.0.0
     */
    default SocialUserDO selectByTypeAndOpenid(Integer type, String openid) {
        return selectFirstOne(SocialUserDO::getType, type,
                SocialUserDO::getOpenid, openid);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端社交用户分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<SocialUserDO> selectPage(SocialUserPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SocialUserDO>()
                .eqIfPresent(SocialUserDO::getType, reqVO.getType())
                .likeIfPresent(SocialUserDO::getNickname, reqVO.getNickname())
                .likeIfPresent(SocialUserDO::getOpenid, reqVO.getOpenid())
                .betweenIfPresent(SocialUserDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SocialUserDO::getSocialUserId));
    }

}
