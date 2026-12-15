package com.ruoyi.system.oauth2.service;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.system.oauth2.model.entity.OAuth2CodeDO;
import com.ruoyi.system.oauth2.mapper.OAuth2CodeMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.OAUTH2_CODE_EXPIRE;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.OAUTH2_CODE_NOT_EXISTS;

/**
 * OAuth2.0 授权码服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class OAuth2CodeServiceImpl implements OAuth2CodeService {

    /**
     * 授权码的过期时间，默认 5 分钟。
     *
     * @since 1.0.0
     */
    private static final Integer TIMEOUT = 5 * 60;

    /**
     * OAuth2编码数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private OAuth2CodeMapper oauth2CodeMapper;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public OAuth2CodeDO createAuthorizationCode(Long userId, Integer userType, String clientId,
                                                List<String> scopes, String redirectUri, String state) {
        OAuth2CodeDO codeDO = new OAuth2CodeDO().setCode(generateCode())
                .setUserId(userId).setUserType(userType)
                .setClientId(clientId).setScopes(scopes)
                .setExpiresTime(LocalDateTime.now().plusSeconds(TIMEOUT))
                .setRedirectUri(redirectUri).setState(state);
        oauth2CodeMapper.insert(codeDO);
        return codeDO;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public OAuth2CodeDO consumeAuthorizationCode(String code) {
        OAuth2CodeDO codeDO = oauth2CodeMapper.selectByCode(code);
        if (codeDO == null) {
            throw exception(OAUTH2_CODE_NOT_EXISTS);
        }
        if (DateUtils.isExpired(codeDO.getExpiresTime())) {
            throw exception(OAUTH2_CODE_EXPIRE);
        }
        oauth2CodeMapper.deleteById(codeDO.getOauth2CodeId());
        return codeDO;
    }

    /**
     * 生成编码。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String generateCode() {
        return IdUtil.fastSimpleUUID();
    }

}
