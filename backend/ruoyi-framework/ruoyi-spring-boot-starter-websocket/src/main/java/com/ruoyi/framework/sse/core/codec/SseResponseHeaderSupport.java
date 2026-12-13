package com.ruoyi.framework.sse.core.codec;

import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

/**
 * SSE 响应头，避免代理（例如 Nginx）缓冲或压缩事件流。
 * <p>
 * 1. Content-Type: text/event-stream;charset=UTF-8
 * 2. Cache-Control: no-cache, no-transform
 * 3. X-Accel-Buffering: no
 * 4. Connection: keep-alive，仅 HTTP/1.x 设置，HTTP/2 禁止设置
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class SseResponseHeaderSupport {

    /**
     * 文本事件流UTF8。
     *
     * @since 1.0.0
     */
    public static final MediaType TEXT_EVENT_STREAM_UTF8 = new MediaType(MediaType.TEXT_EVENT_STREAM, StandardCharsets.UTF_8);

    /**
     * 控制反向代理响应缓冲的请求头名称。
     *
     * @since 1.0.0
     */
    private static final String HEADER_X_ACCEL_BUFFERING = "X-Accel-Buffering";

    /**
     * 构建 SSE 响应头。
     *
     * @param request 请求
     * @return 响应头
     * @since 1.0.0
     */
    public static HttpHeaders buildHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(TEXT_EVENT_STREAM_UTF8);
        headers.setCacheControl("no-cache, no-transform");
        headers.set(HEADER_X_ACCEL_BUFFERING, "no");
        if (StrUtil.startWithIgnoreCase(request.getProtocol(), "HTTP/1")) {
            headers.setConnection("keep-alive");
        }
        return headers;
    }

}
