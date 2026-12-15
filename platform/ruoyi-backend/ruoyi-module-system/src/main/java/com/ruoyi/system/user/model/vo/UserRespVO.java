package com.ruoyi.system.user.model.vo;

import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.excel.core.convert.DictConvert;
import com.ruoyi.system.common.constants.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelIgnoreUnannotated;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * 管理端用户信息。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 用户信息 Response VO")
@Data
@ExcelIgnoreUnannotated
public class UserRespVO{

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("用户编号")
    private Long id;

    /**
     * 用户账号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户账号", requiredMode = Schema.RequiredMode.REQUIRED, example = "ruoyi")
    @ExcelProperty("用户名称")
    private String username;

    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("用户昵称")
    private String nickname;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    @Schema(description = "备注", example = "我是一个用户")
    private String remark;

    /**
     * 部门编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门ID", example = "我是一个用户")
    private Long deptId;
    /**
     * 部门名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "部门名称", example = "IT 部")
    @ExcelProperty("部门名称")
    private String deptName;

    /**
     * 岗位编号集合。
     *
     * @since 1.0.0
     */
    @Schema(description = "岗位编号数组", example = "1")
    private Set<Long> postIds;

    /**
     * 用户邮箱。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户邮箱", example = "ruoyi@iocoder.cn")
    @ExcelProperty("用户邮箱")
    private String email;

    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    @Schema(description = "手机号码", example = "15601691300")
    @ExcelProperty("手机号码")
    private String mobile;

    /**
     * 性别。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户性别，参见 SexEnum 枚举类", example = "1")
    @ExcelProperty(value = "用户性别", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.USER_SEX)
    private Integer sex;

    /**
     * 头像地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户头像", example = "https://www.iocoder.cn/xxx.png")
    private String avatar;

    /**
     * 状态，参见 CommonStatusEnum 枚举类。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态，参见 CommonStatusEnum 枚举类", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "帐号状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.COMMON_STATUS)
    private Integer status;

    /**
     * 登录IP地址。
     *
     * @since 1.0.0
     */
    @Schema(description = "最后登录 IP", requiredMode = Schema.RequiredMode.REQUIRED, example = "192.168.1.1")
    @ExcelProperty("最后登录IP")
    private String loginIp;

    /**
     * 最后登录时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "最后登录时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "时间戳格式")
    @ExcelProperty("最后登录时间")
    private LocalDateTime loginDate;

    /**
     * 创建时间。
     *
     * @since 1.0.0
     */
    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "时间戳格式")
    private LocalDateTime createTime;

}
