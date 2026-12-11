package com.ruoyi.infra.file.storage.enums;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.infra.file.storage.client.FileClient;
import com.ruoyi.infra.file.storage.client.FileClientConfig;
import com.ruoyi.infra.file.storage.client.db.DBFileClient;
import com.ruoyi.infra.file.storage.client.db.DBFileClientConfig;
import com.ruoyi.infra.file.storage.client.ftp.FtpFileClient;
import com.ruoyi.infra.file.storage.client.ftp.FtpFileClientConfig;
import com.ruoyi.infra.file.storage.client.local.LocalFileClient;
import com.ruoyi.infra.file.storage.client.local.LocalFileClientConfig;
import com.ruoyi.infra.file.storage.client.s3.S3FileClient;
import com.ruoyi.infra.file.storage.client.s3.S3FileClientConfig;
import com.ruoyi.infra.file.storage.client.sftp.SftpFileClient;
import com.ruoyi.infra.file.storage.client.sftp.SftpFileClientConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 文件存储器枚举
 *
 * @author 芋道源码
 */
@AllArgsConstructor
@Getter
public enum FileStorageEnum {

    DB(1, DBFileClientConfig.class, DBFileClient.class),

    LOCAL(10, LocalFileClientConfig.class, LocalFileClient.class),
    FTP(11, FtpFileClientConfig.class, FtpFileClient.class),
    SFTP(12, SftpFileClientConfig.class, SftpFileClient.class),

    S3(20, S3FileClientConfig.class, S3FileClient.class),
    ;

    /**
     * 存储器
     */
    private final Integer storage;

    /**
     * 配置类
     */
    private final Class<? extends FileClientConfig> configClass;
    /**
     * 客户端类
     */
    private final Class<? extends FileClient> clientClass;

    public static FileStorageEnum getByStorage(Integer storage) {
        return ArrayUtil.firstMatch(o -> o.getStorage().equals(storage), values());
    }

}
