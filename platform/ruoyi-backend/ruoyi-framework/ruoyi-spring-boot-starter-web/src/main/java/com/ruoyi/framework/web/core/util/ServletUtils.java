package com.ruoyi.framework.web.core.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import com.ruoyi.common.util.http.HttpUtils;
import com.ruoyi.common.util.json.JsonUtils;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.util.Map;

/**
 * 客户端工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class ServletUtils {

    /**
     * 返回 JSON 字符串。
     *
     * @param response 响应
     * @param object 对象，会序列化成 JSON 字符串
     * @since 1.0.0
     */
    @SuppressWarnings("deprecation") // 必须使用 APPLICATION_JSON_UTF8_VALUE，否则会乱码
    public static void writeJSON(HttpServletResponse response, Object object) {
        String content = JsonUtils.toJsonString(object);
        JakartaServletUtil.write(response, content, MediaType.APPLICATION_JSON_UTF8_VALUE);
    }

    /**
     * 读取客户端发送的 User-Agent 请求头。
     *
     * @param request 请求
     * @return ua
     * @since 1.0.0
     */
    public static String getUserAgent(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        return ua != null ? ua : "";
    }

    /**
     * 获取指定名称的 Cookie。
     *
     * @param request 请求
     * @param name Cookie 名称
     * @return Cookie，不存在时返回 null
     * @since 1.0.0
     */
    public static Cookie getCookie(HttpServletRequest request, String name) {
        return JakartaServletUtil.getCookie(request, name);
    }

    /**
     * 写入 Cookie。
     *
     * @param response 响应
     * @param cookie 请求携带的Cookie
     * @since 1.0.0
     */
    public static void addCookie(HttpServletResponse response, Cookie cookie) {
        JakartaServletUtil.addCookie(response, cookie);
    }

    /**
     * 获取请求。
     *
     * @return HttpServletRequest
     * @since 1.0.0
     */
    public static HttpServletRequest getRequest() {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes)) {
            return null;
        }
        return ((ServletRequestAttributes) requestAttributes).getRequest();
    }

    /**
     * 读取客户端发送的 User-Agent 请求头。
     *
     * @return 客户端发送的 User-Agent 请求头，未匹配时为 null
     * @since 1.0.0
     */
    public static String getUserAgent() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        return getUserAgent(request);
    }

    /**
     * 解析客户端 IP 地址。
     *
     * @return 客户端 IP 地址，未匹配时为 null
     * @since 1.0.0
     */
    public static String getClientIP() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return null;
        }
        return JakartaServletUtil.getClientIP(request);
    }

    /**
     * 判断是否为JSON请求。
     *
     * @param request 请求对象
     * @return 符合“JSON请求”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isJsonRequest(ServletRequest request) {
        return StrUtil.startWithIgnoreCase(request.getContentType(), MediaType.APPLICATION_JSON_VALUE);
    }

    /**
     * 获取请求体。
     *
     * @param request 当前 HTTP 请求
     * @return 请求体，未匹配时为 null
     * @since 1.0.0
     */
    public static String getBody(HttpServletRequest request) {
        // 只有在 json 请求在读取，因为只有 CacheRequestBodyFilter 才会进行缓存，支持重复读取
        if (isJsonRequest(request)) {
            return JakartaServletUtil.getBody(request);
        }
        return null;
    }

    /**
     * 获取正文字节数组。
     *
     * @param request 当前 HTTP 请求
     * @return 正文字节数组，未匹配时为 null
     * @since 1.0.0
     */
    public static byte[] getBodyBytes(HttpServletRequest request) {
        // 只有在 json 请求在读取，因为只有 CacheRequestBodyFilter 才会进行缓存，支持重复读取
        if (isJsonRequest(request)) {
            return JakartaServletUtil.getBodyBytes(request);
        }
        return null;
    }

    /**
     * 解析客户端 IP 地址。
     *
     * @param request 当前 HTTP 请求
     * @return 客户端 IP 地址
     * @since 1.0.0
     */
    public static String getClientIP(HttpServletRequest request) {
        return JakartaServletUtil.getClientIP(request);
    }

    /**
     * 获取参数映射表。
     *
     * @param request 当前 HTTP 请求
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static Map<String, String> getParamMap(HttpServletRequest request) {
        return JakartaServletUtil.getParamMap(request);
    }

    /**
     * 获取请求头映射表。
     *
     * @param request 当前 HTTP 请求
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static Map<String, String> getHeaderMap(HttpServletRequest request) {
        return JakartaServletUtil.getHeaderMap(request);
    }

    /**
     * 将附件写入HTTP响应。
     *
     * @param response 用于写入响应头和响应内容的 HTTP 响应
     * @param filename 文件名
     * @param content 内容
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    public static void writeAttachment(HttpServletResponse response, String filename, byte[] content)
            throws IOException {
        response.getOutputStream().write(content);
        response.addHeader("Content-Disposition", "attachment;filename=" + HttpUtils.encodeUtf8(filename));
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
    }

}
