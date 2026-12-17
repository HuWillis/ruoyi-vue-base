package com.ruoyi.infra.file.storage.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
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
 * 文件存储器枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
@DictEnum(type = "infra_file_storage", name = "文件存储器",
        code = "storage")
public enum FileStorageEnum {

    /**
     * 数据库。
     *
     * @since 1.0.0
     */
    @DictItem(label = "数据库", color = "default", sort = 1)
    DB(1, DBFileClientConfig.class, DBFileClient.class),

    /**
     * 本地。
     *
     * @since 1.0.0
     */
    @DictItem(label = "本地磁盘", color = "default", sort = 10)
    LOCAL(10, LocalFileClientConfig.class, LocalFileClient.class),
    /**
     * 通过FTP读写远程文件。
     *
     * @since 1.0.0
     */
    @DictItem(label = "FTP 服务器", color = "default", sort = 11)
    FTP(11, FtpFileClientConfig.class, FtpFileClient.class),
    /**
     * 通过SFTP读写远程文件。
     *
     * @since 1.0.0
     */
    @DictItem(label = "SFTP 服务器", color = "default", sort = 12)
    SFTP(12, SftpFileClientConfig.class, SftpFileClient.class),

    /**
     * 兼容S3协议的对象存储。
     *
     * @since 1.0.0
     */
    @DictItem(label = "S3 对象存储", color = "default", sort = 20)
    S3(20, S3FileClientConfig.class, S3FileClient.class),
    ;

    /**
     * 存储器。
     *
     * @since 1.0.0
     */
    private final Integer storage;

    /**
     * 配置类。
     *
     * @since 1.0.0
     */
    private final Class<? extends FileClientConfig> configClass;
    /**
     * 客户端类。
     *
     * @since 1.0.0
     */
    private final Class<? extends FileClient> clientClass;

    /**
     * 根据存储类型查找对应的配置。
     *
     * @param storage 存储器
     * @return 与存储类型匹配的配置
     * @since 1.0.0
     */
    public static FileStorageEnum getByStorage(Integer storage) {
        return ArrayUtil.firstMatch(o -> o.getStorage().equals(storage), values());
    }

}
