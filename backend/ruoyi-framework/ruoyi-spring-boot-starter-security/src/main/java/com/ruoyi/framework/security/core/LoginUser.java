package com.ruoyi.framework.security.core;

import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.enums.UserTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录用户信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class LoginUser {

    /**
     * 信息键昵称。
     *
     * @since 1.0.0
     */
    public static final String INFO_KEY_NICKNAME = "nickname";
    /**
     * 信息键部门编号。
     *
     * @since 1.0.0
     */
    public static final String INFO_KEY_DEPT_ID = "deptId";

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long id;
    /**
     * 用户类型。
     * <p>
     * 关联 {@link UserTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer userType;
    /**
     * 额外的用户信息。
     *
     * @since 1.0.0
     */
    private Map<String, String> info;
    /**
     * 租户编号。
     *
     * @since 1.0.0
     */
    private Long tenantId;
    /**
     * 授权范围。
     *
     * @since 1.0.0
     */
    private List<String> scopes;
    /**
     * 过期时间。
     *
     * @since 1.0.0
     */
    private LocalDateTime expiresTime;

    // ========== 上下文 ==========
    /**
     * 上下文字段，不进行持久化。
     * <p>
     * 1. 用于基于 LoginUser 维度的临时缓存
     *
     * @since 1.0.0
     */
    @JsonIgnore
    private Map<String, Object> context;
    /**
     * 访问的租户编号。
     *
     * @since 1.0.0
     */
    private Long visitTenantId;

    /**
     * 设置调用上下文。
     *
     * @param key 键
     * @param value 值
     * @since 1.0.0
     */
    public void setContext(String key, Object value) {
        if (context == null) {
            context = new HashMap<>();
        }
        context.put(key, value);
    }

    /**
     * 获取调用上下文。
     *
     * @param <T> 数据类型
     * @param key 键
     * @param type 类型
     * @return 调用上下文
     * @since 1.0.0
     */
    public <T> T getContext(String key, Class<T> type) {
        return MapUtil.get(context, key, type);
    }

}
