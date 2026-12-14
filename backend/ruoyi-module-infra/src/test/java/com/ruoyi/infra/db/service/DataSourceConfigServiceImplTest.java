package com.ruoyi.infra.db.service;

import com.ruoyi.framework.tenant.spi.TenantCommonApi;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.crypto.symmetric.AES;
import com.ruoyi.framework.mybatis.core.type.EncryptTypeHandler;
import com.ruoyi.framework.mybatis.core.util.JdbcUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.infra.db.model.vo.DataSourceConfigSaveReqVO;
import com.ruoyi.infra.db.model.entity.DataSourceConfigDO;
import com.ruoyi.infra.db.mapper.DataSourceConfigMapper;
import com.baomidou.dynamic.datasource.creator.DataSourceProperty;
import com.baomidou.dynamic.datasource.spring.boot.autoconfigure.DynamicDataSourceProperties;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.stubbing.Answer;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomLongId;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.DATA_SOURCE_CONFIG_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/**
 * {@link DataSourceConfigServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(DataSourceConfigServiceImpl.class)
public class DataSourceConfigServiceImplTest extends BaseDbUnitTest {

    /**
     * 数据源配置服务。
     *
     * @since 1.0.0
     */
    @Resource
    private DataSourceConfigServiceImpl dataSourceConfigService;

    /**
     * 数据源配置数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DataSourceConfigMapper dataSourceConfigMapper;

    /**
     * AES加解密工具。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private AES aes;

    /**
     * 模拟动态数据源配置的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private DynamicDataSourceProperties dynamicDataSourceProperties;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        // mock 一个空实现的 StringEncryptor，避免 EncryptTypeHandler 报错
        ReflectUtil.setFieldValue(EncryptTypeHandler.class, "aes", aes);
        when(aes.encryptBase64(anyString())).then((Answer<String>) invocation -> invocation.getArgument(0));
        when(aes.decryptStr(anyString())).then((Answer<String>) invocation -> invocation.getArgument(0));

        // mock DynamicDataSourceProperties
        when(dynamicDataSourceProperties.getPrimary()).thenReturn("primary");
        DataSourceProperty dataSourceProperty = new DataSourceProperty();
        dataSourceProperty.setUrl("http://localhost:3306");
        dataSourceProperty.setUsername("yunai");
        dataSourceProperty.setPassword("tudou");
        when(dynamicDataSourceProperties.getDatasource()).thenReturn(MapUtil.of("primary", dataSourceProperty));
    }

    /**
     * 验证 createDataSourceConfig 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateDataSourceConfig_success() {
        try (MockedStatic<JdbcUtils> databaseUtilsMock = mockStatic(JdbcUtils.class)) {
            DataSourceConfigSaveReqVO reqVO = randomPojo(DataSourceConfigSaveReqVO.class)
                    .setId(null); // 避免 id 被设置
            databaseUtilsMock.when(() -> JdbcUtils.isConnectionOK(eq(reqVO.getUrl()),
                    eq(reqVO.getUsername()), eq(reqVO.getPassword()))).thenReturn(true);

            Long dataSourceConfigId = dataSourceConfigService.createDataSourceConfig(reqVO);
            assertNotNull(dataSourceConfigId);
            DataSourceConfigDO dataSourceConfig = dataSourceConfigMapper.selectById(dataSourceConfigId);
            assertPojoEquals(reqVO, dataSourceConfig, "id");
        }
    }

    /**
     * 验证 updateDataSourceConfig 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateDataSourceConfig_success() {
        try (MockedStatic<JdbcUtils> databaseUtilsMock = mockStatic(JdbcUtils.class)) {
            DataSourceConfigDO dbDataSourceConfig = randomPojo(DataSourceConfigDO.class);
            dataSourceConfigMapper.insert(dbDataSourceConfig);// @Sql: 先插入出一条存在的数据
            DataSourceConfigSaveReqVO reqVO = randomPojo(DataSourceConfigSaveReqVO.class, o -> {
                o.setId(dbDataSourceConfig.getDataSourceConfigId()); // 设置更新的 ID
            });
            databaseUtilsMock.when(() -> JdbcUtils.isConnectionOK(eq(reqVO.getUrl()),
                    eq(reqVO.getUsername()), eq(reqVO.getPassword()))).thenReturn(true);

            dataSourceConfigService.updateDataSourceConfig(reqVO);
            DataSourceConfigDO dataSourceConfig = dataSourceConfigMapper.selectById(reqVO.getId()); // 获取最新的
            assertPojoEquals(reqVO, dataSourceConfig);
        }
    }

    /**
     * 验证 updateDataSourceConfig 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateDataSourceConfig_notExists() {
        DataSourceConfigSaveReqVO reqVO = randomPojo(DataSourceConfigSaveReqVO.class);

        assertServiceException(() -> dataSourceConfigService.updateDataSourceConfig(reqVO), DATA_SOURCE_CONFIG_NOT_EXISTS);
    }

    /**
     * 验证 deleteDataSourceConfig 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDataSourceConfig_success() {
        DataSourceConfigDO dbDataSourceConfig = randomPojo(DataSourceConfigDO.class);
        dataSourceConfigMapper.insert(dbDataSourceConfig);// @Sql: 先插入出一条存在的数据
        Long id = dbDataSourceConfig.getDataSourceConfigId();

        dataSourceConfigService.deleteDataSourceConfig(id);
        assertNull(dataSourceConfigMapper.selectById(id));
    }

    /**
     * 验证 deleteDataSourceConfig 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDataSourceConfig_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> dataSourceConfigService.deleteDataSourceConfig(id), DATA_SOURCE_CONFIG_NOT_EXISTS);
    }

    /**
     * 逐项核对 insert 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test // 测试使用 password 查询，可以查询到数据
    public void testSelectPassword() {
        DataSourceConfigDO dbDataSourceConfig = randomPojo(DataSourceConfigDO.class);
        dataSourceConfigMapper.insert(dbDataSourceConfig);// @Sql: 先插入出一条存在的数据

        DataSourceConfigDO result = dataSourceConfigMapper.selectOne(DataSourceConfigDO::getPassword,
                EncryptTypeHandler.encrypt(dbDataSourceConfig.getPassword()));
        assertPojoEquals(dbDataSourceConfig, result);
    }

    /**
     * 核对 getDataSourceConfig 在 master 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDataSourceConfig_master() {
        Long id = 0L;

        DataSourceConfigDO dataSourceConfig = dataSourceConfigService.getDataSourceConfig(id);
        assertEquals(id, dataSourceConfig.getDataSourceConfigId());
        assertEquals("primary", dataSourceConfig.getName());
        assertEquals("http://localhost:3306", dataSourceConfig.getUrl());
        assertEquals("yunai", dataSourceConfig.getUsername());
        assertEquals("tudou", dataSourceConfig.getPassword());
    }

    /**
     * 逐项核对 getDataSourceConfig 在 normal 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDataSourceConfig_normal() {
        DataSourceConfigDO dbDataSourceConfig = randomPojo(DataSourceConfigDO.class);
        dataSourceConfigMapper.insert(dbDataSourceConfig);// @Sql: 先插入出一条存在的数据
        Long id = dbDataSourceConfig.getDataSourceConfigId();

        DataSourceConfigDO dataSourceConfig = dataSourceConfigService.getDataSourceConfig(id);
        assertPojoEquals(dbDataSourceConfig, dataSourceConfig);
    }

    /**
     * 逐项核对 getDataSourceConfigList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDataSourceConfigList() {
        DataSourceConfigDO dbDataSourceConfig = randomPojo(DataSourceConfigDO.class);
        dataSourceConfigMapper.insert(dbDataSourceConfig);// @Sql: 先插入出一条存在的数据

        List<DataSourceConfigDO> dataSourceConfigList = dataSourceConfigService.getDataSourceConfigList();
        assertEquals(2, dataSourceConfigList.size());
        // master
        assertEquals(0L, dataSourceConfigList.get(0).getDataSourceConfigId());
        assertEquals("primary", dataSourceConfigList.get(0).getName());
        assertEquals("http://localhost:3306", dataSourceConfigList.get(0).getUrl());
        assertEquals("yunai", dataSourceConfigList.get(0).getUsername());
        assertEquals("tudou", dataSourceConfigList.get(0).getPassword());
        // normal
        assertPojoEquals(dbDataSourceConfig, dataSourceConfigList.get(1));
    }

    /**
     * 平台身份边界。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private TenantCommonApi tenantApi;

}
