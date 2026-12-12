package com.ruoyi.system.user.model.vo;

import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.validation.Mobile;
import com.ruoyi.system.logger.integration.operatelog.core.DeptParseFunction;
import com.ruoyi.system.logger.integration.operatelog.core.PostParseFunction;
import com.ruoyi.system.logger.integration.operatelog.core.SexParseFunction;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mzt.logapi.starter.annotation.DiffLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.Set;

/**
 * 管理端用户创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 用户创建/修改 Request VO")
@Data
public class UserSaveReqVO {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", example = "1024")
    private Long id;

    /**
     * 用户账号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    @NotBlank(message = "用户账号不能为空")
    @Pattern(regexp = "^[a-zA-Z0-9]{4,30}$", message = "用户账号由 数字、字母 组成")
    @Size(min = 4, max = 30, message = "用户账号长度为 4-30 个字符")
    @DiffLogField(name = "用户账号")
    private String username;

    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @Size(max = 30, message = "用户昵称长度不能超过30个字符")
    @DiffLogField(name = "用户昵称")
    private String nickname;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "我是一个用户")
    @DiffLogField(name = "备注")
    private String remark;

    /**
     * 部门编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门编号", example = "我是一个用户")
    @DiffLogField(name = "部门", function = DeptParseFunction.NAME)
    private Long deptId;

    /**
     * 岗位编号集合。
     *
     * @since 1.0.0
     */
    @Schema(description = "岗位编号数组", example = "1")
    @DiffLogField(name = "岗位", function = PostParseFunction.NAME)
    private Set<Long> postIds;

    /**
     * 用户邮箱。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户邮箱", example = "ruoyi@iocoder.cn")
    @Email(message = "邮箱格式不正确")
    @Size(max = 50, message = "邮箱长度不能超过 50 个字符")
    @DiffLogField(name = "用户邮箱")
    private String email;

    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    @Schema(description = "手机号码", example = "15601691300")
    @Mobile
    @DiffLogField(name = "手机号码")
    private String mobile;

    /**
     * 性别。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户性别，参见 SexEnum 枚举类", example = "1")
    @DiffLogField(name = "用户性别", function = SexParseFunction.NAME)
    private Integer sex;

    /**
     * 头像地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户头像", example = "https://www.iocoder.cn/xxx.png")
    @DiffLogField(name = "用户头像")
    private String avatar;

    // ========== 仅【创建】时，需要传递的字段 ==========

    /**
     * 密码。
     *
     * @since 1.0.0
     */
    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    @Length(min = 4, max = 16, message = "密码长度为 4-16 位")
    private String password;

    /**
     * 判断密码是否有效。
     *
     * @return 密码有效时为 true，否则为 false
     * @since 1.0.0
     */
    @AssertTrue(message = "密码不能为空")
    @JsonIgnore
    public boolean isPasswordValid() {
        return id != null // 修改时，不需要传递
                || (ObjectUtil.isAllNotEmpty(password)); // 新增时，必须都传递 password
    }

}
