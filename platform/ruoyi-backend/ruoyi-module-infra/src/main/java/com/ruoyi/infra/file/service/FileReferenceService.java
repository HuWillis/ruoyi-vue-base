package com.ruoyi.infra.file.service;

import cn.hutool.core.lang.Assert;
import com.ruoyi.infra.file.mapper.FileMapper;
import com.ruoyi.infra.file.model.entity.FileDO;
import com.ruoyi.infra.file.storage.client.FileClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.FILE_NOT_EXISTS;

/**
 * 管理同一存储对象的历史引用，只有最后一个删除者需要调用存储客户端。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
class FileReferenceService {

    /** 当前租户的文件元数据。 */
    private final FileMapper fileMapper;
    /** 使用文件登记时的存储配置访问对象。 */
    private final FileConfigService fileConfigService;

    /**
     * 在同一事务内串行删除同路径的引用。存储失败时保留最后一条记录供重试。
     *
     * @param file 已由文件服务校验租户目录的持久化记录
     * @throws Exception 底层存储删除失败
     * @since 1.0.0
     */
    @Transactional(rollbackFor = Exception.class)
    public void remove(FileDO file) throws Exception {
        Long id = file.getFileId();
        List<FileDO> references = fileMapper.selectObjectReferencesForUpdate(file.getConfigId(), file.getPath());
        if (references.stream().noneMatch(row -> id.equals(row.getFileId()))
                || fileMapper.deleteById(id) == 0) {
            throw exception(FILE_NOT_EXISTS);
        }
        if (references.size() == 1) {
            FileClient client = fileConfigService.getFileClient(file.getConfigId());
            Assert.notNull(client, "客户端({}) 不能为空", file.getConfigId());
            client.delete(file.getPath());
        }
    }

}
