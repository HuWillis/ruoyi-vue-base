package com.ruoyi.infra.file.storage.client.db;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.ruoyi.infra.file.model.entity.FileContentDO;
import com.ruoyi.infra.file.mapper.FileContentMapper;
import com.ruoyi.infra.file.storage.client.AbstractFileClient;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;

/**
 * 基于 DB 存储的文件客户端的配置类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class DBFileClient extends AbstractFileClient<DBFileClientConfig> {

    /**
     * 文件内容数据访问接口。
     *
     * @since 1.0.0
     */
    private FileContentMapper fileContentMapper;

    /**
     * 创建 DBFileClient 实例并初始化编号、配置项。
     *
     * @param id 编号
     * @param config 配置项
     * @since 1.0.0
     */
    public DBFileClient(Long id, DBFileClientConfig config) {
        super(id, config);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    protected void doInit() {
        fileContentMapper = SpringUtil.getBean(FileContentMapper.class);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String upload(byte[] content, String path, String type) {
        FileContentDO contentDO = new FileContentDO().setConfigId(getId())
                .setPath(path).setContent(content);
        fileContentMapper.insert(contentDO);
        // 拼接返回路径
        return super.formatFileUrl(config.getDomain(), path);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String upload(InputStream content, long size, String path, String type) {
        // 数据库按字节数组保存文件内容，需要整体读入内存，不具备流式大文件优势
        return upload(IoUtil.readBytes(content, false), path, type);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void delete(String path) {
        fileContentMapper.deleteByConfigIdAndPath(getId(), path);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public byte[] getContent(String path) {
        List<FileContentDO> list = fileContentMapper.selectListByConfigIdAndPath(getId(), path);
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        // 排序后，拿 id 最大的，即最后上传的
        list.sort(Comparator.comparing(FileContentDO::getFileContentId));
        return CollUtil.getLast(list).getContent();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public InputStream getStream(String path) {
        // 数据库存储没有真实文件流，读取字节数组后适配为文件流
        byte[] content = getContent(path);
        return content == null ? null : new ByteArrayInputStream(content);
    }

}
