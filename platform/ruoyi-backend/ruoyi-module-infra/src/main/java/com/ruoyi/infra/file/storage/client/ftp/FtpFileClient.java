package com.ruoyi.infra.file.storage.client.ftp;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.ftp.Ftp;
import cn.hutool.extra.ftp.FtpConfig;
import cn.hutool.extra.ftp.FtpException;
import cn.hutool.extra.ftp.FtpMode;
import com.ruoyi.infra.file.storage.client.AbstractFileClient;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * FTP 文件客户端。小文件复用一条控制连接，流式传输独占连接直到流关闭。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class FtpFileClient extends AbstractFileClient<FtpFileClientConfig> {

    /**
     * 连接超时时间，单位：毫秒。
     *
     * @since 1.0.0
     */
    private static final Long CONNECTION_TIMEOUT = 3000L;
    /**
     * 读写超时时间，单位：毫秒。
     *
     * @since 1.0.0
     */
    private static final Long SO_TIMEOUT = 10000L;

    /**
     * FTP客户端配置。
     *
     * @since 1.0.0
     */
    private FtpConfig ftpConfig;
    /**
     * 共享连接的当前目录会随命令改变。上传、下载和删除必须锁住整个操作，防止并发请求操作到另一个目录的同名文件。
     *
     * @since 1.0.0
     */
    private Ftp ftp;

    /**
     * 保存 FTP 存储配置，初始化客户端时才建立连接。
     *
     * @param id 文件存储配置编号
     * @param config 服务地址、连接模式和根目录
     * @since 1.0.0
     */
    public FtpFileClient(Long id, FtpFileClientConfig config) {
        super(id, config);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doInit() {
        ftpConfig = new FtpConfig(config.getHost(), config.getPort(), config.getUsername(), config.getPassword(),
                CharsetUtil.CHARSET_UTF_8, null, null);
        ftpConfig.setConnectionTimeout(CONNECTION_TIMEOUT);
        ftpConfig.setSoTimeout(SO_TIMEOUT);
        this.ftp = createFtp();
    }

    /**
     * 创建 Ftp 连接；文件流读写期间会占用数据连接，使用独立连接，不阻塞共享连接上的其它操作。
     *
     * @return Ftp 连接
     * @since 1.0.0
     */
    Ftp createFtp() {
        return new Ftp(ftpConfig, FtpMode.valueOf(config.getMode()));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public synchronized String upload(byte[] content, String path, String type) {
        String filePath = getFilePath(path);
        String fileName = FileUtil.getName(filePath);
        String dir = StrUtil.removeSuffix(filePath, fileName);
        ftp.reconnectIfTimeout();
        boolean success = ftp.upload(dir, fileName, new ByteArrayInputStream(content));
        if (!success) {
            throw new FtpException(StrUtil.format("上传文件到目标目录 ({}) 失败", filePath));
        }
        return super.formatFileUrl(config.getDomain(), path);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String upload(InputStream content, long size, String path, String type) throws IOException {
        // 执行写入：使用独立连接边读边写，完成后释放连接
        String filePath = getFilePath(path);
        String fileName = FileUtil.getName(filePath);
        String dir = StrUtil.removeSuffix(filePath, fileName);
        try (Ftp streamFtp = createFtp()) {
            boolean success = streamFtp.upload(dir, fileName, content);
            if (!success) {
                throw new FtpException(StrUtil.format("上传文件到目标目录 ({}) 失败", filePath));
            }
        }
        return super.formatFileUrl(config.getDomain(), path);
    }

    /**
     * {@inheritDoc}
     *
     * @throws FtpException 目标目录不可用或服务端未确认删除
     * @since 1.0.0
     */
    @Override
    public synchronized void delete(String path) {
        String filePath = getFilePath(path);
        ftp.reconnectIfTimeout();
        // 服务端可用否定应答拒删而不抛出异常。向上抛错才能回滚最后一条文件引用。
        if (!ftp.delFile(filePath)) {
            throw new FtpException("FTP 服务端未确认删除文件");
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public synchronized byte[] getContent(String path) {
        String filePath = getFilePath(path);
        String fileName = FileUtil.getName(filePath);
        String dir = StrUtil.removeSuffix(filePath, fileName);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ftp.reconnectIfTimeout();
        ftp.download(dir, fileName, out);
        return out.toByteArray();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public InputStream getStream(String path) throws IOException {
        String filePath = getFilePath(path);
        String fileName = FileUtil.getName(filePath);
        String dir = StrUtil.removeSuffix(filePath, fileName);
        // 读取流期间会占用数据连接，使用独立连接；关闭流时结束传输并释放连接
        Ftp streamFtp = createFtp();
        try {
            FTPClient client = streamFtp.getClient();
            if (!streamFtp.cd(dir)) {
                // 目录不存在（550）按文件不存在返回 null，由调用方按 404 处理；其它失败仍抛出
                if (client.getReplyCode() == FTPReply.FILE_UNAVAILABLE) {
                    IoUtil.close(streamFtp);
                    return null;
                }
                throw new FtpException(StrUtil.format("切换到目录 ({}) 失败：{}", dir, client.getReplyString()));
            }
            client.setFileType(FTPClient.BINARY_FILE_TYPE);
            InputStream input = client.retrieveFileStream(fileName);
            if (input == null) {
                // 文件不存在或不可用（550）返回 null；连接、传输等其它失败仍抛出
                if (client.getReplyCode() == FTPReply.FILE_UNAVAILABLE) {
                    IoUtil.close(streamFtp);
                    return null;
                }
                throw new FtpException(StrUtil.format("读取文件 ({}) 失败：{}", filePath, client.getReplyString()));
            }
            return new FilterInputStream(input) {

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                public void close() throws IOException {
                    try {
                        super.close();
                        client.completePendingCommand();
                    } finally {
                        IoUtil.close(streamFtp);
                    }
                }

            };
        } catch (IOException | RuntimeException ex) {
            IoUtil.close(streamFtp);
            throw ex;
        }
    }

    /**
     * 获取文件在存储中的路径。
     *
     * @param path 路径
     * @return 文件在存储中的路径
     * @since 1.0.0
     */
    private String getFilePath(String path) {
        return config.getBasePath() + StrUtil.SLASH + path;
    }

}
