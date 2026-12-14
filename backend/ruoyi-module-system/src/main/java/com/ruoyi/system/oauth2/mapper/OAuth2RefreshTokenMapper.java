package com.ruoyi.system.oauth2.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.system.oauth2.model.entity.OAuth2RefreshTokenDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 查询和维护OAuth2刷新令牌记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface OAuth2RefreshTokenMapper extends BaseMapperX<OAuth2RefreshTokenDO> {

    /**
     * 按刷新令牌删除记录。
     *
     * @param refreshToken 刷新令牌
     * @return 受影响的记录数
     * @since 1.0.0
     */
    default int deleteByRefreshToken(String refreshToken) {
        return delete(new LambdaQueryWrapperX<OAuth2RefreshTokenDO>()
                .eq(OAuth2RefreshTokenDO::getRefreshToken, refreshToken));
    }

    /**
     * 按刷新令牌查询记录。
     *
     * @param refreshToken 刷新令牌
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    @TenantIgnore // 获取 token 的时候，需要忽略租户编号。原因是：一些场景下，可能不会传递 tenant-id 请求头，例如说文件上传、积木报表等等
    default OAuth2RefreshTokenDO selectByRefreshToken(String refreshToken) {
        return selectOne(OAuth2RefreshTokenDO::getRefreshToken, refreshToken);
    }

    /**
     * 按用户编号集合和用户类型查询记录列表。
     *
     * @param userIds 用户编号集合
     * @param userType 用户类型
     * @return OAuth2 刷新令牌列表
     * @since 1.0.0
     */
    default List<OAuth2RefreshTokenDO> selectListByUserIdsAndUserType(Collection<Long> userIds, Integer userType) {
        return selectList(new LambdaQueryWrapperX<OAuth2RefreshTokenDO>()
                .select(OAuth2RefreshTokenDO::getOauth2RefreshTokenId, OAuth2RefreshTokenDO::getRefreshToken)
                .in(OAuth2RefreshTokenDO::getUserId, userIds)
                .eq(OAuth2RefreshTokenDO::getUserType, userType));
    }

    /**
     * 物理删除指定过期时间之前的刷新令牌。
     *
     * @param expiresTime 最大时间
     * @param limit 删除条数，防止一次删除太多
     * @return 删除条数
     * @since 1.0.0
     */
    @Delete("${@com.ruoyi.framework.mybatis.core.util.SqlDialectUtils@deleteBatchByLessThan('system_oauth2_refresh_token', 'oauth2_refresh_token_id', 'expires_time', 'expiresTime', 'limit')}")
    Integer deleteByExpiresTimeLt(@Param("expiresTime") LocalDateTime expiresTime, @Param("limit") Integer limit);
}
