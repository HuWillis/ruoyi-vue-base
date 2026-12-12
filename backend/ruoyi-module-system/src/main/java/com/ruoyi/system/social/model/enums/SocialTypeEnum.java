package com.ruoyi.system.social.model.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 社交平台的类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum SocialTypeEnum implements ArrayValuable<Integer> {

    /**
     * Gitee。
     *
     * @see <a href="https://gitee.com/api/v5/oauth_doc#/">接入文档</a>
     * @since 1.0.0
     */
    GITEE(10, "GITEE"),
    /**
     * 钉钉。
     *
     * 使用新版登录，对应 JustAuth 的 DINGTALK_V2，相关反馈：https://t.zsxq.com/QY7xI
     *
     * @see <a href="https://open.dingtalk.com/document/app/obtain-identity-credentials">接入文档</a>
     * @since 1.0.0
     */
    DINGTALK(20, "DINGTALK_V2"),

    /**
     * 企业微信。
     *
     * @see <a href="https://xkcoding.com/2019/08/06/use-justauth-integration-wechat-enterprise.html">接入文档</a>
     * @since 1.0.0
     */
    WECHAT_ENTERPRISE(30, "WECHAT_ENTERPRISE"),
    /**
     * 微信公众平台 - 移动端 H5。
     *
     * @see <a href="https://www.cnblogs.com/juewuzhe/p/11905461.html">接入文档</a>
     * @since 1.0.0
     */
    WECHAT_MP(31, "WECHAT_MP"),
    /**
     * 微信开放平台 - 网站应用 PC 端扫码授权登录。
     *
     * @see <a href="https://justauth.wiki/guide/oauth/wechat_open/#_2-申请开发者资质认证">接入文档</a>
     * @since 1.0.0
     */
    WECHAT_OPEN(32, "WECHAT_OPEN"),
    /**
     * 微信小程序。
     *
     * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/framework/open-ability/login.html">接入文档</a>
     * @since 1.0.0
     */
    WECHAT_MINI_PROGRAM(34, "WECHAT_MINI_PROGRAM"),
    /**
     * 支付宝小程序。
     *
     * @see <a href="https://opendocs.alipay.com/mini/05dxgc?pathHash=1a3ecb13">接入文档</a>
     * @since 1.0.0
     */
    ALIPAY_MINI_PROGRAM(40, "ALIPAY"),

    /**
     * QQ 互联 - 网站应用授权登录。
     *
     * @see <a href="https://wiki.connect.qq.com/准备工作_oauth2-0">接入文档</a>
     * @since 1.0.0
     */
    QQ(50, "QQ"),
    /**
     * 微博 - 网站应用授权登录。
     *
     * @see <a href="https://open.weibo.com/wiki/授权机制说明">接入文档</a>
     * @since 1.0.0
     */
    WEIBO(60, "WEIBO"),
    ;

    /**
     * 供枚举校验器使用的可选值数组。
     *
     * @since 1.0.0
     */
    public static final Integer[] ARRAYS = Arrays.stream(values()).map(SocialTypeEnum::getType).toArray(Integer[]::new);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;
    /**
     * 类型的标识。
     *
     * @since 1.0.0
     */
    private final String source;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    /**
     * 按类型查找对应的枚举值。
     *
     * @param type 类型
     * @return 社交平台的类型枚举
     * @since 1.0.0
     */
    public static SocialTypeEnum valueOfType(Integer type) {
        return ArrayUtil.firstMatch(o -> o.getType().equals(type), values());
    }

}
