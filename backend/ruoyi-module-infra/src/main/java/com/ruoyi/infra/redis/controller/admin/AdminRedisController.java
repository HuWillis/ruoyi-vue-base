package com.ruoyi.infra.redis.controller.admin;

import com.ruoyi.framework.tenant.core.web.PlatformOnly;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.infra.redis.model.vo.RedisMonitorRespVO;
import com.ruoyi.infra.redis.convert.RedisConvert;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.data.redis.connection.RedisServerCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Properties;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端Redis 监控接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - Redis 监控")
@PlatformOnly
@RestController("redisController")
@RequestMapping("/infra/redis")
public class AdminRedisController {

    /**
     * 字符串缓存操作模板。
     *
     * @since 1.0.0
     */
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 获取 Redis 监控信息。
     *
     * @return Redis 监控信息
     * @since 1.0.0
     */
    @GetMapping("/get-monitor-info")
    @Operation(summary = "获得 Redis 监控信息")
    @PreAuthorize("@ss.hasPermission('infra:redis:get-monitor-info')")
    public CommonResult<RedisMonitorRespVO> getRedisMonitorInfo() {
        // 获得 Redis 统计信息
        Properties info = stringRedisTemplate.execute((RedisCallback<Properties>) RedisServerCommands::info);
        Long dbSize = stringRedisTemplate.execute(RedisServerCommands::dbSize);
        Properties commandStats = stringRedisTemplate.execute((
                RedisCallback<Properties>) connection -> connection.serverCommands().info("commandstats"));
        assert commandStats != null; // 断言，避免警告
        // 拼接结果返回
        return success(RedisConvert.INSTANCE.build(info, dbSize, commandStats));
    }

}
