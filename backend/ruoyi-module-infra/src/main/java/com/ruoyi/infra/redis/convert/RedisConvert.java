package com.ruoyi.infra.redis.convert;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.infra.redis.model.vo.RedisMonitorRespVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.ArrayList;
import java.util.Properties;

/**
 * 转换Redis相关的数据对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface RedisConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    RedisConvert INSTANCE = Mappers.getMapper(RedisConvert.class);

    /**
     * 根据输入构建。
     *
     * @param info 信息
     * @param dbSize 数据库大小
     * @param commandStats 命令统计信息
     * @return 管理端Redis 监控信息
     * @since 1.0.0
     */
    default RedisMonitorRespVO build(Properties info, Long dbSize, Properties commandStats) {
        RedisMonitorRespVO respVO = RedisMonitorRespVO.builder().info(info).dbSize(dbSize)
                .commandStats(new ArrayList<>(commandStats.size())).build();
        commandStats.forEach((key, value) -> {
            respVO.getCommandStats().add(RedisMonitorRespVO.CommandStat.builder()
                    .command(StrUtil.subAfter((String) key, "cmdstat_", false))
                    .calls(Long.valueOf(StrUtil.subBetween((String) value, "calls=", ",")))
                    .usec(Long.valueOf(StrUtil.subBetween((String) value, "usec=", ",")))
                    .build());
        });
        return respVO;
    }

}
