package com.ruoyi.system.tenant.service;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.google.common.collect.ImmutableList;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import com.ruoyi.framework.tenant.config.RuoyiTenantAutoConfiguration;
import com.ruoyi.framework.tenant.config.TenantProperties;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dept.mapper.UserPostMapper;
import com.ruoyi.system.dept.model.entity.UserPostDO;
import com.ruoyi.system.dict.mapper.DictTypeMapper;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import com.ruoyi.system.dict.model.vo.data.DictDataSaveReqVO;
import com.ruoyi.system.dict.service.DictCatalog;
import com.ruoyi.system.dict.service.DictDataApiImpl;
import com.ruoyi.system.dict.service.DictDataServiceImpl;
import com.ruoyi.system.dict.service.DictTypeServiceImpl;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Lazy;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 在独立的 H2 测试上下文使用生产租户拦截器，验证共享库中两个租户的实际 SQL 行为。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({TenantIsolationTest.IsolationConfiguration.class, TenantDefaultsInitializer.class, DictCatalog.class,
        DictDataServiceImpl.class, DictTypeServiceImpl.class, DictDataApiImpl.class})
class TenantIsolationTest extends BaseDbUnitTest {

    /**
     * 仅对此测试启用租户插件，普通单元测试沿用其原有环境。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    static class IsolationConfiguration {

        /**
         * 按正式环境中的顺序安装租户拦截器。
         *
         * @param interceptor 当前测试上下文的 MyBatis-Plus 插件
         * @return 租户行过滤插件
         * @since 1.0.0
         */
        @Bean
        @Lazy(false)
        TenantLineInnerInterceptor tenantLine(MybatisPlusInterceptor interceptor) {
            return new RuoyiTenantAutoConfiguration().tenantLineInnerInterceptor(new TenantProperties(), interceptor);
        }
    }

    /**
     * 岗位关联持久层。
     *
     * @since 1.0.0
     */
    @Resource
    private UserPostMapper posts;

    /**
     * 字典类型持久层。
     *
     * @since 1.0.0
     */
    @Resource
    private DictTypeMapper types;

    /**
     * 租户开户时使用的默认值复制服务。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantDefaultsInitializer defaults;

    /**
     * 两个租户使用相同业务键，验证按主键读写、批量查询和条件删除均不能越界。
     *
     * @since 1.0.0
     */
    @Test
    void scopeReadsUpdatesAndDeletes() {
        assertFalse(TenantContextHolder.isIgnore());
        UserPostDO first = new UserPostDO().setUserId(7L).setPostId(8L);
        UserPostDO other = new UserPostDO().setUserId(7L).setPostId(8L);
        TenantUtils.execute(11L, () -> {
            UserPostDO forged = new UserPostDO().setUserId(7L).setPostId(8L);
            forged.setTenantId(12L);
            MyBatisSystemException error = assertThrows(MyBatisSystemException.class, () -> posts.insert(forged));
            assertInstanceOf(IllegalArgumentException.class, error.getMostSpecificCause());
            posts.insert(first);
        });
        TenantUtils.execute(12L, () -> posts.insert(other));
        TenantUtils.execute(11L, () -> {
            assertEquals(11L, posts.selectById(first.getUserPostId()).getTenantId());
            assertNull(posts.selectById(other.getUserPostId()));
            assertEquals(1, posts.selectByIds(ImmutableList.of(first.getUserPostId(), other.getUserPostId())).size());
            assertEquals(0, posts.updateById(new UserPostDO().setUserPostId(other.getUserPostId()).setPostId(9L)));
            UserPostDO change = new UserPostDO().setUserPostId(first.getUserPostId()).setPostId(10L);
            change.setTenantId(12L);
            assertEquals(1, posts.updateById(change));
            assertEquals(11L, posts.selectById(first.getUserPostId()).getTenantId());
            posts.deleteByUserId(7L);
            assertTrue(posts.selectListByUserId(7L).isEmpty());
        });
        TenantUtils.execute(12L, () -> {
            assertEquals(1, posts.selectListByUserId(7L).size());
            assertEquals(8L, posts.selectById(other.getUserPostId()).getPostId());
        });
    }

    /**
     * 开户只复制平台默认项，已创建租户的编辑不能污染基线或其他租户。
     *
     * @since 1.0.0
     */
    @Test
    void copyOnlyPlatformDefaults() {
        TenantUtils.execute(0L, () -> types.insert(new DictTypeDO().setType("base").setName("基线").setStatus(0)));
        TenantUtils.execute(11L, () -> {
            defaults.initialize();
            DictTypeDO copy = types.selectList().get(0);
            assertEquals(11L, copy.getTenantId());
            types.updateById(copy.setName("租户自定义"));
        });
        TenantUtils.execute(12L, () -> {
            defaults.initialize();
            assertEquals(1, types.selectList().size());
            assertEquals("基线", types.selectList().get(0).getName());
        });
    }

    /**
     * 嵌套任务异常后必须恢复外层租户和跳过标志。
     *
     * @since 1.0.0
     */
    @Test
    void restoreContextOnFailure() {
        TenantUtils.execute(11L, () -> TenantUtils.executeIgnore(() -> {
            assertThrows(IllegalStateException.class, () -> TenantUtils.execute(12L, () -> {
                assertEquals(12L, TenantContextHolder.getTenantId());
                assertFalse(TenantContextHolder.isIgnore());
                throw new IllegalStateException("回滚测试");
            }));
            assertEquals(11L, TenantContextHolder.getTenantId());
            assertTrue(TenantContextHolder.isIgnore());
        }));
    }

    /**
     * 同一线程连续处理两个租户的 Excel，导出标签及导入反查都应使用当前租户的字典。
     *
     * @since 1.0.0
     */
    @Test
    void excelDictionaryFollowsTenant() {
        DictDataCommonApi previous = (DictDataCommonApi) ReflectionTestUtils.getField(DictFrameworkUtils.class, "dictDataApi");
        DictFrameworkUtils.init(new DictDataApiImpl() {
            @Override
            public List<DictDataRespDTO> getDictDataList(String type) {
                String label = TenantContextHolder.getRequiredTenantId() == 11L ? "启用" : "生效";
                return ImmutableList.of(new DictDataRespDTO().setDictType(type).setValue("0").setLabel(label));
            }
        });
        try {
            TenantUtils.execute(11L, () -> assertEquals("启用", DictFrameworkUtils.parseDictDataLabel("status", "0")));
            TenantUtils.execute(12L, () -> {
                assertEquals("生效", DictFrameworkUtils.parseDictDataLabel("status", "0"));
                assertEquals("0", DictFrameworkUtils.parseDictDataValue("status", "生效"));
                assertNull(DictFrameworkUtils.parseDictDataValue("status", "启用"));
            });
        } finally {
            DictFrameworkUtils.init(previous);
        }
    }

    /** 走实际租户拦截器和字典服务。 */
    @Resource
    private DictDataServiceImpl dictionaries;
    /** Excel 查询的真实 SPI。 */
    @Resource
    private DictDataApiImpl dictionaryApi;

    /**
     * 两个租户同一标准键独立设置和恢复，开户不复制平台展示差异。
     *
     * @since 1.0.0
     */
    @Test
    void standardDictionaryOverridesAreTenantScoped() {
        String type = "system_role_type";
        DictDataCommonApi previous = (DictDataCommonApi) ReflectionTestUtils.getField(DictFrameworkUtils.class, "dictDataApi");
        DictFrameworkUtils.init(dictionaryApi);
        try {
            DictDataSaveReqVO request = new DictDataSaveReqVO().setDictType(type).setValue("2").setStatus(0).setSort(2);
            TenantUtils.execute(0L, () -> dictionaries.saveDisplay(request.setLabel("平台角色")));
            TenantUtils.execute(11L, () -> {
                defaults.initialize();
                assertEquals(0, dictionaries.getDictDataCountByDictType(type));
                assertEquals("自定义", DictFrameworkUtils.parseDictDataLabel(type, "2"));
                dictionaries.saveDisplay(request.setLabel("甲角色"));
                assertEquals("甲角色", DictFrameworkUtils.parseDictDataLabel(type, "2"));
            });
            TenantUtils.execute(12L, () -> {
                assertEquals("自定义", dictionaries.getDictData(type, "2").getLabel());
                dictionaries.saveDisplay(request.setLabel("乙角色"));
                assertEquals("乙角色", DictFrameworkUtils.parseDictDataLabel(type, "2"));
            });
            TenantUtils.execute(11L, () -> {
                assertEquals("甲角色", DictFrameworkUtils.parseDictDataLabel(type, "2"));
                dictionaries.resetDisplay(type, "2");
                assertEquals("自定义", DictFrameworkUtils.parseDictDataLabel(type, "2"));
            });
            TenantUtils.execute(12L, () -> assertEquals("乙角色", DictFrameworkUtils.parseDictDataLabel(type, "2")));
        } finally {
            DictFrameworkUtils.init(previous);
        }
    }

}
