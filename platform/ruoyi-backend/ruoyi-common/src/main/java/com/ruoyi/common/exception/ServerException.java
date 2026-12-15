package com.ruoyi.common.exception;

import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 服务器异常 Exception。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public final class ServerException extends RuntimeException {

    /**
     * 全局错误码。
     *
     * @see GlobalErrorCodeConstants
     * @since 1.0.0
     */
    private Integer code;
    /**
     * 错误提示。
     *
     * @since 1.0.0
     */
    private String message;

    /**
     * 空构造方法，避免反序列化问题。
     *
     * @since 1.0.0
     */
    public ServerException() {
    }

    /**
     * 创建 ServerException 实例并初始化错误码。
     *
     * @param errorCode 错误码
     * @since 1.0.0
     */
    public ServerException(ErrorCode errorCode) {
        this.code = errorCode.getCode();
        this.message = errorCode.getMsg();
    }

    /**
     * 创建 ServerException 实例并初始化编码、消息内容。
     *
     * @param code 编码
     * @param message 消息内容
     * @since 1.0.0
     */
    public ServerException(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 读取当前对象的编码。
     *
     * @return 当前对象的编码
     * @since 1.0.0
     */
    public Integer getCode() {
        return code;
    }

    /**
     * 设置错误码。
     *
     * @param code 编码
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public ServerException setCode(Integer code) {
        this.code = code;
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String getMessage() {
        return message;
    }

    /**
     * 设置错误提示。
     *
     * @param message 消息内容
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public ServerException setMessage(String message) {
        this.message = message;
        return this;
    }

}
