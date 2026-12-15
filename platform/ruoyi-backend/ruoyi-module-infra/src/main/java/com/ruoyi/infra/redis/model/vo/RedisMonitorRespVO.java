package com.ruoyi.infra.redis.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Properties;

/**
 * 管理端Redis 监控信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - Redis 监控信息 Response VO")
@Data
@Builder
@AllArgsConstructor
public class RedisMonitorRespVO {

    /**
     * Redis info 指令结果,具体字段，查看 Redis 文档。
     *
     * @since 1.0.0
     */
    @Schema(description = "Redis info 指令结果,具体字段，查看 Redis 文档", requiredMode = Schema.RequiredMode.REQUIRED)
    private Properties info;

    /**
     * Redis key 数量。
     *
     * @since 1.0.0
     */
    @Schema(description = "Redis key 数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    private Long dbSize;

    /**
     * 命令统计信息。
     *
     * @since 1.0.0
     */
    @Schema(description = "CommandStat 数组", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<CommandStat> commandStats;

    /**
     * Redis 命令统计结果。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "Redis 命令统计结果")
    @Data
    @Builder
    @AllArgsConstructor
    public static class CommandStat {

        /**
         * Redis 命令。
         *
         * @since 1.0.0
         */
        @Schema(description = "Redis 命令", requiredMode = Schema.RequiredMode.REQUIRED, example = "get")
        private String command;

        /**
         * 调用次数。
         *
         * @since 1.0.0
         */
        @Schema(description = "调用次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
        private Long calls;

        /**
         * 消耗 CPU 秒数。
         *
         * @since 1.0.0
         */
        @Schema(description = "消耗 CPU 秒数", requiredMode = Schema.RequiredMode.REQUIRED, example = "666")
        private Long usec;

    }

}
