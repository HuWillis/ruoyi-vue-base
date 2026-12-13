package com.ruoyi.infra.file.service;

import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.common.util.validation.ValidationUtils;
import com.ruoyi.infra.file.model.vo.config.FileConfigPageReqVO;
import com.ruoyi.infra.file.model.vo.config.FileConfigSaveReqVO;
import com.ruoyi.infra.file.convert.FileConfigConvert;
import com.ruoyi.infra.file.model.entity.FileConfigDO;
import com.ruoyi.infra.file.mapper.FileConfigMapper;
import com.ruoyi.infra.file.storage.client.FileClient;
import com.ruoyi.infra.file.storage.client.FileClientConfig;
import com.ruoyi.infra.file.storage.client.FileClientFactory;
import com.ruoyi.infra.file.storage.enums.FileStorageEnum;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.util.cache.CacheUtils.buildAsyncReloadingCache;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.FILE_CONFIG_DELETE_FAIL_MASTER;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.FILE_CONFIG_NOT_EXISTS;

/**
 * 文件配置服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
@Slf4j
public class FileConfigServiceImpl implements FileConfigService {

    /**
     * 缓存主表编号。
     *
     * @since 1.0.0
     */
    private static final Long CACHE_MASTER_ID = 0L;

    /**
     * {@link FileClient} 缓存，通过它异步刷新 fileClientFactory
     *
     * @since 1.0.0
     */
    @Getter
    private final LoadingCache<Long, FileClient> clientCache = buildAsyncReloadingCache(Duration.ofSeconds(10L),
            new CacheLoader<>() {

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                public FileClient load(@NonNull Long id) {
                    FileConfigDO config = Objects.equals(CACHE_MASTER_ID, id) ?
                            fileConfigMapper.selectByMaster() : fileConfigMapper.selectById(id);
                    if (config != null) {
                        fileClientFactory.createOrUpdateFileClient(config.getId(), config.getStorage(), config.getConfig());
                    }
                    return fileClientFactory.getFileClient(null == config ? id : config.getId());
                }

            });

    /**
     * 文件客户端工厂。
     *
     * @since 1.0.0
     */
    @Resource
    private FileClientFactory fileClientFactory;

    /**
     * 文件配置数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private FileConfigMapper fileConfigMapper;

    /**
     * 校验器。
     *
     * @since 1.0.0
     */
    @Resource
    private Validator validator;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createFileConfig(FileConfigSaveReqVO createReqVO) {
        FileConfigDO fileConfig = FileConfigConvert.INSTANCE.convert(createReqVO)
                .setConfig(parseClientConfig(createReqVO.getStorage(), createReqVO.getConfig()))
                .setMaster(false); // 默认非 master
        fileConfigMapper.insert(fileConfig);
        return fileConfig.getId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateFileConfig(FileConfigSaveReqVO updateReqVO) {
        FileConfigDO config = validateFileConfigExists(updateReqVO.getId());
        FileConfigDO updateObj = FileConfigConvert.INSTANCE.convert(updateReqVO)
                .setConfig(parseClientConfig(config.getStorage(), updateReqVO.getConfig()));
        fileConfigMapper.updateById(updateObj);

        // 清空缓存
        clearCache(config.getId(), config.getMaster());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFileConfigMaster(Long id) {
        validateFileConfigExists(id);
        // 更新其它为非 master
        fileConfigMapper.updateBatch(new FileConfigDO().setMaster(false));
        fileConfigMapper.updateById(new FileConfigDO().setId(id).setMaster(true));

        // 清空缓存
        clearCache(null, true);
    }

    /**
     * 解析客户端配置。
     *
     * @param storage 存储器
     * @param config 配置项
     * @return 客户端配置
     * @since 1.0.0
     */
    private FileClientConfig parseClientConfig(Integer storage, Map<String, Object> config) {
        // 获取配置类
        Class<? extends FileClientConfig> configClass = FileStorageEnum.getByStorage(storage)
                .getConfigClass();
        FileClientConfig clientConfig = JsonUtils.parseObject2(JsonUtils.toJsonString(config), configClass);
        ValidationUtils.validate(validator, clientConfig);
        // 设置参数
        return clientConfig;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteFileConfig(Long id) {
        FileConfigDO config = validateFileConfigExists(id);
        if (Boolean.TRUE.equals(config.getMaster())) {
            throw exception(FILE_CONFIG_DELETE_FAIL_MASTER);
        }
        fileConfigMapper.deleteById(id);

        // 清空缓存
        clearCache(id, config.getMaster());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteFileConfigList(List<Long> ids) {
        // 校验是否有主配置
        List<FileConfigDO> configs = fileConfigMapper.selectByIds(ids);
        for (FileConfigDO config : configs) {
            if (Boolean.TRUE.equals(config.getMaster())) {
                throw exception(FILE_CONFIG_DELETE_FAIL_MASTER);
            }
        }

        // 批量删除
        fileConfigMapper.deleteByIds(ids);

        // 清空缓存
        ids.forEach(id -> clearCache(id, false));
    }

    /**
     * 清空指定文件配置。
     *
     * @param id 配置编号
     * @param master 是否主配置
     * @since 1.0.0
     */
    private void clearCache(Long id, Boolean master) {
        if (id != null) {
            clientCache.invalidate(id);
        }
        if (Boolean.TRUE.equals(master)) {
            clientCache.invalidate(CACHE_MASTER_ID);
        }
    }

    /**
     * 校验文件配置是否存在。
     *
     * @param id 编号
     * @return 文件配置表
     * @since 1.0.0
     */
    private FileConfigDO validateFileConfigExists(Long id) {
        FileConfigDO config = fileConfigMapper.selectById(id);
        if (config == null) {
            throw exception(FILE_CONFIG_NOT_EXISTS);
        }
        return config;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public FileConfigDO getFileConfig(Long id) {
        return fileConfigMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<FileConfigDO> getFileConfigPage(FileConfigPageReqVO pageReqVO) {
        return fileConfigMapper.selectPage(pageReqVO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String testFileConfig(Long id) throws Exception {
        validateFileConfigExists(id);
        // 上传文件
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        return getFileClient(id).upload(content, "public" + StrUtil.SLASH + IdUtil.fastSimpleUUID() + ".jpg", "image/jpeg");
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public FileClient getFileClient(Long id) {
        return clientCache.getUnchecked(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public FileClient getMasterFileClient() {
        return clientCache.getUnchecked(CACHE_MASTER_ID);
    }

}
