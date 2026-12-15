package com.ruoyi.system.social.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 社交用户 Response DTO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SocialUserRespDTO {

    /**
     * 社交用户的 OpenID。
     *
     * @since 1.0.0
     */
    private String openid;
    /**
     * 社交用户的昵称。
     *
     * @since 1.0.0
     */
    private String nickname;
    /**
     * 社交用户的头像。
     *
     * @since 1.0.0
     */
    private String avatar;

    /**
     * 关联的用户编号。
     *
     * @since 1.0.0
     */
    private Long userId;

}
