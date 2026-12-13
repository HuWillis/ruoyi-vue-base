package com.ruoyi.system.user.api.dto;

import com.ruoyi.common.enums.CommonStatusEnum;
import lombok.Data;

import java.util.Set;

/**
 * 后台用户 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class AdminUserRespDTO {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    private Long id;
    /**
     * 用户账号。
     *
     * @since 1.0.0
     */
    private String username;
    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    private String nickname;
    /**
     * 帐号状态。
     * <p>
     * 枚举 {@link CommonStatusEnum}
     *
     * @since 1.0.0
     */
    private Integer status;

    /**
     * 部门ID。
     *
     * @since 1.0.0
     */
    private Long deptId;
    /**
     * 岗位编号数组。
     *
     * @since 1.0.0
     */
    private Set<Long> postIds;
    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    private String mobile;
    /**
     * 用户邮箱。
     *
     * @since 1.0.0
     */
    private String email;
    /**
     * 用户性别。
     *
     * @since 1.0.0
     */
    private Integer sex;
    /**
     * 用户头像。
     *
     * @since 1.0.0
     */
    private String avatar;

}
