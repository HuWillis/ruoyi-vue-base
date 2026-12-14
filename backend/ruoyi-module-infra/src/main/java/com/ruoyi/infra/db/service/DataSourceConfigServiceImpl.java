package com.ruoyi.infra.db.service;

import com.ruoyi.framework.tenant.spi.TenantCommonApi;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import org.springframework.core.env.Environment;
import org.springframework.beans.factory.annotation.Value;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.mybatis.core.util.JdbcUtils;
import com.ruoyi.infra.db.model.vo.DataSourceConfigSaveReqVO;
import com.ruoyi.infra.db.model.entity.DataSourceConfigDO;
import com.ruoyi.infra.db.mapper.DataSourceConfigMapper;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceProperties;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Objects;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.DATA_SOURCE_CONFIG_NOT_EXISTS;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.DATA_SOURCE_CONFIG_NOT_OK;

/**
 * 数据源配置服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class DataSourceConfigServiceImpl implements DataSourceConfigService {

    /**
     * 数据源配置数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DataSourceConfigMapper dataSourceConfigMapper;

    /**
     * 动态数据源配置。
     *
     * @since 1.0.0
     */
    @Resource
    private DynamicDataSourceProperties dynamicDataSourceProperties;

    /**
     * 当前租户的平台身份校验。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantCommonApi tenantApi;

    /**
     * 按租户登记的外部数据源地址。
     *
     * @since 1.0.0
     */
    @Resource
    private Environment environment;

    /**
     * 是否要求请求具备租户上下文。
     *
     * @since 1.0.0
     */
    @Value("${ruoyi.tenant.enable:false}")
    private boolean tenantEnabled;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createDataSourceConfig(DataSourceConfigSaveReqVO createReqVO) {
        DataSourceConfigDO config = BeanUtils.toBean(createReqVO, DataSourceConfigDO.class);
        validateConnectionOK(config);

        dataSourceConfigMapper.insert(config.setDataSourceConfigId(null));
        return config.getDataSourceConfigId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateDataSourceConfig(DataSourceConfigSaveReqVO updateReqVO) {
        validateDataSourceConfigExists(updateReqVO.getId());
        DataSourceConfigDO updateObj = BeanUtils.toBean(updateReqVO, DataSourceConfigDO.class);
        validateConnectionOK(updateObj);

        dataSourceConfigMapper.updateById(updateObj);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteDataSourceConfig(Long id) {
        validateDataSourceConfigExists(id);
        dataSourceConfigMapper.deleteById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteDataSourceConfigList(List<Long> ids) {
        dataSourceConfigMapper.deleteByIds(ids);
    }

    /**
     * 校验数据源配置是否存在。
     *
     * @param id 编号
     * @since 1.0.0
     */
    private void validateDataSourceConfigExists(Long id) {
        if (dataSourceConfigMapper.selectById(id) == null) {
            throw exception(DATA_SOURCE_CONFIG_NOT_EXISTS);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public DataSourceConfigDO getDataSourceConfig(Long id) {
        // 如果 id 为 0，默认为 master 的数据源
        if (Objects.equals(id, DataSourceConfigDO.ID_MASTER)) {
            if (!canAccessMaster()) {
                throw exception(DATA_SOURCE_CONFIG_NOT_EXISTS);
            }
            return buildMasterDataSourceConfig();
        }
        // 从 DB 中读取
        DataSourceConfigDO source = dataSourceConfigMapper.selectById(id);
        if (source != null) {
            validateTarget(source);
        }
        return source;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DataSourceConfigDO> getDataSourceConfigList() {
        List<DataSourceConfigDO> result = dataSourceConfigMapper.selectList();
        // 补充 master 数据源
        if (canAccessMaster()) {
            result.add(0, buildMasterDataSourceConfig());
        }
        return result;
    }

    /**
     * 验证数据源能够建立连接。
     *
     * @param config 数据源配置
     * @since 1.0.0
     */
    private void validateConnectionOK(DataSourceConfigDO config) {
        validateTarget(config);
        boolean success = JdbcUtils.isConnectionOK(config.getUrl(), config.getUsername(), config.getPassword());
        if (!success) {
            throw exception(DATA_SOURCE_CONFIG_NOT_OK);
        }
    }

    /**
     * 构建主表数据源配置。
     *
     * @return 主表数据源配置
     * @since 1.0.0
     */
    private DataSourceConfigDO buildMasterDataSourceConfig() {
        String primary = dynamicDataSourceProperties.getPrimary();
        DataSourceProperty dataSourceProperty = dynamicDataSourceProperties.getDatasource().get(primary);
        return new DataSourceConfigDO().setDataSourceConfigId(DataSourceConfigDO.ID_MASTER).setName(primary)
                .setUrl(dataSourceProperty.getUrl())
                .setUsername(dataSourceProperty.getUsername())
                .setPassword(dataSourceProperty.getPassword());
    }

    /**
     * 主库只允许平台租户在自身上下文使用，访问普通租户时同步收回权限。
     *
     * @return 当前上下文是否可读取平台主库
     * @since 1.0.0
     */
    private boolean canAccessMaster() {
        Long id = TenantContextHolder.getTenantId();
        return !TenantContextHolder.isIgnore() && (id == null ? !tenantEnabled : tenantApi.isSystemTenant(id));
    }

    /**
     * 仅允许访问平台为该租户登记的完整 JDBC 地址，连接测试和代码生成均在连接前复核。
     *
     * @param config 待连接的数据源
     * @since 1.0.0
     */
    private void validateTarget(DataSourceConfigDO config) {
        if (canAccessMaster()) {
            return;
        }
        Long id = TenantContextHolder.getRequiredTenantId();
        String[] targets = environment.getProperty("ruoyi.tenant.datasource-targets." + id, String[].class);
        if (TenantContextHolder.isIgnore() || id <= 0 || targets == null
                || !java.util.Arrays.asList(targets).contains(config.getUrl())
                || Objects.equals(config.getUrl(), buildMasterDataSourceConfig().getUrl())) {
            throw exception(DATA_SOURCE_CONFIG_NOT_OK);
        }
    }

}
