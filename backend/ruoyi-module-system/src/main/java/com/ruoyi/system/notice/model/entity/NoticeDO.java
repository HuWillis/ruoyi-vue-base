package com.ruoyi.system.notice.model.entity;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.system.notice.model.enums.NoticeTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 通知公告表，映射表 {@code system_notice}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("system_notice")
@KeySequence("system_notice_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
public class NoticeDO extends TenantBaseDO {

    /**
     * 公告ID。
     *
     * @since 1.0.0
     */
    private Long id;
    /**
     * 公告标题。
     *
     * @since 1.0.0
     */
    private String title;
    /**
     * 公告类型。
     * <p>
     * 枚举 {@link NoticeTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer type;
    /**
     * 公告内容。
     *
     * @since 1.0.0
     */
    private String content;
    /**
     * 公告状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;

}
