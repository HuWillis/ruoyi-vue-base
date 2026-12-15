package com.ruoyi.system.social.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.social.model.vo.client.SocialClientPageReqVO;
import com.ruoyi.system.social.model.entity.SocialClientDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护第三方应用记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface SocialClientMapper extends BaseMapperX<SocialClientDO> {

    /**
     * 按社交类型和用户类型查询记录。
     *
     * @param socialType 社交平台的类型
     * @param userType 用户类型
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default SocialClientDO selectBySocialTypeAndUserType(Integer socialType, Integer userType) {
        return selectOne(SocialClientDO::getSocialType, socialType,
                SocialClientDO::getUserType, userType);
    }

    /**
     * 按用户类型查询记录列表。
     *
     * @param userType 用户类型
     * @return 社交客户端列表
     * @since 1.0.0
     */
    default List<SocialClientDO> selectListByUserType(Integer userType) {
        return selectList(SocialClientDO::getUserType, userType);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端社交客户端分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<SocialClientDO> selectPage(SocialClientPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SocialClientDO>()
                .likeIfPresent(SocialClientDO::getName, reqVO.getName())
                .eqIfPresent(SocialClientDO::getSocialType, reqVO.getSocialType())
                .eqIfPresent(SocialClientDO::getUserType, reqVO.getUserType())
                .likeIfPresent(SocialClientDO::getClientId, reqVO.getClientId())
                .eqIfPresent(SocialClientDO::getStatus, reqVO.getStatus())
                .orderByDesc(SocialClientDO::getSocialClientId));
    }

}
