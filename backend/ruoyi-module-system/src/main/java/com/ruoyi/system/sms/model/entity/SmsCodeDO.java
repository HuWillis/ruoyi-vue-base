package com.ruoyi.system.sms.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.framework.mybatis.core.type.IntegerBooleanTypeHandler;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 手机验证码持久化对象，映射表 {@code system_sms_code}。
 * <p>
 * idx_mobile 索引：基于 {@link #mobile} 字段
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "system_sms_code", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsCodeDO extends TenantBaseDO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "sms_code_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long smsCodeId;
    /**
     * 手机号。
     *
     * @since 1.0.0
     */
    private String mobile;
    /**
     * 验证码。
     *
     * @since 1.0.0
     */
    private String code;
    /**
     * 发送场景。
     * <p>
     * 枚举 {@link SmsCodeDO}
     *
     * @since 1.0.0
     */
    private Integer scene;
    /**
     * 创建 IP。
     *
     * @since 1.0.0
     */
    private String createIp;
    /**
     * 今日发送的第几条。
     *
     * @since 1.0.0
     */
    private Integer todayIndex;
    /**
     * 是否使用。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = IntegerBooleanTypeHandler.class)
    private Boolean used;
    /**
     * 使用时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime usedTime;
    /**
     * 使用 IP。
     *
     * @since 1.0.0
     */
    private String usedIp;

}
