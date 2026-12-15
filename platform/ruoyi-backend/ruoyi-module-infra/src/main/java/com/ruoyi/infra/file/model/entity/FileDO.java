package com.ruoyi.infra.file.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 文件表，映射表 {@code infra_file}。
 * <p>
 * 每次文件上传，都会记录一条记录到该表中
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName("infra_file")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileDO extends TenantBaseDO {

    /**
     * 编号，数据库自增。
     *
     * @since 1.0.0
     */
    @TableId(value = "file_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long fileId;
    /**
     * 配置编号。
     * <p>
     * 关联 {@link FileConfigDO#getFileConfigId()}
     *
     * @since 1.0.0
     */
    private Long configId;
    /**
     * 原文件名。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 路径，即文件名。
     *
     * @since 1.0.0
     */
    private String path;
    /**
     * 访问地址。
     *
     * @since 1.0.0
     */
    private String url;
    /**
     * 文件的 MIME 类型，例如 "application/octet-stream"。
     *
     * @since 1.0.0
     */
    private String type;
    /**
     * 文件大小。
     *
     * @since 1.0.0
     */
    private Long size;

}
