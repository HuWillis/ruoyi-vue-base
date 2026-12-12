package com.ruoyi.infra.file.storage.client.local;

import com.ruoyi.infra.file.storage.client.FileClientConfig;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotEmpty;

/**
 * 本地文件客户端的配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class LocalFileClientConfig implements FileClientConfig {

    /**
     * 基础路径。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "基础路径不能为空")
    private String basePath;

    /**
     * 自定义域名。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "domain 不能为空")
    @URL(message = "domain 必须是 URL 格式")
    private String domain;

}
