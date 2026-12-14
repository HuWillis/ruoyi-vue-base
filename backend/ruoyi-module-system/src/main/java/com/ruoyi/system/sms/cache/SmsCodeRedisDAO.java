package com.ruoyi.system.sms.cache;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import cn.hutool.core.date.DateUtil;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;

import static cn.hutool.core.date.DatePattern.PURE_DATE_PATTERN;
import static com.ruoyi.system.common.constants.RedisKeyConstants.SMS_CODE_SEND_IP_COUNT;
import static com.ruoyi.system.common.constants.RedisKeyConstants.SMS_CODE_SEND_IP_HOUR_COUNT;
import static com.ruoyi.system.common.constants.RedisKeyConstants.SMS_CODE_VALIDATE_COUNT;

/**
 * 短信验证码的 RedisDAO。
 * <p>
 * 1. 校验次数：按验证码记录计数，每次校验先预占一次，校验正确时归还、错误时保留，达到上限后该验证码作废；
 *    重新发送会生成新的验证码记录，因此重新计数
 * 2. IP 发送数量：按自然日、自然小时跨手机号累计，达到任一上限后拒绝发送
 * <p>
 * 次数通过 Lua 脚本原子预占，并发请求不会超过上限。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Repository
public class SmsCodeRedisDAO {

    /**
     * IP 发送数量的有效期，覆盖当日剩余时间即可。
     *
     * @since 1.0.0
     */
    private static final Duration SEND_IP_COUNT_TIMEOUT = Duration.ofDays(1);
    /**
     * IP 每小时发送数量的有效期，覆盖当前小时剩余时间即可。
     *
     * @since 1.0.0
     */
    private static final Duration SEND_IP_HOUR_COUNT_TIMEOUT = Duration.ofHours(1);
    /**
     * IP 每小时发送数量的时间格式，按自然小时分桶。
     *
     * @since 1.0.0
     */
    private static final String SEND_IP_HOUR_PATTERN = "yyyyMMddHH";

    // DONE @AI：评估过 Redisson，不简化。RRateLimiter 是令牌桶，不能归还许可（正确校验不消耗次数），
    // 也无法对齐自然日、自然小时，且每次需读取或设置速率配置，状态和请求更多；RAtomicLong 的自增、设置有效期、
    // 超限回滚、归还是多次独立请求，不是原子操作，归还时还可能把已过期的 Key 以无有效期的方式重新创建。
    // 保留下面两段简短的 Lua 脚本，一次请求原子完成预占或归还
    /**
     * 预占次数的脚本：ARGV 依次为上限、有效期秒数；首次计数时设置有效期，超过上限时回滚并返回 0。
     *
     * @since 1.0.0
     */
    private static final RedisScript<Long> RESERVE_SCRIPT = new DefaultRedisScript<>(
            "local count = redis.call('INCR', KEYS[1])\n"
                    + "if count == 1 then\n"
                    + "    redis.call('EXPIRE', KEYS[1], ARGV[2])\n"
                    + "end\n"
                    + "if count > tonumber(ARGV[1]) then\n"
                    + "    redis.call('DECR', KEYS[1])\n"
                    + "    return 0\n"
                    + "end\n"
                    + "return 1\n", Long.class);
    /**
     * 归还次数的脚本：计数大于 0 时扣减，保留原有效期；已过期或不存在时不处理。
     *
     * @since 1.0.0
     */
    private static final RedisScript<Long> RELEASE_SCRIPT = new DefaultRedisScript<>(
            "if tonumber(redis.call('GET', KEYS[1]) or '0') > 0 then\n"
                    + "    return redis.call('DECR', KEYS[1])\n"
                    + "end\n"
                    + "return 0\n", Long.class);

    /**
     * 字符串缓存操作模板。
     *
     * @since 1.0.0
     */
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 预占验证码的一次校验次数。
     *
     * @param id 验证码编号
     * @param limit 最大校验错误次数
     * @param timeout 计数有效期，与验证码有效期一致
     * @return 是否预占成功；已达上限时返回 false
     * @since 1.0.0
     */
    public boolean tryReserveValidateCount(Long id, int limit, Duration timeout) {
        return tryReserve(validationKey(id), limit, timeout);
    }

    /**
     * 归还验证码已预占的校验次数。
     *
     * @param id 验证码编号
     * @since 1.0.0
     */
    public void releaseValidateCount(Long id) {
        release(validationKey(id));
    }

    /**
     * 预占 IP 当日的一次发送数量。
     *
     * @param ip 发送 IP
     * @param time 发送时间，决定所属自然日
     * @param limit 每日发送最大数量
     * @return 是否预占成功；已达上限时返回 false
     * @since 1.0.0
     */
    public boolean tryReserveSendIpDayCount(String ip, LocalDateTime time, int limit) {
        return tryReserve(formatSendIpDayKey(ip, time), limit, SEND_IP_COUNT_TIMEOUT);
    }

    /**
     * 归还 IP 当日已预占的一次发送数量。
     *
     * @param ip 发送 IP
     * @param time 预占时使用的发送时间
     * @since 1.0.0
     */
    public void releaseSendIpDayCount(String ip, LocalDateTime time) {
        release(formatSendIpDayKey(ip, time));
    }

    /**
     * 预占 IP 当前小时的一次发送数量。
     *
     * @param ip 发送 IP
     * @param time 发送时间，决定所属自然小时
     * @param limit 每小时发送最大数量
     * @return 是否预占成功；已达上限时返回 false
     * @since 1.0.0
     */
    public boolean tryReserveSendIpHourCount(String ip, LocalDateTime time, int limit) {
        String redisKey = String.format(SMS_CODE_SEND_IP_HOUR_COUNT, DateUtil.format(time, SEND_IP_HOUR_PATTERN), ip);
        return tryReserve(redisKey, limit, SEND_IP_HOUR_COUNT_TIMEOUT);
    }

    /**
     * 格式化发送IP地址天键。
     *
     * @param ip IP地址
     * @param time 时间
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String formatSendIpDayKey(String ip, LocalDateTime time) {
        return String.format(SMS_CODE_SEND_IP_COUNT, DateUtil.format(time, PURE_DATE_PATTERN), ip);
    }

    /**
     * 尝试占用短信发送额度以限制并发发送。
     *
     * @param redisKey Redis键名
     * @param limit 条数上限
     * @param timeout 超时时间
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    private boolean tryReserve(String redisKey, int limit, Duration timeout) {
        Long result = stringRedisTemplate.execute(RESERVE_SCRIPT, Collections.singletonList(redisKey),
                String.valueOf(limit), String.valueOf(timeout.getSeconds()));
        return result != null && result == 1;
    }

    /**
     * 释放已预留的短信发送额度。
     *
     * @param redisKey Redis键名
     * @since 1.0.0
     */
    private void release(String redisKey) {
        stringRedisTemplate.execute(RELEASE_SCRIPT, Collections.singletonList(redisKey));
    }


    /**
     * 验证次数按租户和验证码计数。发送端的 IP 风控仍跨租户共享，防止切换租户绕开总限额。
     *
     * @param id 验证码记录编号
     * @return 验证计数的缓存键
     * @since 1.0.0
     */
    private static String validationKey(Long id) {
        String key = String.format(SMS_CODE_VALIDATE_COUNT, id);
        Long tenantId = TenantContextHolder.getTenantId();
        return tenantId == null ? key : key + ":" + tenantId;
    }
}
