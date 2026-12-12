package com.ruoyi.system.notify.api.dto;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.validation.InEnum;
import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 站内信模板请求传输对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class NotifyTemplateReqDTO {

    /**
     * 名称。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "模版名称不能为空")
    private String name;

    /**
     * 编码。
     *
     * @since 1.0.0
     */
    @NotNull(message = "模版编码不能为空")
    private String code;

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    @NotNull(message = "模版类型不能为空")
    private Integer type;

    /**
     * 用户昵称。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "发送人名称不能为空")
    private String nickname;

    /**
     * 内容。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "模版内容不能为空")
    private String content;

    /**
     * 状态。
     *
     * @since 1.0.0
     */
    @NotNull(message = "状态不能为空")
    @InEnum(value = CommonStatusEnum.class, message = "状态必须是 {value}")
    private Integer status;

    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;

}
