package com.ruoyi.framework.signature.core.redis;

import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

/**
 * HTTP API 签名 Redis DAO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
public class ApiSignatureRedisDAO {

    /**
     * 字符串缓存操作模板。
     *
     * @since 1.0.0
     */
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 验签随机数。
     *
     * <p>
     * KEY 格式：signature_nonce:%s // 参数为 随机数
     * VALUE 格式：String
     * 过期时间：不固定
     *
     * @since 1.0.0
     */
    private static final String SIGNATURE_NONCE = "api_signature_nonce:%s:%s";

    /**
     * 签名密钥。
     *
     * <p>
     * HASH 结构
     * KEY 格式：%s // 参数为 appid
     * VALUE 格式：String
     * 过期时间：永不过期（预加载到 Redis）
     *
     * @since 1.0.0
     */
    private static final String SIGNATURE_APPID = "api_signature_app";

    // ========== 验签随机数 ==========

    /**
     * 读取请求使用的随机串。
     *
     * @param appId 应用编号
     * @param nonce 请求随机串
     * @return 请求使用的随机串
     * @since 1.0.0
     */
    public String getNonce(String appId, String nonce) {
        return stringRedisTemplate.opsForValue().get(formatNonceKey(appId, nonce));
    }

    /**
     * 记录请求随机串以识别重复请求。
     *
     * @param appId 应用编号
     * @param nonce 请求随机串
     * @param time 时间
     * @param timeUnit 时间Unit
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    public Boolean setNonce(String appId, String nonce, int time, TimeUnit timeUnit) {
        return stringRedisTemplate.opsForValue().setIfAbsent(formatNonceKey(appId, nonce), "", time, timeUnit);
    }

    /**
     * 构造请求随机串对应的缓存键。
     *
     * @param appId 应用编号
     * @param nonce 请求随机串
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String formatNonceKey(String appId, String nonce) {
        return String.format(SIGNATURE_NONCE, appId, nonce);
    }

    // ========== 签名密钥 ==========

    /**
     * 获取应用密钥。
     *
     * @param appId 应用编号
     * @return 应用密钥
     * @since 1.0.0
     */
    public String getAppSecret(String appId) {
        return (String) stringRedisTemplate.opsForHash().get(SIGNATURE_APPID, appId);
    }

}
