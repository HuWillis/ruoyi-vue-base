package com.ruoyi.infra.file.service;

import com.ruoyi.infra.file.mapper.FileMapper;
import com.ruoyi.infra.file.model.entity.FileDO;
import com.ruoyi.common.util.http.HttpUtils;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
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
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.invalidParamException;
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
     * 仅缓存完成归属校验的物理配置，主配置必须按当前租户重新解析。
     *
     * @since 1.0.0
     */
    @Getter
    private final Cache<Long, FileClient> clientCache = CacheBuilder.newBuilder()
            .expireAfterWrite(Duration.ofSeconds(10L)).build();

    /**
     * 文件客户端工厂。
     *
     * @since 1.0.0
     */
    @Resource
    private FileClientFactory fileClientFactory;

    /**
     * 登记测试文件，供下载鉴权和后续删除使用。
     *
     * @since 1.0.0
     */
    @Resource
    private FileMapper fileMapper;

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
        fileConfigMapper.insert(fileConfig.setFileConfigId(null));
        return fileConfig.getFileConfigId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateFileConfig(FileConfigSaveReqVO updateReqVO) {
        FileConfigDO config = validateFileConfigExists(updateReqVO.getId());
        if (!config.getStorage().equals(updateReqVO.getStorage())) {
            throw invalidParamException("已有文件配置不能更换存储器类型");
        }
        FileConfigDO updateObj = FileConfigConvert.INSTANCE.convert(updateReqVO)
                .setConfig(parseClientConfig(config.getStorage(), updateReqVO.getConfig()));
        fileConfigMapper.updateById(updateObj);

        // 清空缓存
        clientCache.invalidate(config.getFileConfigId());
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
        fileConfigMapper.updateById(new FileConfigDO().setFileConfigId(id).setMaster(true));

        // 清空缓存
        clientCache.invalidate(id);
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
        clientCache.invalidate(id);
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
        ids.forEach(id -> clientCache.invalidate(id));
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
        // 与正常上传共用配置解析，仅接受本租户配置或匹配编号的平台主存储。
        FileClient client = getFileClient(id);
        byte[] content = ResourceUtil.readBytes("file/erweima.jpg");
        Long tenantId = TenantContextHolder.getTenantId();
        String prefix = tenantId == null ? "" : "tenant/" + tenantId + "/";
        String name = IdUtil.fastSimpleUUID() + ".jpg";
        String path = prefix + "public" + StrUtil.SLASH + name;
        String url = client.upload(content, path, "image/jpeg");
        try {
            fileMapper.insert(new FileDO().setConfigId(id).setName(name).setPath(path)
                    .setUrl(HttpUtils.removeUrlQuery(url)).setType("image/jpeg").setSize((long) content.length));
        } catch (RuntimeException failure) {
            try {
                client.delete(path);
            } catch (Exception cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
        return url;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public FileClient getFileClient(Long id) {
        return resolveClient(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public FileClient getMasterFileClient() {
        return resolveClient(null);
    }


    /**
     * 先检查当前租户可见的配置。只有平台主存储允许作为默认值，配置缺失时禁止回查工厂缓存。
     *
     * @param id 指定配置编号，空值表示选择主配置
     * @return 当前租户可以使用的存储客户端
     * @since 1.0.0
     */
    private FileClient resolveClient(Long id) {
        FileConfigDO config = id == null ? fileConfigMapper.selectByMaster() : fileConfigMapper.selectById(id);
        Long tenantId = TenantContextHolder.getTenantId();
        if (config == null && tenantId != null && tenantId > 0) {
            config = TenantUtils.execute(TenantUtils.GLOBAL_TENANT_ID, fileConfigMapper::selectByMaster);
            if (config != null && id != null && !id.equals(config.getFileConfigId())) {
                throw exception(FILE_CONFIG_NOT_EXISTS);
            }
        }
        if (config == null) {
            throw exception(FILE_CONFIG_NOT_EXISTS);
        }
        FileClient client = clientCache.getIfPresent(config.getFileConfigId());
        if (client == null) {
            fileClientFactory.createOrUpdateFileClient(config.getFileConfigId(), config.getStorage(), config.getConfig());
            client = fileClientFactory.getFileClient(config.getFileConfigId());
            clientCache.put(config.getFileConfigId(), client);
        }
        return client;
    }
}
