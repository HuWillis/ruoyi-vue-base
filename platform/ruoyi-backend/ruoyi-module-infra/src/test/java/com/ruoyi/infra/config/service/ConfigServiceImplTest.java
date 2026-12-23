package com.ruoyi.infra.config.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.ArrayUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.framework.test.core.util.RandomUtils;
import com.ruoyi.infra.config.model.vo.ConfigPageReqVO;
import com.ruoyi.infra.config.model.vo.ConfigSaveReqVO;
import com.ruoyi.infra.config.model.entity.ConfigDO;
import com.ruoyi.infra.config.mapper.ConfigMapper;
import com.ruoyi.infra.config.model.enums.ConfigTypeEnum;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;
import java.util.function.Consumer;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证 ConfigServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(ConfigServiceImpl.class)
public class ConfigServiceImplTest extends BaseDbUnitTest {

    /**
     * 配置服务。
     *
     * @since 1.0.0
     */
    @Resource
    private ConfigServiceImpl configService;

    /**
     * 配置数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ConfigMapper configMapper;

    /**
     * 验证 createConfig 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateConfig_success() {
        ConfigSaveReqVO reqVO = randomPojo(ConfigSaveReqVO.class)
                .setId(null); // 防止 id 被赋值，导致唯一性校验失败

        Long configId = configService.createConfig(reqVO);
        assertNotNull(configId);
        ConfigDO config = configMapper.selectById(configId);
        assertPojoEquals(reqVO, config, "id");
        assertEquals(ConfigTypeEnum.CUSTOM.getType(), config.getType());
    }

    /**
     * 验证 updateConfig 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateConfig_success() {
        ConfigDO dbConfig = randomConfigDO();
        configMapper.insert(dbConfig);// @Sql: 先插入出一条存在的数据
        ConfigSaveReqVO reqVO = randomPojo(ConfigSaveReqVO.class, o -> {
            o.setId(dbConfig.getConfigId()); // 设置更新的 ID
        });

        assertServiceException(() -> configService.updateConfig(new ConfigSaveReqVO().setKey("missing-id")),
                CONFIG_NOT_EXISTS);
        configService.updateConfig(reqVO);
        ConfigDO config = configMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, config);
    }

    /**
     * 验证 deleteConfig 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteConfig_success() {
        ConfigDO dbConfig = randomConfigDO(o -> {
            o.setType(ConfigTypeEnum.CUSTOM.getType()); // 只能删除 CUSTOM 类型
        });
        configMapper.insert(dbConfig);// @Sql: 先插入出一条存在的数据
        Long id = dbConfig.getConfigId();

        configService.deleteConfig(id);
        assertNull(configMapper.selectById(id));
    }

    /**
     * 验证 deleteConfig 在 canNotDeleteSystemType 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteConfig_canNotDeleteSystemType() {
        ConfigDO dbConfig = randomConfigDO(o -> {
            o.setType(ConfigTypeEnum.SYSTEM.getType()); // SYSTEM 不允许删除
        });
        configMapper.insert(dbConfig);// @Sql: 先插入出一条存在的数据
        Long id = dbConfig.getConfigId();

        assertServiceException(() -> configService.deleteConfig(id), CONFIG_CAN_NOT_DELETE_SYSTEM_TYPE);
    }

    /**
     * 验证 validateConfigExists 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateConfigExists_success() {
        ConfigDO dbConfigDO = randomConfigDO();
        configMapper.insert(dbConfigDO);// @Sql: 先插入出一条存在的数据

        // 调用成功
        configService.validateConfigExists(dbConfigDO.getConfigId());
    }

    /**
     * 验证 validateConfigExist 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateConfigExist_notExists() {
        assertServiceException(() -> configService.validateConfigExists(randomLongId()), CONFIG_NOT_EXISTS);
    }

    /**
     * 验证 validateConfigKeyUnique 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateConfigKeyUnique_success() {
        // 调用，成功
        configService.validateConfigKeyUnique(randomLongId(), randomString());
    }

    /**
     * 验证 validateConfigKeyUnique 在 keyDuplicateForCreate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateConfigKeyUnique_keyDuplicateForCreate() {
        String key = randomString();
        configMapper.insert(randomConfigDO(o -> o.setConfigKey(key)));

        assertServiceException(() -> configService.validateConfigKeyUnique(null, key),
                CONFIG_KEY_DUPLICATE);
    }

    /**
     * 验证 validateConfigKeyUnique 在 keyDuplicateForUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateConfigKeyUnique_keyDuplicateForUpdate() {
        Long id = randomLongId();
        String key = randomString();
        configMapper.insert(randomConfigDO(o -> o.setConfigKey(key)));

        assertServiceException(() -> configService.validateConfigKeyUnique(id, key),
                CONFIG_KEY_DUPLICATE);
    }

    /**
     * 逐项核对 getConfigPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetConfigPage() {
        ConfigDO dbConfig = randomConfigDO(o -> { // 等会查询到
            o.setName("芋艿");
            o.setConfigKey("yunai");
            o.setType(ConfigTypeEnum.SYSTEM.getType());
            o.setCreateTime(buildTime(2021, 2, 1));
        });
        configMapper.insert(dbConfig);
        // 测试 name 不匹配
        configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setName("土豆")));
        // 测试 key 不匹配
        configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setConfigKey("tudou")));
        // 测试 type 不匹配
        configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setType(ConfigTypeEnum.CUSTOM.getType())));
        // 测试 createTime 不匹配
        configMapper.insert(cloneIgnoreId(dbConfig, o -> o.setCreateTime(buildTime(2021, 1, 1))));
        ConfigPageReqVO reqVO = new ConfigPageReqVO();
        reqVO.setName("艿");
        reqVO.setKey("nai");
        reqVO.setType(ConfigTypeEnum.SYSTEM.getType());
        reqVO.setCreateTime(buildBetweenTime(2021, 1, 15, 2021, 2, 15));

        PageResult<ConfigDO> pageResult = configService.getConfigPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbConfig, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getConfig 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetConfig() {
        ConfigDO dbConfig = randomConfigDO();
        configMapper.insert(dbConfig);// @Sql: 先插入出一条存在的数据
        Long id = dbConfig.getConfigId();

        ConfigDO config = configService.getConfig(id);
        assertNotNull(config);
        assertPojoEquals(dbConfig, config);
    }

    /**
     * 逐项核对 getConfigByKey 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetConfigByKey() {
        ConfigDO dbConfig = randomConfigDO();
        configMapper.insert(dbConfig);// @Sql: 先插入出一条存在的数据
        String key = dbConfig.getConfigKey();

        ConfigDO config = configService.getConfigByKey(key);
        assertNotNull(config);
        assertPojoEquals(dbConfig, config);
    }

    // ========== 随机对象 ==========

    /**
     * 为测试构造配置数据对象。
     *
     * @param consumers 消费者集合
     * @return 参数配置表
     * @since 1.0.0
     */
    @SafeVarargs
    private static ConfigDO randomConfigDO(Consumer<ConfigDO>... consumers) {
        Consumer<ConfigDO> consumer = (o) -> {
            o.setType(randomEle(ConfigTypeEnum.values()).getType()); // 保证 key 的范围
        };
        return RandomUtils.randomPojo(ConfigDO.class, ArrayUtils.append(consumer, consumers));
    }

}
