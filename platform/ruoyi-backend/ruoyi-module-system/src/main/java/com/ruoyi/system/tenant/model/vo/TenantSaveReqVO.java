package com.ruoyi.system.tenant.model.vo;

import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端租户创建/修改。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 租户创建/修改 Request VO")
@Data
public class TenantSaveReqVO {

    /**
     * 租户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户编号", example = "1024")
    private Long id;

    /**
     * 租户名。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋道")
    @NotNull(message = "租户名不能为空")
    private String name;

    /**
     * 联系人。
     *
     * @since 1.0.0
     */
    @Schema(description = "联系人", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @NotNull(message = "联系人不能为空")
    private String contactName;

    /**
     * 联系手机。
     *
     * @since 1.0.0
     */
    @Schema(description = "联系手机", example = "15601691300")
    private String contactMobile;

    /**
     * 租户状态。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "租户状态")
    private Integer status;

    /**
     * 绑定域名数组。
     *
     * @since 1.0.0
     */
    @Schema(description = "绑定域名数组", example = "https://www.iocoder.cn")
    private List<String> websites;

    /**
     * 租户套餐编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "租户套餐编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "租户套餐编号不能为空")
    private Long packageId;

    /**
     * 过期时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "过期时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "过期时间不能为空")
    private LocalDateTime expireTime;

    /**
     * 账号数量。
     *
     * @since 1.0.0
     */
    @Schema(description = "账号数量", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "账号数量不能为空")
    private Integer accountCount;

    // ========== 仅【创建】时，需要传递的字段 ==========

    /**
     * 用户账号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    @Pattern(regexp = "^[a-zA-Z0-9]{4,30}$", message = "用户账号由 数字、字母 组成")
    @Size(min = 4, max = 30, message = "用户账号长度为 4-30 个字符")
    private String username;

    /**
     * 密码。
     *
     * @since 1.0.0
     */
    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    @Length(min = 4, max = 16, message = "密码长度为 4-16 位")
    private String password;

    /**
     * 判断用户名是否有效。
     *
     * @return 用户名有效时为 true，否则为 false
     * @since 1.0.0
     */
    @AssertTrue(message = "用户账号、密码不能为空")
    @JsonIgnore
    public boolean isUsernameValid() {
        return id != null // 修改时，不需要传递
                || (ObjectUtil.isAllNotEmpty(username, password)); // 新增时，必须都传递 username、password
    }

}
