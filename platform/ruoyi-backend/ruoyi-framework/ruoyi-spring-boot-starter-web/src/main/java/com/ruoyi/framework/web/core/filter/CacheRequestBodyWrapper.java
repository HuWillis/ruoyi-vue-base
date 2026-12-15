package com.ruoyi.framework.web.core.filter;

import com.ruoyi.framework.web.core.util.ServletUtils;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;

/**
 * Request Body 缓存 Wrapper。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CacheRequestBodyWrapper extends HttpServletRequestWrapper {

    /**
     * 缓存的内容。
     *
     * @since 1.0.0
     */
    private final byte[] body;

    /**
     * 创建 CacheRequestBodyWrapper 实例并初始化请求对象。
     *
     * @param request 当前 HTTP 请求
     * @since 1.0.0
     */
    public CacheRequestBodyWrapper(HttpServletRequest request) {
        super(request);
        body = ServletUtils.getBodyBytes(request);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public BufferedReader getReader() {
        return new BufferedReader(new InputStreamReader(this.getInputStream()));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public int getContentLength() {
        return body.length;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public long getContentLengthLong() {
        return body.length;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public ServletInputStream getInputStream() {
        final ByteArrayInputStream inputStream = new ByteArrayInputStream(body);
        // 返回 ServletInputStream
        return new ServletInputStream() {

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public int read() {
                return inputStream.read();
            }

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public boolean isFinished() {
                return false;
            }

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public boolean isReady() {
                return false;
            }

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public void setReadListener(ReadListener readListener) {}

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public int available() {
                return body.length;
            }

        };
    }

}
