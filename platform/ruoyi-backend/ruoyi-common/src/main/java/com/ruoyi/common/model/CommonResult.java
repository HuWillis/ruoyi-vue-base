package com.ruoyi.common.model;

import cn.hutool.core.lang.Assert;
import com.ruoyi.common.exception.ErrorCode;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.common.exception.util.ServiceExceptionUtil;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.util.Objects;

/**
 * 统一的接口响应，使用业务状态码区分成功结果和失败原因。
 *
 * @param <T> 数据泛型
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class CommonResult<T> implements Serializable {

    /**
     * 错误码。
     *
     * @see ErrorCode#getCode()
     * @since 1.0.0
     */
    private Integer code;
    /**
     * 错误提示，用户可阅读。
     *
     * @see ErrorCode#getMsg() ()
     * @since 1.0.0
     */
    private String msg;
    /**
     * 返回数据。
     *
     * @since 1.0.0
     */
    private T data;

    /**
     * 将传入的 result 对象，转换成另外一个泛型结果的对象。
     * <p>
     * 因为 A 方法返回的 CommonResult 对象，不满足调用其的 B 方法的返回，所以需要进行转换。
     *
     * @param <T> 返回的泛型
     * @param result 传入的 result 对象
     * @return 新的 CommonResult 对象
     * @since 1.0.0
     */
    public static <T> CommonResult<T> error(CommonResult<?> result) {
        return error(result.getCode(), result.getMsg());
    }

    /**
     * 根据错误信息构造失败响应。
     *
     * @param <T> 数据类型
     * @param code 编码
     * @param message 消息内容
     * @return 封装处理结果的统一响应
     * @since 1.0.0
     */
    public static <T> CommonResult<T> error(Integer code, String message) {
        Assert.notEquals(GlobalErrorCodeConstants.SUCCESS.getCode(), code, "code 必须是错误的！");
        CommonResult<T> result = new CommonResult<>();
        result.code = code;
        result.msg = message;
        return result;
    }

    /**
     * 根据错误信息构造失败响应。
     *
     * @param <T> 数据类型
     * @param errorCode 错误码
     * @param params 参数集合
     * @return 封装处理结果的统一响应
     * @since 1.0.0
     */
    public static <T> CommonResult<T> error(ErrorCode errorCode, Object... params) {
        Assert.notEquals(GlobalErrorCodeConstants.SUCCESS.getCode(), errorCode.getCode(), "code 必须是错误的！");
        CommonResult<T> result = new CommonResult<>();
        result.code = errorCode.getCode();
        result.msg = ServiceExceptionUtil.doFormat(errorCode.getCode(), errorCode.getMsg(), params);
        return result;
    }

    /**
     * 根据错误信息构造失败响应。
     *
     * @param <T> 数据类型
     * @param errorCode 错误码
     * @return 封装处理结果的统一响应
     * @since 1.0.0
     */
    public static <T> CommonResult<T> error(ErrorCode errorCode) {
        return error(errorCode.getCode(), errorCode.getMsg());
    }

    /**
     * 封装成功响应。
     *
     * @param <T> 数据类型
     * @param data 数据
     * @return 封装处理结果的统一响应
     * @since 1.0.0
     */
    public static <T> CommonResult<T> success(T data) {
        CommonResult<T> result = new CommonResult<>();
        result.code = GlobalErrorCodeConstants.SUCCESS.getCode();
        result.data = data;
        result.msg = "";
        return result;
    }

    /**
     * 判断响应状态是否成功。
     *
     * @param code 编码
     * @return 响应状态成功时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isSuccess(Integer code) {
        return Objects.equals(code, GlobalErrorCodeConstants.SUCCESS.getCode());
    }

    /**
     * 判断响应状态是否成功。
     *
     * @return 响应状态成功时为 true，否则为 false
     * @since 1.0.0
     */
    @JsonIgnore // 避免 jackson 序列化
    public boolean isSuccess() {
        return isSuccess(code);
    }

    /**
     * 判断响应状态是否失败。
     *
     * @return 响应状态失败时为 true，否则为 false
     * @since 1.0.0
     */
    @JsonIgnore // 避免 jackson 序列化
    public boolean isError() {
        return !isSuccess();
    }

    // ========= 和 Exception 异常体系集成 =========

    /**
     * 判断是否有异常。如果有，则抛出 {@link ServiceException} 异常。
     *
     * @throws ServiceException 底层操作失败时抛出
     * @since 1.0.0
     */
    public void checkError() throws ServiceException {
        if (isSuccess()) {
            return;
        }
        // 业务异常
        throw new ServiceException(code, msg);
    }

    /**
     * 判断是否有异常。如果有，则抛出 {@link ServiceException} 异常。
     * <p>
     * 如果没有，则返回 {@link #data} 数据
     *
     * @return 通过状态码校验的响应数据
     * @since 1.0.0
     */
    @JsonIgnore // 避免 jackson 序列化
    public T getCheckedData() {
        checkError();
        return data;
    }

    /**
     * 根据错误信息构造失败响应。
     *
     * @param <T> 数据类型
     * @param serviceException 业务逻辑异常 Exception
     * @return 封装处理结果的统一响应
     * @since 1.0.0
     */
    public static <T> CommonResult<T> error(ServiceException serviceException) {
        return error(serviceException.getCode(), serviceException.getMessage());
    }

}
