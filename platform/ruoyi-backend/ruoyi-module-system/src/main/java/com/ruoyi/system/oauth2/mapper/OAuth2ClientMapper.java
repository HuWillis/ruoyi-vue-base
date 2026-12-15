package com.ruoyi.system.oauth2.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.oauth2.model.vo.client.OAuth2ClientPageReqVO;
import com.ruoyi.system.oauth2.model.entity.OAuth2ClientDO;
import org.apache.ibatis.annotations.Mapper;


/**
 * OAuth2 客户端数据访问接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface OAuth2ClientMapper extends BaseMapperX<OAuth2ClientDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端OAuth2 客户端分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<OAuth2ClientDO> selectPage(OAuth2ClientPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OAuth2ClientDO>()
                .likeIfPresent(OAuth2ClientDO::getName, reqVO.getName())
                .eqIfPresent(OAuth2ClientDO::getStatus, reqVO.getStatus())
                .orderByDesc(OAuth2ClientDO::getOauth2ClientId));
    }

    /**
     * 按客户端标识查询记录。
     *
     * @param clientId 客户端标识
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default OAuth2ClientDO selectByClientId(String clientId) {
        return selectOne(OAuth2ClientDO::getClientId, clientId);
    }

}
