package com.ruoyi.system.oauth2.cache;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.system.oauth2.model.entity.OAuth2AccessTokenDO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.ruoyi.system.common.constants.RedisKeyConstants.OAUTH2_ACCESS_TOKEN;

/**
 * {@link OAuth2AccessTokenDO} 的 RedisDAO
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Repository
public class OAuth2AccessTokenRedisDAO {

    /**
     * 字符串缓存操作模板。
     *
     * @since 1.0.0
     */
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 读取指定值。
     *
     * @param accessToken 访问令牌
     * @return 指定值
     * @since 1.0.0
     */
    public OAuth2AccessTokenDO get(String accessToken) {
        String redisKey = formatKey(accessToken);
        return JsonUtils.parseObject(stringRedisTemplate.opsForValue().get(redisKey), OAuth2AccessTokenDO.class);
    }

    /**
     * 写入指定值。
     *
     * @param accessTokenDO OAuth2 访问令牌持久化对象
     * @since 1.0.0
     */
    public void set(OAuth2AccessTokenDO accessTokenDO) {
        String redisKey = formatKey(accessTokenDO.getAccessToken());
        // 清理多余字段，避免缓存
        accessTokenDO.setUpdater(null).setUpdateTime(null).setCreateTime(null).setCreator(null).setDeleted(null);
        long time = LocalDateTimeUtil.between(LocalDateTime.now(), accessTokenDO.getExpiresTime(), ChronoUnit.SECONDS);
        if (time > 0) {
            stringRedisTemplate.opsForValue().set(redisKey, JsonUtils.toJsonString(accessTokenDO), time, TimeUnit.SECONDS);
        }
    }

    /**
     * 删除指定记录。
     *
     * @param accessToken 访问令牌
     * @since 1.0.0
     */
    public void delete(String accessToken) {
        String redisKey = formatKey(accessToken);
        stringRedisTemplate.delete(redisKey);
    }

    /**
     * 批量删除记录。
     *
     * @param accessTokens 参与处理的元素集合
     * @since 1.0.0
     */
    public void deleteList(Collection<String> accessTokens) {
        List<String> redisKeys = CollectionUtils.convertList(accessTokens, OAuth2AccessTokenRedisDAO::formatKey);
        stringRedisTemplate.delete(redisKeys);
    }

    /**
     * 按约定格式拼接缓存键。
     *
     * @param accessToken 访问令牌
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String formatKey(String accessToken) {
        return String.format(OAUTH2_ACCESS_TOKEN, accessToken);
    }

}
