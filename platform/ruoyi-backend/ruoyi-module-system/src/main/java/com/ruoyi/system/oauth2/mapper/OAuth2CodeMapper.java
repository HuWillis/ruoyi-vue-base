package com.ruoyi.system.oauth2.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.oauth2.model.entity.OAuth2CodeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 查询和维护OAuth2编码记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface OAuth2CodeMapper extends BaseMapperX<OAuth2CodeDO> {

    /**
     * 按编码查询记录。
     *
     * @param code 编码
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default OAuth2CodeDO selectByCode(String code) {
        return selectOne(OAuth2CodeDO::getCode, code);
    }

    /**
     * 按用户编号集合和用户类型查询记录列表。
     *
     * @param userIds 用户编号集合
     * @param userType 用户类型
     * @return OAuth2 授权码列表
     * @since 1.0.0
     */
    default List<OAuth2CodeDO> selectListByUserIdsAndUserType(Collection<Long> userIds, Integer userType) {
        return selectList(new LambdaQueryWrapperX<OAuth2CodeDO>()
                .select(OAuth2CodeDO::getOauth2CodeId)
                .in(OAuth2CodeDO::getUserId, userIds)
                .eq(OAuth2CodeDO::getUserType, userType));
    }

}
