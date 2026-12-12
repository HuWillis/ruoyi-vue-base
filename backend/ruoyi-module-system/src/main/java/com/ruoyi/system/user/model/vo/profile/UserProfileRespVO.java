package com.ruoyi.system.user.model.vo.profile;

import com.ruoyi.system.dept.model.vo.DeptSimpleRespVO;
import com.ruoyi.system.dept.model.vo.post.PostSimpleRespVO;
import com.ruoyi.system.permission.model.vo.role.RoleSimpleRespVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端用户个人中心信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@Schema(description = "管理后台 - 用户个人中心信息 Response VO")
public class UserProfileRespVO {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    /**
     * 用户账号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    private String username;

    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    private String nickname;

    /**
     * 用户邮箱。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户邮箱", example = "ruoyi@iocoder.cn")
    private String email;

    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    @Schema(description = "手机号码", example = "15601691300")
    private String mobile;

    /**
     * 性别。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户性别，参见 SexEnum 枚举类", example = "1")
    private Integer sex;

    /**
     * 头像地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户头像", example = "https://www.iocoder.cn/xxx.png")
    private String avatar;

    /**
     * 登录IP地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "最后登录 IP", requiredMode = Schema.RequiredMode.REQUIRED, example = "192.168.1.1")
    private String loginIp;

    /**
     * 最后登录时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "最后登录时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "时间戳格式")
    private LocalDateTime loginDate;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "时间戳格式")
    private LocalDateTime createTime;

    /**
     * 所属角色。
     *
     * @since 1.0.0
     */
    private List<RoleSimpleRespVO> roles;
    /**
     * 所在部门。
     *
     * @since 1.0.0
     */
    private DeptSimpleRespVO dept;
    /**
     * 所属岗位数组。
     *
     * @since 1.0.0
     */
    private List<PostSimpleRespVO> posts;

}
