package com.ruoyi.system.oauth2.convert;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.ruoyi.common.core.KeyValue;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.system.oauth2.model.vo.open.OAuth2OpenAccessTokenRespVO;
import com.ruoyi.system.oauth2.model.vo.open.OAuth2OpenAuthorizeInfoRespVO;
import com.ruoyi.system.oauth2.model.vo.open.OAuth2OpenCheckTokenRespVO;
import com.ruoyi.system.oauth2.model.entity.OAuth2AccessTokenDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2ApproveDO;
import com.ruoyi.system.oauth2.model.entity.OAuth2ClientDO;
import com.ruoyi.system.oauth2.util.OAuth2Utils;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 转换OAuth2打开相关的数据对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface OAuth2OpenConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    OAuth2OpenConvert INSTANCE = Mappers.getMapper(OAuth2OpenConvert.class);

    /**
     * 转换源对象并映射目标字段。
     *
     * @param bean OAuth2 访问令牌持久化对象
     * @return 管理端【开放接口】访问令牌
     * @since 1.0.0
     */
    default OAuth2OpenAccessTokenRespVO convert(OAuth2AccessTokenDO bean) {
        OAuth2OpenAccessTokenRespVO respVO = BeanUtils.toBean(bean, OAuth2OpenAccessTokenRespVO.class);
        respVO.setTokenType(SecurityFrameworkUtils.AUTHORIZATION_BEARER.toLowerCase());
        respVO.setExpiresIn(OAuth2Utils.getExpiresIn(bean.getExpiresTime()));
        respVO.setScope(OAuth2Utils.buildScopeStr(bean.getScopes()));
        return respVO;
    }

    /**
     * 将输入转换为 OAuth2OpenCheckTokenRespVO。
     *
     * @param bean OAuth2 访问令牌持久化对象
     * @return 管理端【开放接口】校验令牌
     * @since 1.0.0
     */
    default OAuth2OpenCheckTokenRespVO convert2(OAuth2AccessTokenDO bean) {
        OAuth2OpenCheckTokenRespVO respVO = BeanUtils.toBean(bean, OAuth2OpenCheckTokenRespVO.class);
        respVO.setExp(LocalDateTimeUtil.toEpochMilli(bean.getExpiresTime()) / 1000L);
        respVO.setUserType(UserTypeEnum.ADMIN.getValue());
        return respVO;
    }

    /**
     * 转换源对象并映射目标字段。
     *
     * @param client OAuth2 客户端持久化对象
     * @param approves 参与处理的元素集合
     * @return 管理端授权页的信息
     * @since 1.0.0
     */
    default OAuth2OpenAuthorizeInfoRespVO convert(OAuth2ClientDO client, List<OAuth2ApproveDO> approves) {
        // 构建 scopes
        List<KeyValue<String, Boolean>> scopes = new ArrayList<>(client.getScopes().size());
        Map<String, OAuth2ApproveDO> approveMap = CollectionUtils.convertMap(approves, OAuth2ApproveDO::getScope);
        client.getScopes().forEach(scope -> {
            OAuth2ApproveDO approve = approveMap.get(scope);
            scopes.add(new KeyValue<>(scope, approve != null ? approve.getApproved() : false));
        });
        // 拼接返回
        return new OAuth2OpenAuthorizeInfoRespVO(
                new OAuth2OpenAuthorizeInfoRespVO.Client(client.getName(), client.getLogo()), scopes);
    }

}
