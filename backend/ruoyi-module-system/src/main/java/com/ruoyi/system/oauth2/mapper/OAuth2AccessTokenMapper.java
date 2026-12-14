package com.ruoyi.system.oauth2.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.system.oauth2.model.vo.token.OAuth2AccessTokenPageReqVO;
import com.ruoyi.system.oauth2.model.entity.OAuth2AccessTokenDO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 查询和维护OAuth2访问令牌记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface OAuth2AccessTokenMapper extends BaseMapperX<OAuth2AccessTokenDO> {

    /**
     * 按访问令牌查询记录。
     *
     * @param accessToken 访问令牌
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    @TenantIgnore // 获取 token 的时候，需要忽略租户编号。原因是：一些场景下，可能不会传递 tenant-id 请求头，例如说文件上传、积木报表等等
    default OAuth2AccessTokenDO selectByAccessToken(String accessToken) {
        return selectOne(OAuth2AccessTokenDO::getAccessToken, accessToken);
    }

    /**
     * 按刷新令牌查询记录列表。
     *
     * @param refreshToken 刷新令牌
     * @return OAuth2 访问令牌列表
     * @since 1.0.0
     */
    default List<OAuth2AccessTokenDO> selectListByRefreshToken(String refreshToken) {
        return selectList(OAuth2AccessTokenDO::getRefreshToken, refreshToken);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端访问令牌分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<OAuth2AccessTokenDO> selectPage(OAuth2AccessTokenPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<OAuth2AccessTokenDO>()
                .eqIfPresent(OAuth2AccessTokenDO::getUserId, reqVO.getUserId())
                .eqIfPresent(OAuth2AccessTokenDO::getUserType, reqVO.getUserType())
                .likeIfPresent(OAuth2AccessTokenDO::getClientId, reqVO.getClientId())
                .gt(OAuth2AccessTokenDO::getExpiresTime, LocalDateTime.now())
                .orderByDesc(OAuth2AccessTokenDO::getOauth2AccessTokenId));
    }

    /**
     * 按用户编号和用户类型查询记录列表。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @return OAuth2 访问令牌列表
     * @since 1.0.0
     */
    default List<OAuth2AccessTokenDO> selectListByUserIdAndUserType(Long userId, Integer userType) {
        return selectList(OAuth2AccessTokenDO::getUserId, userId,
                OAuth2AccessTokenDO::getUserType, userType);
    }

    /**
     * 按用户编号集合和用户类型查询记录列表。
     *
     * @param userIds 用户编号集合
     * @param userType 用户类型
     * @return OAuth2 访问令牌列表
     * @since 1.0.0
     */
    default List<OAuth2AccessTokenDO> selectListByUserIdsAndUserType(Collection<Long> userIds, Integer userType) {
        return selectList(new LambdaQueryWrapperX<OAuth2AccessTokenDO>()
                .select(OAuth2AccessTokenDO::getOauth2AccessTokenId, OAuth2AccessTokenDO::getAccessToken, OAuth2AccessTokenDO::getRefreshToken)
                .in(OAuth2AccessTokenDO::getUserId, userIds)
                .eq(OAuth2AccessTokenDO::getUserType, userType));
    }

    /**
     * 物理删除指定过期时间之前的访问令牌。
     *
     * @param expiresTime 最大时间
     * @param limit 删除条数，防止一次删除太多
     * @return 删除条数
     * @since 1.0.0
     */
    @Delete("${@com.ruoyi.framework.mybatis.core.util.SqlDialectUtils@deleteBatchByLessThan('system_oauth2_access_token', 'oauth2_access_token_id', 'expires_time', 'expiresTime', 'limit')}")
    Integer deleteByExpiresTimeLt(@Param("expiresTime") LocalDateTime expiresTime, @Param("limit") Integer limit);

}
