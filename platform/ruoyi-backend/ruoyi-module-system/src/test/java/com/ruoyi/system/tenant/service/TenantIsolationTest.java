package com.ruoyi.system.tenant.service;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.google.common.collect.ImmutableList;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import com.ruoyi.framework.excel.core.util.ExcelUtils;
import com.ruoyi.framework.tenant.config.RuoyiTenantAutoConfiguration;
import com.ruoyi.framework.tenant.config.TenantProperties;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dept.mapper.UserPostMapper;
import com.ruoyi.system.dept.model.entity.UserPostDO;
import com.ruoyi.system.dict.controller.admin.AdminDictDataController;
import com.ruoyi.system.dict.mapper.DictDataMapper;
import com.ruoyi.system.dict.mapper.DictTypeMapper;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import com.ruoyi.system.dict.model.vo.data.DictDataPageReqVO;
import com.ruoyi.system.dict.model.vo.data.DictDataRespVO;
import com.ruoyi.system.dict.model.vo.data.DictDataSaveReqVO;
import com.ruoyi.system.dict.model.vo.type.DictTypeSaveReqVO;
import com.ruoyi.system.dict.service.DictBaselineInitializer;
import com.ruoyi.system.dict.service.DictCatalog;
import com.ruoyi.system.dict.service.DictDataApiImpl;
import com.ruoyi.system.dict.service.DictDataServiceImpl;
import com.ruoyi.system.dict.service.DictTypeServiceImpl;
import com.ruoyi.system.user.model.vo.UserImportExcelVO;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Lazy;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_CODE_READ_ONLY;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_DISPLAY_CONFLICT;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_LABEL_AMBIGUOUS;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_TYPE_NAME_DUPLICATE;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 在独立的 H2 测试上下文使用生产租户拦截器，验证共享库中两个租户的实际 SQL 行为。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({TenantIsolationTest.IsolationConfiguration.class, TenantDefaultsInitializer.class, DictCatalog.class,
        DictDataServiceImpl.class, DictTypeServiceImpl.class, DictDataApiImpl.class, DictBaselineInitializer.class,
        AdminDictDataController.class})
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

    /** 管理端读取同一条租户差异的分页和详情。 */
    @Resource
    private AdminDictDataController dictController;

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

    /** 通过服务验证名称占用范围与启动预检一致。 */
    @Resource
    private DictTypeServiceImpl dictTypes;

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
            // 通过持久层模拟平台配置，租户接口不允许写入基线。
            TenantUtils.execute(0L, () -> items.insert(new DictDataDO().setDictType(type)
                    .setValue("2").setLabel("平台角色").setSort(2).setStatus(0)));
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
                dictionaries.resetDisplay(type, "2");
                assertEquals("自定义", DictFrameworkUtils.parseDictDataLabel(type, "2"));
            });
            TenantUtils.execute(12L, () -> assertEquals("乙角色", DictFrameworkUtils.parseDictDataLabel(type, "2")));
        } finally {
            DictFrameworkUtils.init(previous);
        }
    }

    /** 编码的标准项标记只取决于枚举登记情况，与是否已有租户主键无关。 */
    @Test
    void returnSameStandardFlagOnPageAndDetail() {
        TenantUtils.execute(11L, () -> {
            String type = "system_role_type";
            dictionaries.saveDisplay(new DictDataSaveReqVO().setDictType(type).setValue("2")
                    .setLabel("部门角色").setStatus(0).setSort(2));
            DictDataPageReqVO query = new DictDataPageReqVO().setDictType(type).setLabel("部门角色");
            DictDataRespVO row = dictController.getDictTypePage(query).getData().getList().get(0);
            assertTrue(row.getStandard());
            DictDataRespVO detail = dictController.getDictData(row.getId()).getData();
            assertEquals(row.getId(), detail.getId());
            assertEquals(Boolean.TRUE, detail.getStandard());
            assertNotNull(detail.getDisplayVersion());
            assertEquals(row.getDisplayVersion(), detail.getDisplayVersion());
        });
    }

    /** 编辑期间被其他人恢复并重新建立的差异，不能用旧编号覆盖或删除。 */
    @Test
    void rejectReplacedDisplayRecord() {
        TenantUtils.execute(11L, () -> {
            String type = "system_role_type";
            DictDataSaveReqVO request = new DictDataSaveReqVO().setDictType(type).setValue("2")
                    .setLabel("部门角色").setStatus(0).setSort(2);
            dictionaries.saveDisplay(request);
            Long previous = dictionaries.getDictData(type, "2").getDictDataId();
            dictionaries.resetDisplay(type, "2");
            dictionaries.saveDisplay(request.setLabel("团队角色"));
            assertNotEquals(previous, dictionaries.getDictData(type, "2").getDictDataId());

            request.setId(previous).setLabel("过期草稿");
            assertServiceException(() -> dictionaries.saveDisplay(request), DICT_DISPLAY_CONFLICT);
            assertEquals("团队角色", dictionaries.getDictData(type, "2").getLabel());
        });
    }

    /** 同一编号连续编辑也要检测过期草稿，展示版本必须由查询取得。 */
    @Test
    void checkDisplayVersionOnSaveAndReset() {
        TenantUtils.execute(11L, () -> {
            String type = "system_role_type";
            DictDataPageReqVO query = new DictDataPageReqVO().setDictType(type).setLabel("自定义");
            DictDataRespVO initial = dictController.getDictTypePage(query).getData().getList().get(0);
            assertNull(initial.getId());
            assertNotNull(initial.getDisplayVersion(), "未定制的标准项同样需要提供展示版本");
            DictDataSaveReqVO edit = new DictDataSaveReqVO().setDictType(type).setValue("2")
                    .setLabel("部门角色").setStatus(0).setSort(2).setDisplayVersion(initial.getDisplayVersion());
            dictController.saveDisplay(edit);
            assertServiceException(() -> dictController.saveDisplay(edit.setLabel("旧窗口")), DICT_DISPLAY_CONFLICT);

            Long id = dictionaries.getDictData(type, "2").getDictDataId();
            String version = dictController.getDictData(id).getData().getDisplayVersion();
            dictController.saveDisplay(edit.setId(id).setDisplayVersion(version).setLabel("授权角色"));
            assertServiceException(() -> dictController.saveDisplay(edit.setLabel("过期修改")), DICT_DISPLAY_CONFLICT);
            assertServiceException(() -> dictController.resetDisplay(type, "2", version), DICT_DISPLAY_CONFLICT);
            DictDataRespVO latest = dictController.getDictData(id).getData();
            assertEquals("授权角色", latest.getLabel());

            dictController.resetDisplay(type, "2", latest.getDisplayVersion());
            dictController.resetDisplay(type, "2", latest.getDisplayVersion());
            assertServiceException(() -> dictController.saveDisplay(edit.setDisplayVersion(latest.getDisplayVersion())),
                    DICT_DISPLAY_CONFLICT);
            assertEquals("自定义", dictionaries.getDictData(type, "2").getLabel());
        });
    }

    /** 平台标准字典同步入口。 */
    @Resource
    private DictBaselineInitializer baseline;

    /** 直接核对基线和租户差异的物理记录。 */
    @Resource
    private DictDataMapper items;

    /**
     * 重启不会更换主键、覆盖租户改名或将平台标准项复制给新租户。
     *
     * @since 1.0.0
     */
    @Test
    void synchronizeBaselineWithoutCopyingOrOverwritingTenantData() {
        String type = "system_role_type";
        baseline.run(null);
        Long key = TenantUtils.execute(0L, () -> {
            assertEquals("SYSTEM", types.selectByType(type).getCategory());
            DictDataDO row = items.selectByDictTypeAndValue(type, "2");
            assertEquals("自定义", row.getLabel());
            items.updateById(row.setLabel("待纠正"));
            return row.getDictDataId();
        });
        TenantUtils.execute(11L, () -> {
            defaults.initialize();
            assertNull(types.selectByType(type));
            assertEquals(0, items.selectCountByDictType(type));
            items.insert(new DictDataDO().setDictType(type).setValue("2").setLabel("甲角色").setStatus(0));
            baseline.run(null);
            assertEquals(11L, TenantContextHolder.getRequiredTenantId());
            assertEquals("甲角色", dictionaries.getDictData(type, "2").getLabel());
        });
        baseline.run(null);
        TenantUtils.execute(0L, () -> {
            assertEquals(2, items.selectCountByDictType(type));
            assertEquals("自定义", items.selectById(key).getLabel());
        });
        TenantUtils.execute(12L, () -> assertEquals(0, items.selectCountByDictType(type)));
    }

    /**
     * 同名动态类型不能被新枚举接管。
     *
     * @since 1.0.0
     */
    @Test
    void rejectTenantTypeCollision() {
        TenantUtils.execute(11L, () -> types.insert(new DictTypeDO().setType("system_role_type")
                .setName("历史类型").setStatus(0)));
        assertThrows(IllegalStateException.class, () -> baseline.run(null));
        TenantUtils.execute(11L, () -> assertEquals("历史类型", types.selectByType("system_role_type").getName()));
    }

    /** 平台标准项和忽略租户的上下文均不能通过租户展示接口写入。 */
    @Test
    void protectStandardDisplay() {
        baseline.run(null);
        String type = "system_role_type";
        DictDataSaveReqVO request = new DictDataSaveReqVO().setDictType(type).setValue("2")
                .setLabel("越界修改").setStatus(0).setSort(2);
        Runnable reject = () -> {
            assertServiceException(() -> dictionaries.saveDisplay(request), DICT_CODE_READ_ONLY);
            assertServiceException(() -> dictionaries.resetDisplay(type, "2"), DICT_CODE_READ_ONLY);
        };
        TenantUtils.execute(0L, reject);
        TenantUtils.execute(-1L, reject);
        TenantUtils.execute(11L, () -> TenantUtils.executeIgnore(reject));
        TenantUtils.execute(0L, () -> assertEquals("自定义", items.selectByDictTypeAndValue(type, "2").getLabel()));
    }

    /** 已有基线下缺少的新枚举值与租户历史编码相同，不能直接将其恢复成可选项。 */
    @Test
    void rejectReassignmentOfTenantHistory() {
        String type = "system_role_type";
        TenantUtils.execute(0L, () -> types.insert(new DictTypeDO().setType(type)
                .setName("角色类型").setCategory("SYSTEM").setStatus(0)));
        TenantUtils.execute(11L, () -> items.insert(new DictDataDO().setDictType(type)
                .setValue("2").setStatus(0).setLabel("旧语义")));
        assertThrows(IllegalStateException.class, () -> baseline.run(null));
        TenantUtils.execute(0L, () -> assertEquals(0, items.selectCountByDictType(type)));
        TenantUtils.execute(11L, () -> assertEquals("旧语义", items.selectByDictTypeAndValue(type, "2").getLabel()));
    }

    /** 首次同步保留迁移过来的租户配置。历史项参与重名检测，但不能单独用于写入。 */
    @Test
    void checkHistoricalLabelsBeforeFilteringStatus() {
        String type = "system_user_sex";
        TenantUtils.execute(11L, () -> items.insert(new DictDataDO().setDictType(type)
                .setValue("1").setStatus(0).setLabel("　未知　")));
        baseline.run(null);
        TenantUtils.execute(11L, () -> assertServiceException(
                () -> dictionaries.parseDictData(type, "未知"), DICT_LABEL_AMBIGUOUS));
        TenantUtils.execute(12L, () -> assertNull(dictionaries.parseDictData(type, "未知")));
    }

    /** 列表兼容旧编码，新增键值不再允许使用多选分隔符。 */
    @Test
    void rejectCommaInNewDynamicCode() {
        TenantUtils.execute(11L, () -> {
            types.insert(new DictTypeDO().setType("area").setName("区域").setStatus(0));
            DictDataSaveReqVO request = new DictDataSaveReqVO().setDictType("area").setValue("A,B")
                    .setLabel("组合").setSort(1).setStatus(0);
            assertThrows(ServiceException.class, () -> dictionaries.createDictData(request));
            assertEquals(0, items.selectCountByDictType("area"));
        });
    }

    /**
     * 用户导入模板要拦截原编码回退撞名、导出后标签转移，同时允许未变更的模板。
     *
     * @since 1.0.0
     */
    @Test
    void rejectReassignedTemplateLabels() {
        DictDataCommonApi previous = (DictDataCommonApi) ReflectionTestUtils.getField(DictFrameworkUtils.class, "dictDataApi");
        DictFrameworkUtils.init(dictionaryApi);
        try {
            TenantUtils.execute(11L, () -> {
                DictDataSaveReqVO row = new DictDataSaveReqVO().setDictType("system_user_sex")
                        .setValue("1").setStatus(0).setSort(1).setLabel("9");
                dictionaries.saveDisplay(row);
                MockMultipartFile unknown = userTemplate(9);
                assertThrows(ServiceException.class, () -> ExcelUtils.read(unknown, UserImportExcelVO.class));
                MockMultipartFile current = userTemplate(1);
                assertEquals(1, ExcelUtils.read(current, UserImportExcelVO.class).get(0).getSex());
                dictionaries.saveDisplay(row.setLabel("男性"));
                dictionaries.saveDisplay(row.setValue("2").setSort(2).setLabel("9"));
                ServiceException error = assertThrows(ServiceException.class,
                        () -> ExcelUtils.read(current, UserImportExcelVO.class));
                assertTrue(error.getMessage().contains("第 2 行第 6 列（用户性别）"));
                return null;
            });
        } finally {
            DictFrameworkUtils.init(previous);
        }
    }

    /** 使用真实导入模型生成仅一行的 XLSX。 */
    private MockMultipartFile userTemplate(int sex) throws IOException {
        MockHttpServletResponse response = new MockHttpServletResponse();
        UserImportExcelVO row = UserImportExcelVO.builder().username("review").nickname("复核").sex(sex).status(0).build();
        ExcelUtils.write(response, "用户.xlsx", "用户", UserImportExcelVO.class, Collections.singletonList(row));
        return new MockMultipartFile("file", response.getContentAsByteArray());
    }

    /** 已退役的编码恢复为可选项时，不能接管其他租户仍在使用的历史语义。 */
    @Test
    void rejectOccupiedReactivatedCode() {
        String type = "system_role_type";
        baseline.run(null);
        TenantUtils.execute(0L, () -> items.updateById(items.selectByDictTypeAndValue(type, "2")
                .setStatus(1).setLabel("旧分类")));
        TenantUtils.execute(11L, () -> items.insert(new DictDataDO().setDictType(type)
                .setValue("2").setStatus(0).setLabel("旧租户分类")));
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> baseline.run(null));
        assertTrue(error.getMessage().contains("system_role_type/2"));
        TenantUtils.execute(0L, () -> assertEquals(1, items.selectByDictTypeAndValue(type, "2").getStatus()));
        TenantUtils.execute(11L, () -> assertEquals("旧租户分类", items.selectByDictTypeAndValue(type, "2").getLabel()));
    }

    /** 新标准名称不能与已有租户的动态类型重名，停用类型也占用名称。 */
    @Test
    void rejectConflictingDynamicNameBeforeSync() {
        DictTypeDO dynamic = new DictTypeDO().setType("store_role").setName(" 角色类型 ").setStatus(1);
        TenantUtils.execute(11L, () -> types.insert(dynamic));
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> baseline.run(null));
        assertTrue(error.getMessage().contains("11/" + dynamic.getDictTypeId()));
        TenantUtils.execute(0L, () -> assertNull(types.selectByType("system_role_type")));
        TenantUtils.execute(11L, () -> {
            assertEquals(" 角色类型 ", types.selectByType("store_role").getName());
            types.updateToDelete(dynamic.getDictTypeId(), java.time.LocalDateTime.now());
        });
        baseline.run(null);
        TenantUtils.execute(0L, () -> assertEquals("角色类型", types.selectByType("system_role_type").getName()));
    }

    /** 旧库中带首尾空白的停用名称仍占用本租户名称，其他租户可使用。 */
    @Test
    void checkLegacyNamesWithinTenant() {
        DictTypeDO legacy = new DictTypeDO().setType("old_area").setName(" 区域　").setStatus(1);
        TenantUtils.execute(11L, () -> {
            types.insert(legacy);
            DictTypeSaveReqVO input = new DictTypeSaveReqVO().setType("area").setName("区域").setStatus(0);
            assertServiceException(() -> dictTypes.createDictType(input), DICT_TYPE_NAME_DUPLICATE);
            Long id = dictTypes.createDictType(input.setName("范围"));
            assertServiceException(() -> dictTypes.updateDictType(input.setId(id).setName("　区域 ")),
                    DICT_TYPE_NAME_DUPLICATE);
            dictTypes.updateDictType(input.setId(legacy.getDictTypeId()).setType("old_area").setName("区域"));
            assertEquals("区域", types.selectById(legacy.getDictTypeId()).getName());
        });
        TenantUtils.execute(12L, () -> assertNotNull(dictTypes.createDictType(
                new DictTypeSaveReqVO().setType("area").setName("区域").setStatus(0))));
    }

    /** 已有基线重新同步也要检查全角空格和制表符，不得替换原主键。 */
    @Test
    void rejectFullWidthNameOnSync() {
        baseline.run(null);
        Long originalId = TenantUtils.execute(0L, () -> types.selectByType("system_role_type").getDictTypeId());
        DictTypeDO legacy = new DictTypeDO().setType("old_role").setName("　角色类型\t").setStatus(1);
        TenantUtils.execute(11L, () -> types.insert(legacy));
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> baseline.run(null));
        assertTrue(error.getMessage().contains("11/" + legacy.getDictTypeId()));
        TenantUtils.execute(0L, () -> assertEquals(originalId, types.selectByType("system_role_type").getDictTypeId()));
    }
}
