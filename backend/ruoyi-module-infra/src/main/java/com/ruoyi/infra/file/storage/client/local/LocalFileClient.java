package com.ruoyi.infra.file.storage.client.local;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import com.ruoyi.infra.file.storage.client.AbstractFileClient;
import com.ruoyi.infra.file.storage.utils.FilePathUtils;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.FILE_PATH_INVALID;

/**
 * 本地文件客户端。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class LocalFileClient extends AbstractFileClient<LocalFileClientConfig> {

    /**
     * 创建 LocalFileClient 实例并初始化编号、配置项。
     *
     * @param id 编号
     * @param config 配置项
     * @since 1.0.0
     */
    public LocalFileClient(Long id, LocalFileClientConfig config) {
        super(id, config);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doInit() {
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String upload(byte[] content, String path, String type) {
        // 执行写入
        String filePath = getFilePath(path);
        FileUtil.writeBytes(content, filePath);
        // 拼接返回路径
        return super.formatFileUrl(config.getDomain(), path);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String upload(InputStream content, long size, String path, String type) {
        // 边读边写到目标文件
        String filePath = getFilePath(path);
        FileUtil.writeFromStream(content, FileUtil.file(filePath), false);
        // 拼接返回路径
        return super.formatFileUrl(config.getDomain(), path);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void delete(String path) {
        String filePath = getFilePath(path);
        FileUtil.del(filePath);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public byte[] getContent(String path) {
        String filePath = getFilePath(path);
        try {
            return FileUtil.readBytes(filePath);
        } catch (IORuntimeException ex) {
            if (ex.getMessage().startsWith("File not exist:")) {
                return null;
            }
            throw ex;
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public InputStream getStream(String path) {
        File file = new File(getFilePath(path));
        if (!file.isFile()) {
            return null;
        }
        return FileUtil.getInputStream(file);
    }

    /**
     * 获取文件在存储中的路径。
     *
     * @param path 路径
     * @return 文件在存储中的路径
     * @since 1.0.0
     */
    private String getFilePath(String path) {
        FilePathUtils.validatePath(path);
        Path basePath = Paths.get(config.getBasePath()).toAbsolutePath().normalize();
        Path filePath = basePath.resolve(path).normalize();
        if (!filePath.startsWith(basePath)) {
            throw exception(FILE_PATH_INVALID);
        }
        return filePath.toString();
    }

}
