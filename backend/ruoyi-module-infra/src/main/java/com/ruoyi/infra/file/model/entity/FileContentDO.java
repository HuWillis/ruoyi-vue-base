package com.ruoyi.infra.file.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.infra.file.storage.client.db.DBFileClient;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 文件内容表，映射表 {@code infra_file_content}。
 * <p>
 * 专门用于存储 {@link DBFileClient} 的文件内容
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("infra_file_content")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileContentDO extends TenantBaseDO {

    /**
     * 编号，数据库自增。
     *
     * @since 1.0.0
     */
    @TableId(value = "file_content_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long fileContentId;
    /**
     * 配置编号。
     * <p>
     * 关联 {@link FileConfigDO#getFileConfigId()}
     *
     * @since 1.0.0
     */
    private Long configId;
    /**
     * 路径，即文件名。
     *
     * @since 1.0.0
     */
    private String path;
    /**
     * 文件内容。
     *
     * @since 1.0.0
     */
    private byte[] content;

}
