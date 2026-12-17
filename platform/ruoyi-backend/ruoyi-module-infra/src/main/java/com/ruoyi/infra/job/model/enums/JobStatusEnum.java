package com.ruoyi.infra.job.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.quartz.impl.jdbcjobstore.Constants;

import java.util.Collections;
import java.util.Set;

/**
 * 任务状态的枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "infra_job_status", name = "定时任务状态",
        code = "status")
public enum JobStatusEnum {

    /**
     * 初始化中。
     *
     * @since 1.0.0
     */
    @DictItem(label = "初始化中", color = "primary", sort = 0)
    INIT(0, Collections.emptySet()),
    /**
     * 开启。
     *
     * @since 1.0.0
     */
    @DictItem(label = "正常", color = "success", sort = 1)
    NORMAL(1, Sets.newHashSet(Constants.STATE_WAITING, Constants.STATE_ACQUIRED, Constants.STATE_BLOCKED)),
    /**
     * 暂停。
     *
     * @since 1.0.0
     */
    @DictItem(label = "暂停", color = "danger", sort = 2)
    STOP(2, Sets.newHashSet(Constants.STATE_PAUSED, Constants.STATE_PAUSED_BLOCKED));

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private final Integer status;
    /**
     * 对应的 Quartz 触发器的状态集合。
     *
     * @since 1.0.0
     */
    private final Set<String> quartzStates;

}
