package com.ruoyi.infra.file.storage.client;

import com.ruoyi.infra.file.storage.client.db.DBFileClientConfig;
import com.ruoyi.infra.file.storage.client.ftp.FtpFileClientConfig;
import com.ruoyi.infra.file.storage.client.local.LocalFileClientConfig;
import com.ruoyi.infra.file.storage.client.sftp.SftpFileClientConfig;
import com.ruoyi.infra.file.storage.client.s3.S3FileClientConfig;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * 文件存储客户端的配置契约。各存储实现通过子类型定义配置项。
 * 为兼容库中的完整类名，只解析显式注册的类型，避免按外部输入加载任意类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "@class")
@JsonSubTypes({
        @JsonSubTypes.Type(value = DBFileClientConfig.class, name = "com.ruoyi.infra.file.storage.client.db.DBFileClientConfig"),
        @JsonSubTypes.Type(value = FtpFileClientConfig.class, name = "com.ruoyi.infra.file.storage.client.ftp.FtpFileClientConfig"),
        @JsonSubTypes.Type(value = LocalFileClientConfig.class, name = "com.ruoyi.infra.file.storage.client.local.LocalFileClientConfig"),
        @JsonSubTypes.Type(value = SftpFileClientConfig.class, name = "com.ruoyi.infra.file.storage.client.sftp.SftpFileClientConfig"),
        @JsonSubTypes.Type(value = S3FileClientConfig.class, name = "com.ruoyi.infra.file.storage.client.s3.S3FileClientConfig")
})
public interface FileClientConfig {
}
