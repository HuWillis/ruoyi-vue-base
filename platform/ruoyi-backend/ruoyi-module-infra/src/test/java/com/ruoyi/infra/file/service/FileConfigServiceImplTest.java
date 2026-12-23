package com.ruoyi.infra.file.service;

import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.infra.file.mapper.FileMapper;
import com.ruoyi.infra.file.model.entity.FileDO;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.infra.file.model.vo.config.FileConfigPageReqVO;
import com.ruoyi.infra.file.model.vo.config.FileConfigSaveReqVO;
import com.ruoyi.infra.file.model.entity.FileConfigDO;
import com.ruoyi.infra.file.mapper.FileConfigMapper;
import com.ruoyi.infra.file.storage.client.FileClient;
import com.ruoyi.infra.file.storage.client.FileClientConfig;
import com.ruoyi.infra.file.storage.client.FileClientFactory;
import com.ruoyi.infra.file.storage.client.local.LocalFileClient;
import com.ruoyi.infra.file.storage.client.local.LocalFileClientConfig;
import com.ruoyi.infra.file.storage.enums.FileStorageEnum;
import jakarta.annotation.Resource;
import jakarta.validation.Validator;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomLongId;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.FILE_CONFIG_DELETE_FAIL_MASTER;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.FILE_CONFIG_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link FileConfigServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(FileConfigServiceImpl.class)
public class FileConfigServiceImplTest extends BaseDbUnitTest {

    /**
     * 文件配置服务。
     *
     * @since 1.0.0
     */
    @Resource
    private FileConfigServiceImpl fileConfigService;

