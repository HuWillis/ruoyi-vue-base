package com.ruoyi.infra.file.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.infra.file.storage.client.FileClientConfig;
import com.ruoyi.infra.file.storage.client.db.DBFileClientConfig;
import com.ruoyi.infra.file.storage.client.ftp.FtpFileClientConfig;
import com.ruoyi.infra.file.storage.client.local.LocalFileClientConfig;
import com.ruoyi.infra.file.storage.client.s3.S3FileClientConfig;
import com.ruoyi.infra.file.storage.client.sftp.SftpFileClientConfig;
import com.ruoyi.infra.file.storage.enums.FileStorageEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * 文件配置表，映射表 {@code infra_file_config}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "infra_file_config", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileConfigDO extends TenantBaseDO {

    /**
     * 配置编号，数据库自增。
     *
     * @since 1.0.0
     */
    @TableId(value = "file_config_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long fileConfigId;
    /**
     * 配置名。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 存储器。
     * <p>
     * 枚举 {@link FileStorageEnum}
     *
     * @since 1.0.0
     */
    private Integer storage;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;
    /**
     * 是否为主配置。
     * <p>
     * 由于我们可以配置多个文件配置，默认情况下，使用主配置进行文件的上传
     *
     * @since 1.0.0
     */
    private Boolean master;

    /**
     * 支付渠道配置。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = FileClientConfigTypeHandler.class)
    private FileClientConfig config;

    /**
     * 文件客户端配置类型处理器。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    public static class FileClientConfigTypeHandler extends AbstractJsonTypeHandler<Object> {

        /**
         * 创建 FileClientConfigTypeHandler 实例并初始化类型。
         *
         * @param type 类型
         * @since 1.0.0
         */
        public FileClientConfigTypeHandler(Class<?> type) {
            super(type);
        }

        /**
         * 创建 FileClientConfigTypeHandler 实例并初始化类型、字段。
         *
         * @param type 类型
         * @param field 字段
         * @since 1.0.0
         */
        public FileClientConfigTypeHandler(Class<?> type, Field field) {
            super(type, field);
        }

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        public Object parse(String json) {
            FileClientConfig config = JsonUtils.parseObjectQuietly(json, new TypeReference<FileClientConfig>() {});
            if (config != null) {
                return config;
            }

            // 兼容老版本的包路径
            Map<String, Object> values = JsonUtils.parseObjectQuietly(json, new TypeReference<Map<String, Object>>() {});
            Object type = values != null ? values.get("@class") : null;
            if (!(type instanceof String)) {
                throw new IllegalArgumentException("缺少 FileClientConfig 类型");
            }
            String className = StrUtil.subAfter((String) type, ".", true);
            if (StrUtil.isEmpty(className)) {
                throw new IllegalArgumentException("缺少 FileClientConfig 类型");
            }
            switch (className) {
                case "DBFileClientConfig":
                    return JsonUtils.parseObject2(json, DBFileClientConfig.class);
                case "FtpFileClientConfig":
                    return JsonUtils.parseObject2(json, FtpFileClientConfig.class);
                case "LocalFileClientConfig":
                    return JsonUtils.parseObject2(json, LocalFileClientConfig.class);
                case "SftpFileClientConfig":
                    return JsonUtils.parseObject2(json, SftpFileClientConfig.class);
                case "S3FileClientConfig":
                    return JsonUtils.parseObject2(json, S3FileClientConfig.class);
                default:
                    throw new IllegalArgumentException("未知的 FileClientConfig 类型");
            }
        }

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        public String toJson(Object obj) {
            return JsonUtils.toJsonString(obj);
        }

    }

}
