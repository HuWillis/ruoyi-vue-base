package com.ruoyi.infra.common;

import java.time.LocalDateTime;
import java.util.function.ToIntBiFunction;

/**
 * 访问、异常和调度日志共用的过期清理规则。各自的 Mapper 负责表和租户条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public final class LogCleanup {

    /**
     * 保持原有的单次任务批数上限，避免长时间占用调度线程。
     *
     * @since 1.0.0
     */
    private static final int MAX_BATCHES = Short.MAX_VALUE;

    /** 仅通过静态方法清理。 */
    private LogCleanup() {
    }

    /**
     * 在本轮任务开始时固定截止时间。最后一个不满批次代表存量已清完。
     *
     * @param days 保留天数
     * @param limit 每批最多删除的行数
     * @param deleteBatch 按截止时间和条数删除，返回实际行数
     * @return 本轮删除总数
     * @throws IllegalArgumentException 保留期为负数或批量大小不为正数
     * @throws ArithmeticException 累计删除条数超出整数范围
     * @since 1.0.0
     */
    public static int deleteExpired(int days, int limit, ToIntBiFunction<LocalDateTime, Integer> deleteBatch) {
        if (days < 0 || limit <= 0) {
            throw new IllegalArgumentException("保留天数不能为负数，每批删除条数必须大于零");
        }
        LocalDateTime cutoff = LocalDateTime.now().minusDays(days);
        int total = 0;
        for (int batch = 0; batch < MAX_BATCHES; batch++) {
            int deleted = deleteBatch.applyAsInt(cutoff, limit);
            total = Math.addExact(total, deleted);
            if (deleted < limit) {
                break;
            }
        }
        return total;
    }

}
