package com.ruoyi.system.oauth2.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.oauth2.model.vo.client.OAuth2ClientPageReqVO;
import com.ruoyi.system.oauth2.model.vo.client.OAuth2ClientSaveReqVO;
import com.ruoyi.system.oauth2.model.entity.OAuth2ClientDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * OAuth2.0 Client服务接口。
 * <p>
 * 从功能上，和 JdbcClientDetailsService 的功能，提供客户端的操作
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface OAuth2ClientService {

    /**
     * 创建 OAuth2 客户端。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createOAuth2Client(@Valid OAuth2ClientSaveReqVO createReqVO);

    /**
     * 更新 OAuth2 客户端。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateOAuth2Client(@Valid OAuth2ClientSaveReqVO updateReqVO);

    /**
     * 删除 OAuth2 客户端。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteOAuth2Client(Long id);

    /**
     * 批量删除 OAuth2 客户端。
     *
     * @param ids 编号数组
     * @since 1.0.0
     */
    void deleteOAuth2ClientList(List<Long> ids);

    /**
     * 获取 OAuth2 客户端。
     *
     * @param id 编号
     * @return OAuth2 客户端
     * @since 1.0.0
     */
    OAuth2ClientDO getOAuth2Client(Long id);

    /**
     * 获取 OAuth2 客户端，从缓存中。
     *
     * @param clientId 客户端编号
     * @return OAuth2 客户端
     * @since 1.0.0
     */
    OAuth2ClientDO getOAuth2ClientFromCache(String clientId);

    /**
     * 获取 OAuth2 客户端分页。
     *
     * @param pageReqVO 分页查询
     * @return OAuth2 客户端分页
     * @since 1.0.0
     */
    PageResult<OAuth2ClientDO> getOAuth2ClientPage(OAuth2ClientPageReqVO pageReqVO);

    /**
     * 从缓存中，校验客户端是否合法。
     *
     * @param clientId 客户端标识
     * @return 客户端
     * @since 1.0.0
     */
    default OAuth2ClientDO validOAuthClientFromCache(String clientId) {
        return validOAuthClientFromCache(clientId, null, null, null, null);
    }

    /**
     * 从缓存中，校验客户端是否合法。
     * <p>
     * 非空时，进行校验
     *
     * @param clientId 客户端编号
     * @param clientSecret 客户端密钥
     * @param authorizedGrantType 授权方式
     * @param scopes 授权范围
     * @param redirectUri 重定向地址
     * @return 客户端
     * @since 1.0.0
     */
    OAuth2ClientDO validOAuthClientFromCache(String clientId, String clientSecret, String authorizedGrantType,
                                             Collection<String> scopes, String redirectUri);

}
