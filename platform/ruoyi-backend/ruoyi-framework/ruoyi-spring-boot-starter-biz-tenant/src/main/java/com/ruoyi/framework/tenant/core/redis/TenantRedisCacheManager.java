package com.ruoyi.framework.tenant.core.redis;

import org.springframework.cache.support.NoOpCache;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.redis.core.TimeoutRedisCacheManager;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.lang.NonNull;

import java.util.Set;

/**
 * 多租户的 {@link RedisCacheManager} 实现类。
 * <p>
 * 操作指定 name 的 {@link Cache} 时，自动拼接租户后缀，格式为 name + ":" + tenantId + 后缀
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class TenantRedisCacheManager extends TimeoutRedisCacheManager {

    /**
     * 拆分。
     *
     * @since 1.0.0
     */
    private static final String SPLIT = "#";

    /**
     * 不按租户隔离的缓存名称集合。
     *
     * @since 1.0.0
     */
    private final Set<String> ignoreCaches;

    /**
     * 创建 TenantRedisCacheManager 实例并初始化缓存写入器、默认缓存配置。
     *
     * @param cacheWriter 缓存写入器
     * @param defaultCacheConfiguration 默认缓存配置
     * @param ignoreCaches 参与处理的元素集合
     * @since 1.0.0
     */
    public TenantRedisCacheManager(RedisCacheWriter cacheWriter,
                                   RedisCacheConfiguration defaultCacheConfiguration,
                                   Set<String> ignoreCaches) {
        super(cacheWriter, defaultCacheConfiguration);
        this.ignoreCaches = ignoreCaches;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Cache getCache(@NonNull String name) {
        String[] names = StrUtil.splitToArray(name, SPLIT);
        // 如果开启多租户，则 name 拼接租户后缀
        if (CollUtil.contains(ignoreCaches, names[0])) {
            return super.getCache(name);
        }
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null || TenantContextHolder.isIgnore()) {
            return new NoOpCache(name);
        }
        // 超时后缀由父类解析，租户编号必须属于缓存名称本身。
        return super.getCache(names[0] + ":" + tenantId + name.substring(names[0].length()));
    }

}
