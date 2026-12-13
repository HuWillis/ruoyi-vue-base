package com.ruoyi.infra.file.model.entity;

import com.ruoyi.framework.mybatis.core.dataobject.BaseDO;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.infra.file.storage.client.db.DBFileClient;
import com.baomidou.mybatisplus.annotation.KeySequence;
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
@KeySequence("infra_file_content_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TenantIgnore
public class FileContentDO extends BaseDO {

    /**
     * 编号，数据库自增。
     *
     * @since 1.0.0
     */
    @TableId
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
