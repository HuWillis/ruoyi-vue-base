package com.ruoyi.system.oauth2.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.system.oauth2.model.vo.token.OAuth2AccessTokenPageReqVO;
import com.ruoyi.system.oauth2.model.entity.OAuth2AccessTokenDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2ClientDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2CodeDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2RefreshTokenDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.oauth2.mapper.OAuth2AccessTokenMapper;
import com.ruoyi.system.oauth2.mapper.OAuth2CodeMapper;
import com.ruoyi.system.oauth2.mapper.OAuth2RefreshTokenMapper;
import com.ruoyi.system.oauth2.cache.OAuth2AccessTokenRedisDAO;
import com.ruoyi.system.user.service.AdminUserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception0;
import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;

/**
 * OAuth2.0 Token服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Slf4j
public class OAuth2TokenServiceImpl implements OAuth2TokenService {

    /**
     * 每批移除的后台用户令牌数量上限。
     *
     * @since 1.0.0
     */
    private static final int REMOVE_ADMIN_USER_TOKENS_BATCH_SIZE = 500;

    /**
     * OAuth2访问令牌数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2AccessTokenMapper oauth2AccessTokenMapper;
    /**
     * OAuth2刷新令牌数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2RefreshTokenMapper oauth2RefreshTokenMapper;
    /**
     * OAuth2编码数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2CodeMapper oauth2CodeMapper;

    /**
     * OAuth2访问令牌的Redis读写操作。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2AccessTokenRedisDAO oauth2AccessTokenRedisDAO;

    /**
     * OAuth2 客户端服务。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2ClientService oauth2ClientService;
    /**
     * 后台用户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    @Lazy // 懒加载，避免循环依赖
    private AdminUserService adminUserService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OAuth2AccessTokenDO createAccessToken(Long userId, Integer userType, String clientId, List<String> scopes) {
        OAuth2ClientDO clientDO = oauth2ClientService.validOAuthClientFromCache(clientId);
        // 创建刷新令牌
        OAuth2RefreshTokenDO refreshTokenDO = createOAuth2RefreshToken(userId, userType, clientDO, scopes);
        // 创建访问令牌
        return createOAuth2AccessToken(refreshTokenDO, clientDO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(noRollbackFor = ServiceException.class)
    public OAuth2AccessTokenDO refreshAccessToken(String refreshToken, String clientId) {
        // 查询访问令牌
        OAuth2RefreshTokenDO refreshTokenDO = oauth2RefreshTokenMapper.selectByRefreshToken(refreshToken);
        Long tenantId = TenantContextHolder.getTenantId();
        if (refreshTokenDO == null || (tenantId != null && !tenantId.equals(refreshTokenDO.getTenantId()))) {
            throw exception0(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), "无效的刷新令牌");
        }

        // 校验 Client 匹配
        OAuth2ClientDO clientDO = oauth2ClientService.validOAuthClientFromCache(clientId);
        if (ObjectUtil.notEqual(clientId, refreshTokenDO.getClientId())) {
            throw exception0(GlobalErrorCodeConstants.BAD_REQUEST.getCode(), "刷新令牌的客户端编号不正确");
        }

        // 已过期的情况下，删除刷新令牌及其访问令牌
        if (DateUtils.isExpired(refreshTokenDO.getExpiresTime())) {
            removeAccessTokenListByRefreshToken(refreshToken, null);
            oauth2RefreshTokenMapper.deleteById(refreshTokenDO.getOauth2RefreshTokenId());
            throw exception0(GlobalErrorCodeConstants.UNAUTHORIZED.getCode(), "刷新令牌已过期");
        }

        // 创建访问令牌
        // 注意：不删除该刷新令牌下的旧访问令牌，由其有效期自然结束，退出登录时再一并删除
        // 原因是：多个标签页共享同一个刷新令牌，若刷新时删除，会使其它标签页的访问令牌失效，导致互相刷新甚至被踢下线
        // 相关 issue：https://github.com/YunaiV/ruoyi-vue-pro/issues/1332
        return createOAuth2AccessToken(refreshTokenDO, clientDO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public OAuth2AccessTokenDO getAccessToken(String accessToken) {
        // 优先从 Redis 中获取
        OAuth2AccessTokenDO accessTokenDO = oauth2AccessTokenRedisDAO.get(accessToken);
        if (accessTokenDO != null) {
            return accessTokenDO;
        }

        // 获取不到，从 MySQL 中获取访问令牌
        accessTokenDO = oauth2AccessTokenMapper.selectByAccessToken(accessToken);
        if (accessTokenDO == null) {
            // 特殊：从 MySQL 中获取刷新令牌。原因：解决部分场景不方便刷新访问令牌场景
            // 例如说，积木报表只允许传递 token，不允许传递 refresh_token，导致无法刷新访问令牌
            // 再例如说，前端 WebSocket 的 token 直接跟在 url 上，无法传递 refresh_token
            OAuth2RefreshTokenDO refreshTokenDO = oauth2RefreshTokenMapper.selectByRefreshToken(accessToken);
            if (refreshTokenDO != null && !DateUtils.isExpired(refreshTokenDO.getExpiresTime())) {
                accessTokenDO = convertToAccessToken(refreshTokenDO);
            }
        }

        // 如果在 MySQL 存在，则往 Redis 中写入
        if (accessTokenDO != null && !DateUtils.isExpired(accessTokenDO.getExpiresTime())) {
            oauth2AccessTokenRedisDAO.set(accessTokenDO);
        }
        return accessTokenDO;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public OAuth2AccessTokenDO checkAccessToken(String accessToken) {
        OAuth2AccessTokenDO accessTokenDO = getAccessToken(accessToken);
        if (accessTokenDO == null) {
            throw exception0(GlobalErrorCodeConstants.UNAUTHORIZED.getCode(), "访问令牌不存在");
        }
        if (DateUtils.isExpired(accessTokenDO.getExpiresTime())) {
            throw exception0(GlobalErrorCodeConstants.UNAUTHORIZED.getCode(), "访问令牌已过期");
        }
        return accessTokenDO;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OAuth2AccessTokenDO removeAccessToken(String accessToken) {
        // 删除访问令牌
        OAuth2AccessTokenDO accessTokenDO = oauth2AccessTokenMapper.selectByAccessToken(accessToken);
        Long tenantId = TenantContextHolder.getTenantId();
        if (accessTokenDO == null || (tenantId != null && !tenantId.equals(accessTokenDO.getTenantId()))) {
            return null;
        }
        // 删除同一刷新令牌下的所有访问令牌。原因是：刷新时保留了旧访问令牌，多个标签页可能各持有一个，需一并删除
        // 相关 issue：https://github.com/YunaiV/ruoyi-vue-pro/issues/1332
        removeAccessTokenListByRefreshToken(accessTokenDO.getRefreshToken(), accessTokenDO);
        // 删除刷新令牌
        oauth2RefreshTokenMapper.deleteByRefreshToken(accessTokenDO.getRefreshToken());
        oauth2AccessTokenRedisDAO.delete(accessTokenDO.getRefreshToken());
        return accessTokenDO;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void removeAccessToken(Long userId, Integer userType) {
        List<OAuth2AccessTokenDO> accessTokens = oauth2AccessTokenMapper.selectListByUserIdAndUserType(userId, userType);
        if (CollUtil.isEmpty(accessTokens)) {
            return;
        }
        accessTokens.forEach(accessToken -> {
            // 删除访问令牌
            oauth2AccessTokenMapper.deleteById(accessToken.getOauth2AccessTokenId());
            oauth2AccessTokenRedisDAO.delete(accessToken.getAccessToken());
            // 删除刷新令牌
            oauth2RefreshTokenMapper.deleteByRefreshToken(accessToken.getRefreshToken());
            oauth2AccessTokenRedisDAO.delete(accessToken.getRefreshToken());
        });
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(propagation = Propagation.MANDATORY, rollbackFor = Exception.class)
    public void removeAdminUserTokens(Collection<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return;
        }
        // 1. 删除后台用户凭证
        Integer userType = UserTypeEnum.ADMIN.getValue();
        Set<String> tokens = new HashSet<>();
        for (List<Long> batchIds : CollUtil.split(new LinkedHashSet<>(userIds), REMOVE_ADMIN_USER_TOKENS_BATCH_SIZE)) {
            // 1.1 分别查询凭证，覆盖没有关联访问令牌的刷新令牌
            List<OAuth2CodeDO> codes = oauth2CodeMapper.selectListByUserIdsAndUserType(batchIds, userType);
            List<OAuth2RefreshTokenDO> refreshTokens = oauth2RefreshTokenMapper.selectListByUserIdsAndUserType(batchIds, userType);
            List<OAuth2AccessTokenDO> accessTokens = oauth2AccessTokenMapper.selectListByUserIdsAndUserType(batchIds, userType);
            // 1.2 按查到的主键删除，避免无索引的用户条件扩大写锁范围
            CollUtil.split(convertList(codes, OAuth2CodeDO::getOauth2CodeId), REMOVE_ADMIN_USER_TOKENS_BATCH_SIZE)
                    .forEach(oauth2CodeMapper::deleteByIds);
            deleteAccessTokens(accessTokens);
            CollUtil.split(convertList(refreshTokens, OAuth2RefreshTokenDO::getOauth2RefreshTokenId), REMOVE_ADMIN_USER_TOKENS_BATCH_SIZE)
                    .forEach(oauth2RefreshTokenMapper::deleteByIds);
            // 1.3 收集对应的 Redis key。刷新令牌也可能作为访问令牌被缓存
            tokens.addAll(convertSet(accessTokens, OAuth2AccessTokenDO::getAccessToken));
            tokens.addAll(convertSet(accessTokens, OAuth2AccessTokenDO::getRefreshToken));
            tokens.addAll(convertSet(refreshTokens, OAuth2RefreshTokenDO::getRefreshToken));
        }
        if (CollUtil.isEmpty(tokens)) {
            return;
        }

        // 2. 提交后清理 Redis，回滚时保留原会话缓存
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public void afterCompletion(int status) {
                // 即使其他提交回调失败，也要清理令牌缓存
                if (status != STATUS_COMMITTED) {
                    return;
                }
                try {
                    oauth2AccessTokenRedisDAO.deleteList(tokens);
                } catch (RuntimeException ex) {
                    log.warn("[removeAdminUserTokens][清理 {} 个账号的令牌缓存失败，重试一次]", userIds.size(), ex);
                    try {
                        oauth2AccessTokenRedisDAO.deleteList(tokens);
                    } catch (RuntimeException retryEx) {
                        log.error("[removeAdminUserTokens][账号变更已提交，清理 {} 个账号的令牌缓存失败]", userIds.size(), retryEx);
                        // DONE @AI：也没必要抛出吧？打好 error log 就好；额
                    }
                }
            }

        });
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<OAuth2AccessTokenDO> getAccessTokenPage(OAuth2AccessTokenPageReqVO reqVO) {
        return oauth2AccessTokenMapper.selectPage(reqVO);
    }

    /**
     * 创建并保存客户端访问令牌。
     *
     * @param refreshTokenDO OAuth2 刷新令牌
     * @param clientDO OAuth2 客户端持久化对象
     * @return OAuth2 访问令牌持久化对象
     * @since 1.0.0
     */
    private OAuth2AccessTokenDO createOAuth2AccessToken(OAuth2RefreshTokenDO refreshTokenDO, OAuth2ClientDO clientDO) {
        OAuth2AccessTokenDO accessTokenDO = new OAuth2AccessTokenDO().setAccessToken(generateAccessToken())
                .setUserId(refreshTokenDO.getUserId()).setUserType(refreshTokenDO.getUserType())
                .setUserInfo(buildUserInfo(refreshTokenDO.getUserId(), refreshTokenDO.getUserType()))
                .setClientId(clientDO.getClientId()).setScopes(refreshTokenDO.getScopes())
                .setRefreshToken(refreshTokenDO.getRefreshToken())
                .setExpiresTime(LocalDateTime.now().plusSeconds(clientDO.getAccessTokenValiditySeconds()));
        // 优先从 refreshToken 获取租户编号，避免 ThreadLocal 被污染时导致 tenantId 为 null
        // 可能关联的 issue：https://t.zsxq.com/JIi5G
        Long tenantId = refreshTokenDO.getTenantId();
        if (tenantId == null) {
            tenantId = TenantContextHolder.getTenantId();
        }
        accessTokenDO.setTenantId(tenantId);
        oauth2AccessTokenMapper.insert(accessTokenDO);
        // 记录到 Redis 中
        oauth2AccessTokenRedisDAO.set(accessTokenDO);
        return accessTokenDO;
    }

    /**
     * 创建并保存用于续期的刷新令牌。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @param clientDO OAuth2 客户端持久化对象
     * @param scopes 授权范围
     * @return OAuth2 刷新令牌
     * @since 1.0.0
     */
    private OAuth2RefreshTokenDO createOAuth2RefreshToken(Long userId, Integer userType, OAuth2ClientDO clientDO, List<String> scopes) {
        OAuth2RefreshTokenDO refreshToken = new OAuth2RefreshTokenDO().setRefreshToken(generateRefreshToken())
                .setUserId(userId).setUserType(userType)
                .setClientId(clientDO.getClientId()).setScopes(scopes)
                .setExpiresTime(LocalDateTime.now().plusSeconds(clientDO.getRefreshTokenValiditySeconds()));
        oauth2RefreshTokenMapper.insert(refreshToken);
        return refreshToken;
    }

    /**
     * 删除刷新令牌下的所有访问令牌。
     *
     * @param refreshToken 刷新令牌
     * @param accessTokenDO 登出时提供的访问令牌
     * @since 1.0.0
     */
    private void removeAccessTokenListByRefreshToken(String refreshToken, OAuth2AccessTokenDO accessTokenDO) {
        List<OAuth2AccessTokenDO> accessTokenDOs = new ArrayList<>(oauth2AccessTokenMapper.selectListByRefreshToken(refreshToken));
        if (accessTokenDO != null && accessTokenDOs.stream().noneMatch(token -> token.getOauth2AccessTokenId().equals(accessTokenDO.getOauth2AccessTokenId()))) {
            accessTokenDOs.add(accessTokenDO);
        }
        if (CollUtil.isEmpty(accessTokenDOs)) {
            return;
        }
        deleteAccessTokens(accessTokenDOs);
        oauth2AccessTokenRedisDAO.deleteList(convertSet(accessTokenDOs, OAuth2AccessTokenDO::getAccessToken));
    }

    /**
     * 移除访问令牌及对应的缓存记录。
     *
     * @param accessTokens 参与处理的元素集合
     * @since 1.0.0
     */
    private void deleteAccessTokens(List<OAuth2AccessTokenDO> accessTokens) {
        // 撤权、登出和过期刷新都先按主键顺序删除访问令牌，再删除刷新令牌
        accessTokens.stream().map(OAuth2AccessTokenDO::getOauth2AccessTokenId).sorted().forEach(oauth2AccessTokenMapper::deleteById);
    }

    /**
     * 将授权结果转换为访问令牌。
     *
     * @param refreshTokenDO OAuth2 刷新令牌
     * @return OAuth2 访问令牌持久化对象
     * @since 1.0.0
     */
    private OAuth2AccessTokenDO convertToAccessToken(OAuth2RefreshTokenDO refreshTokenDO) {
        OAuth2AccessTokenDO accessTokenDO = BeanUtils.toBean(refreshTokenDO, OAuth2AccessTokenDO.class)
                .setAccessToken(refreshTokenDO.getRefreshToken());
        TenantUtils.execute(refreshTokenDO.getTenantId(),
                        () -> accessTokenDO.setUserInfo(buildUserInfo(refreshTokenDO.getUserId(), refreshTokenDO.getUserType())));
        return accessTokenDO;
    }

    /**
     * 加载用户信息，方便 {@link com.ruoyi.framework.security.core.LoginUser} 获取到昵称、部门等信息。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 用户信息
     * @since 1.0.0
     */
    private Map<String, String> buildUserInfo(Long userId, Integer userType) {
        if (userId == null || userId <= 0) {
            return Collections.emptyMap();
        }
        if (userType.equals(UserTypeEnum.ADMIN.getValue())) {
            AdminUserDO user = adminUserService.getUser(userId);
            return MapUtil.builder(LoginUser.INFO_KEY_NICKNAME, user.getNickname())
                    .put(LoginUser.INFO_KEY_DEPT_ID, StrUtil.toStringOrNull(user.getDeptId())).build();
        } else if (userType.equals(UserTypeEnum.MEMBER.getValue())) {
            // 注意：目前 Member 暂时不读取，可以按需实现
            return Collections.emptyMap();
        }
        throw new IllegalArgumentException("未知用户类型：" + userType);
    }

    /**
     * 生成访问令牌。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String generateAccessToken() {
        return IdUtil.fastSimpleUUID();
    }

    /**
     * 生成刷新令牌。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String generateRefreshToken() {
        return IdUtil.fastSimpleUUID();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Integer cleanRefreshToken(Integer exceedDay, Integer deleteLimit) {
        int count = 0;
        LocalDateTime expireDate = LocalDateTime.now().minusDays(exceedDay);
        // 循环删除，直到没有满足条件的数据
        for (int i = 0; i < Short.MAX_VALUE; i++) {
            int deleteCount = oauth2RefreshTokenMapper.deleteByExpiresTimeLt(expireDate, deleteLimit);
            count += deleteCount;
            // 达到删除预期条数，说明到底了
            if (deleteCount < deleteLimit) {
                break;
            }
        }
        return count;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Integer cleanAccessToken(Integer exceedDay, Integer deleteLimit) {
        int count = 0;
        LocalDateTime expireDate = LocalDateTime.now().minusDays(exceedDay);
        // 循环删除，直到没有满足条件的数据
        for (int i = 0; i < Short.MAX_VALUE; i++) {
            int deleteCount = oauth2AccessTokenMapper.deleteByExpiresTimeLt(expireDate, deleteLimit);
            count += deleteCount;
            // 达到删除预期条数，说明到底了
            if (deleteCount < deleteLimit) {
                break;
            }
        }
        return count;
    }
}
