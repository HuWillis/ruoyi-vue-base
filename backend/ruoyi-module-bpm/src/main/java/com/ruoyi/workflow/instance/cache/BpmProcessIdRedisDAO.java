package com.ruoyi.workflow.instance.cache;

import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.workflow.common.constants.RedisKeyConstants;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.LocalDateTime;

import static cn.hutool.core.date.DatePattern.*;

/**
 * BPM 流程 Id 编码的 Redis DAO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Repository
public class BpmProcessIdRedisDAO {

    /**
     * 字符串缓存操作模板。
     *
     * @since 1.0.0
     */
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 生成序号，使用定义的 processIdRule 规则生成。
     *
     * @param processIdRule 规则
     * @return 序号
     * @since 1.0.0
     */
    public String generate(BpmModelMetaInfoVO.ProcessIdRule processIdRule) {
        // 生成日期前缀
        String infix = "";
        switch (processIdRule.getInfix()) {
            case "DAY":
                infix = DateUtil.format(LocalDateTime.now(), PURE_DATE_PATTERN);
                break;
            case "HOUR":
                infix = DateUtil.format(LocalDateTime.now(), PURE_DATE_PATTERN + "HH");
                break;
            case "MINUTE":
                infix = DateUtil.format(LocalDateTime.now(), PURE_DATE_PATTERN + "HHmm");
                break;
            case "SECOND":
                infix = DateUtil.format(LocalDateTime.now(), PURE_DATETIME_PATTERN);
                break;
        }

        // 生成序号
        String noPrefix = processIdRule.getPrefix() + infix + processIdRule.getPostfix();
        // Flowable 主键全库唯一，计数器与生成的编号必须使用相同的租户维度。
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId != null) {
            noPrefix = tenantId + "-" + noPrefix;
        }
        String key = RedisKeyConstants.BPM_PROCESS_ID + noPrefix;
        Long no = stringRedisTemplate.opsForValue().increment(key);
        if (StrUtil.isNotEmpty(infix)) {
            // 仅带日期的计数器可过期，固定前缀必须保留序号以免主键重复。
            stringRedisTemplate.expire(key, Duration.ofDays(1L));
        }
        return noPrefix + String.format("%0" + processIdRule.getLength() + "d", no);
    }

}