    /**
     * 用于核对测试文件是否已登记。
     *
     * @since 1.0.0
     */
    @Resource
    private FileMapper files;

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
    @MockitoBean
    private Validator validator;
    /**
     * 模拟文件客户端工厂的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private FileClientFactory fileClientFactory;

    /**
     * 验证 createFileConfig 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateFileConfig_success() {
        Map<String, Object> config = MapUtil.<String, Object>builder().put("basePath", "/yunai")
                .put("domain", "https://www.iocoder.cn").build();
        FileConfigSaveReqVO reqVO = randomPojo(FileConfigSaveReqVO.class,
                o -> o.setStorage(FileStorageEnum.LOCAL.getStorage()).setConfig(config))
                .setId(null); // 避免 id 被赋值

        Long fileConfigId = fileConfigService.createFileConfig(reqVO);
        assertNotNull(fileConfigId);
        FileConfigDO fileConfig = fileConfigMapper.selectById(fileConfigId);
        assertPojoEquals(reqVO, fileConfig, "id", "config");
        assertFalse(fileConfig.getMaster());
        assertEquals("/yunai", ((LocalFileClientConfig) fileConfig.getConfig()).getBasePath());
        assertEquals("https://www.iocoder.cn", ((LocalFileClientConfig) fileConfig.getConfig()).getDomain());
        // 验证 cache
        assertNull(fileConfigService.getClientCache().getIfPresent(fileConfigId));
    }

    /**
     * 验证 updateFileConfig 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateFileConfig_success() {
        FileConfigDO dbFileConfig = randomPojo(FileConfigDO.class, o -> o.setStorage(FileStorageEnum.LOCAL.getStorage())
                .setConfig(new LocalFileClientConfig().setBasePath("/yunai").setDomain("https://www.iocoder.cn")));
        fileConfigMapper.insert(dbFileConfig);// @Sql: 先插入出一条存在的数据
        FileConfigSaveReqVO reqVO = randomPojo(FileConfigSaveReqVO.class, o -> {
            o.setId(dbFileConfig.getFileConfigId()); // 设置更新的 ID
            o.setStorage(FileStorageEnum.LOCAL.getStorage());
            Map<String, Object> config = MapUtil.<String, Object>builder().put("basePath", "/yunai2")
                    .put("domain", "https://doc.iocoder.cn").build();
            o.setConfig(config);
        });

        reqVO.setStorage(FileStorageEnum.S3.getStorage());
        assertThrows(com.ruoyi.common.exception.ServiceException.class, () -> fileConfigService.updateFileConfig(reqVO));
        assertEquals(FileStorageEnum.LOCAL.getStorage(), fileConfigMapper.selectById(reqVO.getId()).getStorage());
        reqVO.setStorage(FileStorageEnum.LOCAL.getStorage());
        fileConfigService.updateFileConfig(reqVO);
        FileConfigDO fileConfig = fileConfigMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, fileConfig, "config");
        assertEquals("/yunai2", ((LocalFileClientConfig) fileConfig.getConfig()).getBasePath());
        assertEquals("https://doc.iocoder.cn", ((LocalFileClientConfig) fileConfig.getConfig()).getDomain());
        // 验证 cache
        assertNull(fileConfigService.getClientCache().getIfPresent(fileConfig.getFileConfigId()));
    }

    /**
     * 验证 updateFileConfig 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateFileConfig_notExists() {
        FileConfigSaveReqVO reqVO = randomPojo(FileConfigSaveReqVO.class);

        assertServiceException(() -> fileConfigService.updateFileConfig(reqVO), FILE_CONFIG_NOT_EXISTS);
    }

    /**
     * 验证 updateFileConfigMaster 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateFileConfigMaster_success() {
        FileConfigDO dbFileConfig = randomFileConfigDO().setMaster(false);
        fileConfigMapper.insert(dbFileConfig);// @Sql: 先插入出一条存在的数据
        FileConfigDO masterFileConfig = randomFileConfigDO().setMaster(true);
        fileConfigMapper.insert(masterFileConfig);// @Sql: 先插入出一条存在的数据

        fileConfigService.updateFileConfigMaster(dbFileConfig.getFileConfigId());
        // 断言数据
        assertTrue(fileConfigMapper.selectById(dbFileConfig.getFileConfigId()).getMaster());
        assertFalse(fileConfigMapper.selectById(masterFileConfig.getFileConfigId()).getMaster());
        // 验证 cache
        assertNull(fileConfigService.getClientCache().getIfPresent(0L));
    }

    /**
     * 验证 updateFileConfigMaster 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateFileConfigMaster_notExists() {
        assertServiceException(() -> fileConfigService.updateFileConfigMaster(randomLongId()), FILE_CONFIG_NOT_EXISTS);
    }

    /**
     * 验证 deleteFileConfig 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteFileConfig_success() {
        FileConfigDO dbFileConfig = randomFileConfigDO().setMaster(false);
        fileConfigMapper.insert(dbFileConfig);// @Sql: 先插入出一条存在的数据
        Long id = dbFileConfig.getFileConfigId();

        fileConfigService.deleteFileConfig(id);
        assertNull(fileConfigMapper.selectById(id));
        // 验证 cache
        assertNull(fileConfigService.getClientCache().getIfPresent(id));
    }

    /**
     * 验证 deleteFileConfig 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteFileConfig_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> fileConfigService.deleteFileConfig(id), FILE_CONFIG_NOT_EXISTS);
    }

    /**
     * 验证 deleteFileConfig 在 master 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteFileConfig_master() {
        FileConfigDO dbFileConfig = randomFileConfigDO().setMaster(true);
        fileConfigMapper.insert(dbFileConfig);// @Sql: 先插入出一条存在的数据
        Long id = dbFileConfig.getFileConfigId();

        assertServiceException(() -> fileConfigService.deleteFileConfig(id), FILE_CONFIG_DELETE_FAIL_MASTER);
    }

    /**
     * 逐项核对 getFileConfigPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetFileConfigPage() {
        FileConfigDO dbFileConfig = randomFileConfigDO().setName("芋道源码")
                .setStorage(FileStorageEnum.LOCAL.getStorage());
        dbFileConfig.setCreateTime(LocalDateTimeUtil.parse("2020-01-23", DatePattern.NORM_DATE_PATTERN));// 等会查询到
        fileConfigMapper.insert(dbFileConfig);
        // 测试 name 不匹配
        fileConfigMapper.insert(BeanUtils.toBean(dbFileConfig, FileConfigDO.class, copy -> copy.setFileConfigId(null).setName("源码")));
        // 测试 storage 不匹配
        fileConfigMapper.insert(BeanUtils.toBean(dbFileConfig, FileConfigDO.class, copy -> copy.setFileConfigId(null).setStorage(FileStorageEnum.DB.getStorage())));
        // 测试 createTime 不匹配
        fileConfigMapper.insert(BeanUtils.toBean(dbFileConfig, FileConfigDO.class, copy -> copy.setFileConfigId(null)
                .setCreateTime(LocalDateTimeUtil.parse("2020-11-23", DatePattern.NORM_DATE_PATTERN))));
        FileConfigPageReqVO reqVO = new FileConfigPageReqVO();
        reqVO.setName("芋道");
        reqVO.setStorage(FileStorageEnum.LOCAL.getStorage());
        reqVO.setCreateTime((new LocalDateTime[]{buildTime(2020, 1, 1),
                buildTime(2020, 1, 24)}));

        PageResult<FileConfigDO> pageResult = fileConfigService.getFileConfigPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbFileConfig, pageResult.getList().get(0));
    }

    /**
     * 核对 fileConfig 的实际结果与预期值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testFileConfig() throws Exception {
        FileConfigDO dbFileConfig = randomFileConfigDO().setMaster(false);
        fileConfigMapper.insert(dbFileConfig);// @Sql: 先插入出一条存在的数据
        Long id = dbFileConfig.getFileConfigId();
        // mock 获得 Client
        FileClient fileClient = mock(FileClient.class);
        when(fileClientFactory.getFileClient(eq(id))).thenReturn(fileClient);
        when(fileClient.upload(any(), any(), any())).thenReturn("https://www.iocoder.cn");

        String url = TenantUtils.execute(11L, () -> fileConfigService.testFileConfig(id));
        assertEquals("https://www.iocoder.cn", url);
        FileDO record = files.selectLatestByUrl(url);
        assertNotNull(record);
        assertEquals(id, record.getConfigId());
        assertTrue(record.getPath().startsWith("tenant/11/"));
    }

    /**
     * 逐项核对 getFileConfig 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetFileConfig() {
        FileConfigDO dbFileConfig = randomFileConfigDO().setMaster(false);
        fileConfigMapper.insert(dbFileConfig);// @Sql: 先插入出一条存在的数据
        Long id = dbFileConfig.getFileConfigId();

        assertPojoEquals(dbFileConfig, fileConfigService.getFileConfig(id));
    }

    /**
     * 核对 getFileClient 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetFileClient() {
        FileConfigDO fileConfig = randomFileConfigDO().setMaster(false);
        fileConfigMapper.insert(fileConfig);
        Long id = fileConfig.getFileConfigId();
        // mock 获得 Client
        FileClient fileClient = new LocalFileClient(id, new LocalFileClientConfig());
        when(fileClientFactory.getFileClient(eq(id))).thenReturn(fileClient);

        assertSame(fileClient, fileConfigService.getFileClient(id));
        // 断言缓存
        verify(fileClientFactory).createOrUpdateFileClient(eq(id), eq(fileConfig.getStorage()),
                eq(fileConfig.getConfig()));
    }

    /**
     * 核对 getMasterFileClient 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMasterFileClient() {
        FileConfigDO fileConfig = randomFileConfigDO().setMaster(true);
        fileConfigMapper.insert(fileConfig);
        Long id = fileConfig.getFileConfigId();
        // mock 获得 Client
        FileClient fileClient = new LocalFileClient(id, new LocalFileClientConfig());
        when(fileClientFactory.getFileClient(eq(fileConfig.getFileConfigId()))).thenReturn(fileClient);

        assertSame(fileClient, fileConfigService.getMasterFileClient());
        // 断言缓存
        verify(fileClientFactory).createOrUpdateFileClient(eq(fileConfig.getFileConfigId()), eq(fileConfig.getStorage()),
                eq(fileConfig.getConfig()));
    }

    /**
     * 核对 toJson 在 currentAndLegacyTypes 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testFileConfigTypeHandler_currentAndLegacyTypes() throws Exception {
        FileConfigDO.FileClientConfigTypeHandler handler = new FileConfigDO.FileClientConfigTypeHandler(FileClientConfig.class);
        for (FileStorageEnum storage : FileStorageEnum.values()) {
            FileClientConfig config = storage.getConfigClass().getDeclaredConstructor().newInstance();
            String json = handler.toJson(config);
            Object parsedConfig = handler.parse(json);
            String legacyJson = json.replace(config.getClass().getName(), "legacy.package." + config.getClass().getSimpleName());
            Object legacyConfig = handler.parse(legacyJson);

            assertEquals(config.getClass().getName(), JsonUtils.parseObject(json, "@class", String.class));
            assertEquals(config.getClass(), parsedConfig.getClass());
            assertEquals(config, parsedConfig);
            assertEquals(config, legacyConfig);
        }
    }

    /**
     * 验证 parse 在异常分支抛出 IllegalArgumentException。
     *
     * @since 1.0.0
     */
    @Test
    public void testFileConfigTypeHandler_rejectsUnregisteredTypeWithoutConstruction() {
        FileConfigDO.FileClientConfigTypeHandler handler = new FileConfigDO.FileClientConfigTypeHandler(FileClientConfig.class);
        EmptyFileClientConfig.constructed = 0;
        String json = "{\"@class\":\"" + EmptyFileClientConfig.class.getName() + "\",\"secret\":\"synthetic-secret\"}";

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> handler.parse(json));

