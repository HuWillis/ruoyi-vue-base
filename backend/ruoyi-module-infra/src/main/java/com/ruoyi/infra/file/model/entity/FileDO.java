package com.ruoyi.infra.file.model.entity;

import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.baomidou.mybatisplus.annotation.KeySequence;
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
@KeySequence("infra_file_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TenantIgnore
public class FileDO extends BaseDO {

    /**
     * 编号，数据库自增。
     *
     * @since 1.0.0
     */
    private Long id;
    /**
     * 配置编号。
     * <p>
     * 关联 {@link FileConfigDO#getId()}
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
