package com.ruoyi.common.exception;

import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.common.exception.enums.ServiceErrorCodeRange;
import lombok.Data;

/**
 * 错误码对象。
 * <p>
 * 全局错误码，占用 [0, 999], 参见 {@link GlobalErrorCodeConstants}
 * 业务异常错误码，占用 [1 000 000 000, +∞)，参见 {@link ServiceErrorCodeRange}
 * <p>
 * TODO 错误码设计成对象的原因，为未来的 i18 国际化做准备
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class ErrorCode {

    /**
     * 错误码。
     *
     * @since 1.0.0
     */
    private final Integer code;
    /**
     * 错误提示。
     *
     * @since 1.0.0
     */
    private final String msg;

    /**
     * 创建 ErrorCode 实例并初始化编码、消息内容。
     *
     * @param code 编码
     * @param message 消息内容
     * @since 1.0.0
     */
    public ErrorCode(Integer code, String message) {
        this.code = code;
        this.msg = message;
    }

}
