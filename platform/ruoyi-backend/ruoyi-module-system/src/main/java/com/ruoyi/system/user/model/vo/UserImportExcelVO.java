package com.ruoyi.system.user.model.vo;

import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.excel.core.convert.DictConvert;
import com.ruoyi.system.common.constants.DictTypeConstants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * 用户 Excel 导入 VO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserImportExcelVO {

    /**
     * 用户账号。
     *
     * @since 1.0.0
     */
    @ExcelProperty("登录名称")
    private String username;

    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    @ExcelProperty("用户名称")
    private String nickname;

    /**
     * 部门编号。
     *
     * @since 1.0.0
     */
    @ExcelProperty("部门编号")
    private Long deptId;

    /**
     * 电子邮箱。
     *
     * @since 1.0.0
     */
    @ExcelProperty("用户邮箱")
    private String email;

    /**
     * 手机号码。
     *
     * @since 1.0.0
     */
    @ExcelProperty("手机号码")
    private String mobile;

    /**
     * 性别。
     *
     * @since 1.0.0
     */
    @ExcelProperty(value = "用户性别", converter = DictConvert.class)
    @DictFormat(value = DictTypeConstants.USER_SEX, includeCode = true)
    private Integer sex;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    @ExcelProperty(value = "账号状态", converter = DictConvert.class)
    @DictFormat(value = DictTypeConstants.COMMON_STATUS, includeCode = true)
    private Integer status;

}
