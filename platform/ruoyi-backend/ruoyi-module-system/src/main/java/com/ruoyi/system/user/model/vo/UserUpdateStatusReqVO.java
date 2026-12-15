package com.ruoyi.system.user.model.vo;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.validation.InEnum;
import com.ruoyi.framework.dict.validation.InDict;
import com.ruoyi.system.common.constants.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 管理端用户更新状态。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 用户更新状态 Request VO")
@Data
public class UserUpdateStatusReqVO {

    /**
     * 用户编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "角色编号不能为空")
    private Long id;

    /**
     * 状态，见 CommonStatusEnum 枚举。
     *
     * @since 1.0.0
     */
    @Schema(description = "状态，见 CommonStatusEnum 枚举", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    @InEnum(value = CommonStatusEnum.class, message = "修改状态必须是 {value}")
    @InDict(type = DictTypeConstants.COMMON_STATUS)
    private Integer status;

}
