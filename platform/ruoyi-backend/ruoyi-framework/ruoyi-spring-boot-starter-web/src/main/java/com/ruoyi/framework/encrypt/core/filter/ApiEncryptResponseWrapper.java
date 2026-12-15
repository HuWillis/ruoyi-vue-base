package com.ruoyi.framework.encrypt.core.filter;

import cn.hutool.crypto.asymmetric.AsymmetricEncryptor;
import cn.hutool.crypto.asymmetric.KeyType;
import cn.hutool.crypto.symmetric.SymmetricEncryptor;
import com.ruoyi.framework.encrypt.config.ApiEncryptProperties;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

/**
 * 加密响应 {@link HttpServletResponseWrapper} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class ApiEncryptResponseWrapper extends HttpServletResponseWrapper {

    /**
     * 暂存响应内容的字节缓冲区。
     *
     * @since 1.0.0
     */
    private final ByteArrayOutputStream byteArrayOutputStream;
    /**
     * 写入Servlet响应的输出流。
     *
     * @since 1.0.0
     */
    private final ServletOutputStream servletOutputStream;
    /**
     * 写入文本响应的字符输出流。
     *
     * @since 1.0.0
     */
    private final PrintWriter printWriter;

    /**
     * 创建 ApiEncryptResponseWrapper 实例并初始化响应对象。
     *
     * @param response 用于写入响应头和响应内容的 HTTP 响应
     * @since 1.0.0
     */
    public ApiEncryptResponseWrapper(HttpServletResponse response) {
        super(response);
        this.byteArrayOutputStream = new ByteArrayOutputStream();
        this.servletOutputStream = this.getOutputStream();
        this.printWriter = new PrintWriter(new OutputStreamWriter(byteArrayOutputStream));
    }

    /**
     * 按指定规则加密输入内容。
     *
     * @param properties HTTP API 加解密配置
     * @param symmetricEncryptor 对称加密器
     * @param asymmetricEncryptor 非对称加密器
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    public void encrypt(ApiEncryptProperties properties,
                        SymmetricEncryptor symmetricEncryptor,
                        AsymmetricEncryptor asymmetricEncryptor) throws IOException {
        // 1.1 清空 body
        HttpServletResponse response = (HttpServletResponse) this.getResponse();
        response.resetBuffer();
        // 1.2 获取 body
        this.flushBuffer();
        byte[] body = byteArrayOutputStream.toByteArray();

        // 2. 添加加密 header 标识
        this.addHeader(properties.getHeader(), "true");
        // 特殊：特殊：https://juejin.cn/post/6867327674675625992
        this.addHeader("Access-Control-Expose-Headers", properties.getHeader());

        // 3.1 加密 body
        String encryptedBody = symmetricEncryptor != null ? symmetricEncryptor.encryptBase64(body)
                : asymmetricEncryptor.encryptBase64(body, KeyType.PublicKey);
        // 3.2 输出加密后的 body：（设置 header 要放在 response 的 write 之前）
        response.getWriter().write(encryptedBody);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PrintWriter getWriter() {
        return printWriter;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void flushBuffer() throws IOException {
        if (servletOutputStream != null) {
            servletOutputStream.flush();
        }
        if (printWriter != null) {
            printWriter.flush();
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void reset() {
        byteArrayOutputStream.reset();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public ServletOutputStream getOutputStream() {
        return new ServletOutputStream() {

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
            public void setWriteListener(WriteListener writeListener) {
            }

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public void write(int b) {
                byteArrayOutputStream.write(b);
            }

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            @SuppressWarnings("NullableProblems")
            public void write(byte[] b) throws IOException {
                byteArrayOutputStream.write(b);
            }

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            @SuppressWarnings("NullableProblems")
            public void write(byte[] b, int off, int len) {
                byteArrayOutputStream.write(b, off, len);
            }

        };
    }

}