        assertEquals(0, EmptyFileClientConfig.constructed);
        assertFalse(error.getMessage().contains("synthetic-secret"));
    }

    /**
     * 验证 parse 在异常分支抛出 IllegalArgumentException。
     *
     * @since 1.0.0
     */
    @Test
    public void testFileConfigTypeHandler_rejectsMissingUnknownAndNonConfigType() {
        FileConfigDO.FileClientConfigTypeHandler handler = new FileConfigDO.FileClientConfigTypeHandler(FileClientConfig.class);
        for (String json : new String[]{"{}", "{\"@class\":42}", "not-json", "{\"@class\":\"unknown.MissingConfig\"}", "{\"@class\":\"java.lang.String\"}"}) {
            assertThrows(IllegalArgumentException.class, () -> handler.parse(json));
        }
    }

    /**
     * 为测试构造文件配置数据对象。
     *
     * @return 文件配置表
     * @since 1.0.0
     */
    private FileConfigDO randomFileConfigDO() {
        return randomPojo(FileConfigDO.class).setStorage(randomEle(FileStorageEnum.values()).getStorage())
                .setConfig(new LocalFileClientConfig().setBasePath("/test").setDomain("https://example.invalid"));
    }

    /**
     * 供 FileConfigServiceImplTest 验证空值文件客户端配置行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    public static class EmptyFileClientConfig implements FileClientConfig, Serializable {

        /**
         * 构造器调用次数。
         *
         * @since 1.0.0
         */
        private static int constructed;

        /**
         * 创建 EmptyFileClientConfig 实例。
         *
         * @since 1.0.0
         */
        public EmptyFileClientConfig() {
            constructed++;
        }

    }

}
