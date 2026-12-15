package com.ruoyi.infra.file.storage.client;

import com.ruoyi.infra.file.storage.enums.FileStorageEnum;

/**
 * 按存储配置创建和获取文件客户端。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface FileClientFactory {

    /**
     * 获取文件客户端。
     *
     * @param configId 配置编号
     * @return 文件客户端
     * @since 1.0.0
     */
    FileClient getFileClient(Long configId);

    /**
     * 创建文件客户端。
     *
     * @param <Config> Config 对应的类型参数
     * @param configId 配置编号
     * @param storage 存储器的枚举 {@link FileStorageEnum}
     * @param config 文件配置
     * @since 1.0.0
     */
    <Config extends FileClientConfig> void createOrUpdateFileClient(Long configId, Integer storage, Config config);

}
