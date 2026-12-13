package com.ruoyi.common.exception.enums;

import com.ruoyi.common.exception.ErrorCode;

/**
 * 全局错误码枚举。
 * <p>
 * 0-999 系统异常编码保留
 * <p>
 * 一般情况下，使用 HTTP 响应状态码 <a href="https://developer.mozilla.org/zh-CN/docs/Web/HTTP/Status">MDN 状态码参考</a>
 * 系统异常沿用 HTTP 状态码的语义，业务异常使用模块错误码。
 * 比较特殊的是，因为之前一直使用 0 作为成功，就不使用 200 啦。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface GlobalErrorCodeConstants {

    /**
     * 错误码，表示成功。
     *
     * @since 1.0.0
     */
    ErrorCode SUCCESS = new ErrorCode(0, "成功");

    // ========== 客户端错误段 ==========

    /**
     * 错误码，表示请求参数不正确。
     *
     * @since 1.0.0
     */
    ErrorCode BAD_REQUEST = new ErrorCode(400, "请求参数不正确");
    /**
     * 错误码，表示账号未登录。
     *
     * @since 1.0.0
     */
    ErrorCode UNAUTHORIZED = new ErrorCode(401, "账号未登录");
    /**
     * 错误码，表示没有该操作权限。
     *
     * @since 1.0.0
     */
    ErrorCode FORBIDDEN = new ErrorCode(403, "没有该操作权限");
    /**
     * 错误码，表示请求未找到。
     *
     * @since 1.0.0
     */
    ErrorCode NOT_FOUND = new ErrorCode(404, "请求未找到");
    /**
     * 错误码，表示请求方法不正确。
     *
     * @since 1.0.0
     */
    ErrorCode METHOD_NOT_ALLOWED = new ErrorCode(405, "请求方法不正确");
    /**
     * 并发请求，不允许。
     *
     * @since 1.0.0
     */
    ErrorCode LOCKED = new ErrorCode(423, "请求失败，请稍后重试");
    /**
     * 错误码，表示请求过于频繁，请稍后重试。
     *
     * @since 1.0.0
     */
    ErrorCode TOO_MANY_REQUESTS = new ErrorCode(429, "请求过于频繁，请稍后重试");

    // ========== 服务端错误段 ==========

    /**
     * 错误码，表示系统异常。
     *
     * @since 1.0.0
     */
    ErrorCode INTERNAL_SERVER_ERROR = new ErrorCode(500, "系统异常");
    /**
     * 错误码，表示功能未实现/未开启。
     *
     * @since 1.0.0
     */
    ErrorCode NOT_IMPLEMENTED = new ErrorCode(501, "功能未实现/未开启");
    /**
     * 错误码，表示错误的配置项。
     *
     * @since 1.0.0
     */
    ErrorCode ERROR_CONFIGURATION = new ErrorCode(502, "错误的配置项");

    // ========== 自定义错误段 ==========
    /**
     * 重复请求。
     *
     * @since 1.0.0
     */
    ErrorCode REPEATED_REQUESTS = new ErrorCode(900, "重复请求，请稍后重试");
    /**
     * 错误码，表示演示模式，禁止写操作。
     *
     * @since 1.0.0
     */
    ErrorCode DEMO_DENY = new ErrorCode(901, "演示模式，禁止写操作");

    /**
     * 错误码，表示未知错误。
     *
     * @since 1.0.0
     */
    ErrorCode UNKNOWN = new ErrorCode(999, "未知错误");

}
