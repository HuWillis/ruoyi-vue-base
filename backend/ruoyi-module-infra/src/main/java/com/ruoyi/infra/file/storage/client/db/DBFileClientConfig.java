package com.ruoyi.infra.file.storage.client.db;

import com.ruoyi.infra.file.storage.client.FileClientConfig;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotEmpty;

/**
 * 基于 DB 存储的文件客户端的配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class DBFileClientConfig implements FileClientConfig {

    /**
     * 自定义域名。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "domain 不能为空")
    @URL(message = "domain 必须是 URL 格式")
    private String domain;

}
