package com.ruoyi.system.dict.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.ArrayUtils;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.DictDataValidator;
import com.ruoyi.framework.excel.core.util.ExcelUtils;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dict.mapper.DictDataMapper;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import com.ruoyi.system.dict.model.vo.data.DictDataPageReqVO;
import com.ruoyi.system.dict.model.vo.data.DictDataSaveReqVO;
import com.ruoyi.system.permission.model.vo.role.RoleRespVO;
import jakarta.annotation.Resource;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static java.util.Collections.singletonList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 验证 DictDataServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({DictDataServiceImpl.class, DictDataApiImpl.class, DictCatalog.class})
public class DictDataServiceImplTest extends BaseDbUnitTest {

    /**
     * 字典数据服务。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataServiceImpl dictDataService;

    /**
     * 字典数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataMapper dictDataMapper;
    /**
     * 模拟字典类型服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private DictTypeService dictTypeService;

    /**
     * 逐项核对 getDictDataList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDictDataList() {
        DictDataDO dictDataDO01 = randomDictDataDO().setDictType("yunai").setSort(2)
                .setStatus(CommonStatusEnum.ENABLE.getStatus());
        dictDataMapper.insert(dictDataDO01);
        DictDataDO dictDataDO02 = randomDictDataDO().setDictType("yunai").setSort(1)
                .setStatus(CommonStatusEnum.ENABLE.getStatus());
        dictDataMapper.insert(dictDataDO02);
        DictDataDO dictDataDO03 = randomDictDataDO().setDictType("yunai").setSort(3)
                .setStatus(CommonStatusEnum.DISABLE.getStatus());
        dictDataMapper.insert(dictDataDO03);
        DictDataDO dictDataDO04 = randomDictDataDO().setDictType("yunai2").setSort(3)
                .setStatus(CommonStatusEnum.DISABLE.getStatus());
        dictDataMapper.insert(dictDataDO04);
        Integer status = CommonStatusEnum.ENABLE.getStatus();
        String dictType = "yunai";
        when(dictTypeService.getDictType(dictType)).thenReturn(randomDictTypeDO(dictType));

        List<DictDataDO> dictDataDOList = dictDataService.getDictDataList(status, dictType);
        assertEquals(2, dictDataDOList.size());
        assertPojoEquals(dictDataDO02, dictDataDOList.get(0));
        assertPojoEquals(dictDataDO01, dictDataDOList.get(1));
    }

    /**
     * 逐项核对 getDictDataPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDictDataPage() {
        DictDataDO dbDictData = randomPojo(DictDataDO.class, o -> { // 等会查询到
            o.setLabel("芋艿");
            o.setDictType("yunai");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        dictDataMapper.insert(dbDictData);
        // 测试 label 不匹配
        dictDataMapper.insert(cloneIgnoreId(dbDictData, o -> o.setLabel("艿")));
        // 测试 dictType 不匹配
        dictDataMapper.insert(cloneIgnoreId(dbDictData, o -> o.setDictType("nai")));
        // 测试 status 不匹配
        dictDataMapper.insert(cloneIgnoreId(dbDictData, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        DictDataPageReqVO reqVO = new DictDataPageReqVO();
        reqVO.setLabel("芋");
        reqVO.setDictType("yunai");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());

        PageResult<DictDataDO> pageResult = dictDataService.getDictDataPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbDictData, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getDictData 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDictData() {
        DictDataDO dbDictData = randomDictDataDO();
        dictDataMapper.insert(dbDictData);
        Long id = dbDictData.getDictDataId();

        DictDataDO dictData = dictDataService.getDictData(id);
        assertPojoEquals(dbDictData, dictData);
    }

    /**
     * 验证 createDictData 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateDictData_success() {
        DictDataSaveReqVO reqVO = randomPojo(DictDataSaveReqVO.class,
                o -> o.setStatus(randomCommonStatus()))
                .setId(null); // 防止 id 被赋值
        when(dictTypeService.lockDynamicType(eq(reqVO.getDictType()))).thenReturn(randomDictTypeDO(reqVO.getDictType()));

        Long dictDataId = dictDataService.createDictData(reqVO);
        assertNotNull(dictDataId);
        DictDataDO dictData = dictDataMapper.selectById(dictDataId);
        assertPojoEquals(reqVO, dictData, "id");
    }

    /**
     * 验证 updateDictData 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateDictData_success() {
        DictDataDO dbDictData = randomDictDataDO();
        dictDataMapper.insert(dbDictData);// @Sql: 先插入出一条存在的数据
        DictDataSaveReqVO reqVO = randomPojo(DictDataSaveReqVO.class, o -> {
            o.setDictType(dbDictData.getDictType());
            o.setValue(dbDictData.getValue());
            o.setId(dbDictData.getDictDataId()); // 设置更新的 ID
            o.setStatus(randomCommonStatus());
        });
        // mock 方法，字典类型
        when(dictTypeService.lockDynamicType(eq(reqVO.getDictType()))).thenReturn(randomDictTypeDO(reqVO.getDictType()));

        dictDataService.updateDictData(reqVO);
        DictDataDO dictData = dictDataMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, dictData);
    }

    /**
     * 验证 deleteDictData 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDictData_success() {
        DictDataDO dbDictData = randomDictDataDO();
        dictDataMapper.insert(dbDictData);// @Sql: 先插入出一条存在的数据
        Long id = dbDictData.getDictDataId();

        dictDataService.deleteDictData(id);
        assertNull(dictDataMapper.selectById(id));
    }

    /**
     * 验证 validateDictDataExists 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataExists_success() {
        DictDataDO dbDictData = randomDictDataDO();
        dictDataMapper.insert(dbDictData);// @Sql: 先插入出一条存在的数据

        // 调用成功
        dictDataService.validateDictDataExists(dbDictData.getDictDataId());
    }

    /**
     * 验证 validateDictDataExists 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataExists_notExists() {
        assertServiceException(() -> dictDataService.validateDictDataExists(randomLongId()), DICT_DATA_NOT_EXISTS);
    }

    /**
     * 验证 lockEnabledType 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testLockEnabledType_success() {
        String type = randomString();
        DictTypeDO parent = randomDictTypeDO(type);
        when(dictTypeService.lockDynamicType(type)).thenReturn(parent);
        assertSame(parent, dictDataService.lockEnabledType(type));
    }

    /**
     * 验证 lockEnabledType 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testLockEnabledType_notExists() {
        assertServiceException(() -> dictDataService.lockEnabledType(randomString()), DICT_TYPE_NOT_EXISTS);
    }

    /**
     * 验证 lockEnabledType 在 notEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testLockEnabledType_notEnable() {
        // mock 方法，数据类型被禁用
        String dictType = randomString();
        when(dictTypeService.lockDynamicType(dictType)).thenReturn(
                randomPojo(DictTypeDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));

        assertServiceException(() -> dictDataService.lockEnabledType(dictType), DICT_TYPE_NOT_ENABLE);
    }

    /**
     * 验证 validateDictDataValueUnique 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataValueUnique_success() {
        // 调用，成功
        dictDataService.validateDictDataValueUnique(randomLongId(), randomString(), randomString());
    }

    /**
     * 验证 validateDictDataValueUnique 在 valueDuplicateForCreate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataValueUnique_valueDuplicateForCreate() {
        String dictType = randomString();
        String value = randomString();
        dictDataMapper.insert(randomDictDataDO(o -> {
            o.setDictType(dictType);
            o.setValue(value);
        }));

        assertServiceException(() -> dictDataService.validateDictDataValueUnique(null, dictType, value),
                DICT_DATA_VALUE_DUPLICATE);
    }

    /**
     * 验证 validateDictDataValueUnique 在 valueDuplicateForUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataValueUnique_valueDuplicateForUpdate() {
        Long id = randomLongId();
        String dictType = randomString();
        String value = randomString();
        dictDataMapper.insert(randomDictDataDO(o -> {
            o.setDictType(dictType);
            o.setValue(value);
        }));

        assertServiceException(() -> dictDataService.validateDictDataValueUnique(id, dictType, value),
                DICT_DATA_VALUE_DUPLICATE);
    }

    /**
     * 核对 getDictDataCountByDictType 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDictDataCountByDictType() {
        dictDataMapper.insert(randomDictDataDO(o -> o.setDictType("yunai")));
        dictDataMapper.insert(randomDictDataDO(o -> o.setDictType("tudou")));
        dictDataMapper.insert(randomDictDataDO(o -> o.setDictType("yunai")));
        String dictType = "yunai";

        long count = dictDataService.getDictDataCountByDictType(dictType);
        assertEquals(2L, count);
    }

    /**
     * 验证 validateDictDataList 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataList_success() {
        DictDataDO dictDataDO = randomDictDataDO().setStatus(CommonStatusEnum.ENABLE.getStatus());
        dictDataMapper.insert(dictDataDO);
        String dictType = dictDataDO.getDictType();
        when(dictTypeService.getDictType(dictType)).thenReturn(randomDictTypeDO(dictType));
        List<String> values = singletonList(dictDataDO.getValue());

        // 调用，无需断言
        dictDataService.validateDictDataList(dictType, values);
    }

    /**
     * 验证 validateDictDataList 在 notFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataList_notFound() {
        String dictType = randomString();
        List<String> values = singletonList(randomString());

        assertServiceException(() -> dictDataService.validateDictDataList(dictType, values), DICT_DATA_NOT_EXISTS);
    }

    /**
     * 验证 validateDictDataList 在 notEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataList_notEnable() {
        DictDataDO dictDataDO = randomDictDataDO().setStatus(CommonStatusEnum.DISABLE.getStatus());
        dictDataMapper.insert(dictDataDO);
        String dictType = dictDataDO.getDictType();
        when(dictTypeService.getDictType(dictType)).thenReturn(randomDictTypeDO(dictType));
        List<String> values = singletonList(dictDataDO.getValue());

        assertServiceException(() -> dictDataService.validateDictDataList(dictType, values),
                DICT_DATA_NOT_ENABLE, dictDataDO.getLabel());
    }

    /**
     * 核对 getDictData 在 dictType 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDictData_dictType() {
        DictDataDO dictDataDO = randomDictDataDO().setDictType("yunai").setValue("1");
        dictDataMapper.insert(dictDataDO);
        DictDataDO dictDataDO02 = randomDictDataDO().setDictType("yunai").setValue("2");
        dictDataMapper.insert(dictDataDO02);
        String dictType = "yunai";
        when(dictTypeService.getDictType(dictType)).thenReturn(randomDictTypeDO(dictType));
        String value = "1";

        DictDataDO dbDictData = dictDataService.getDictData(dictType, value);
        assertEquals(dictDataDO, dbDictData);
    }

    /**
     * 核对 parseDictData 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testParseDictData() {
        DictDataDO dictDataDO = randomDictDataDO().setDictType("yunai").setLabel("1").setStatus(0);
        dictDataMapper.insert(dictDataDO);
        DictDataDO dictDataDO02 = randomDictDataDO().setDictType("yunai").setLabel("2");
        dictDataMapper.insert(dictDataDO02);
        String dictType = "yunai";
        when(dictTypeService.getDictType(dictType)).thenReturn(randomDictTypeDO(dictType));
        String label = "1";

        DictDataDO dbDictData = dictDataService.parseDictData(dictType, label);
        assertEquals(dictDataDO, dbDictData);
    }

    // ========== 随机对象 ==========

    /**
     * 为测试构造字典数据对象。
     *
     * @param consumers 消费者集合
     * @return 字典数据表
     * @since 1.0.0
     */
    @SafeVarargs
    private static DictDataDO randomDictDataDO(Consumer<DictDataDO>... consumers) {
        Consumer<DictDataDO> consumer = (o) -> {
            o.setStatus(randomCommonStatus()); // 保证 status 的范围
        };
        return randomPojo(DictDataDO.class, ArrayUtils.append(consumer, consumers));
    }

    /**
     * 生成一个有效的字典类型。
     *
     * @param type 字典类型
     * @return DictTypeDO 对象
     * @since 1.0.0
     */
    private static DictTypeDO randomDictTypeDO(String type) {
        return randomPojo(DictTypeDO.class, o -> {
            o.setType(type);
            o.setStatus(CommonStatusEnum.ENABLE.getStatus()); // 保证 status 是开启
        });
    }


    /**
     * 租户未定制的标准项必须同时支持页面、导出和写入校验。
     *
     * @since 1.0.0
     */
    @Test
    public void standardEntriesWithoutTenantRows() {
        List<DictDataDO> roles = dictDataService.getDictDataList(0, "system_role_type");
        assertEquals(2, roles.size());
        assertEquals("内置", roles.get(0).getLabel());
        assertEquals("自定义", dictDataService.getDictData("system_role_type", "2").getLabel());
        assertEquals("自定义", dictDataService.getDictDataListByDictType("system_role_type").get(1).getLabel());
        dictDataService.validateDictDataList("system_role_type", singletonList("2"));
        assertServiceException(() -> dictDataService.validateDictDataList("system_role_type", singletonList("3")),
                DICT_DATA_NOT_EXISTS);
    }

    /** 通过实际字典 SPI 检查角色导出的单元格。 */
    @Resource
    private DictDataApiImpl dictDataApi;

    /** 同批各类型只加载一次，停用、未知值仍报原业务错误。切换租户和重新导入均读取新状态。 */
    @Test
    void reuseDictionaryOnlyWithinImportAndTenant() {
        String first = "import_area";
        String second = "import_level";
        for (String type : Arrays.asList(first, second)) {
            dictDataMapper.insert(randomDictDataDO().setDictType(type).setValue("A").setStatus(0).setLabel("甲"));
            when(dictTypeService.getDictType(type)).thenReturn(randomDictTypeDO(type));
        }
        dictDataMapper.insert(randomDictDataDO().setDictType(first).setValue("B").setStatus(1).setLabel("乙"));
        TenantUtils.execute(11L, () -> {
            DictDataValidator batch = dictDataApi.forImport();
            for (int row = 0; row < 1000; row++) {
                batch.validateDictDataList(first, singletonList("A"));
                batch.validateDictDataList(second, singletonList("A"));
            }
            assertServiceException(() -> batch.validateDictDataList(first, singletonList("B")), DICT_DATA_NOT_ENABLE, "乙");
            assertServiceException(() -> batch.validateDictDataList(first, singletonList("C")), DICT_DATA_NOT_EXISTS);
            verify(dictTypeService).getDictType(first);
            verify(dictTypeService).getDictType(second);

            when(dictTypeService.getDictType(first)).thenReturn(randomDictTypeDO(first).setStatus(1));
            TenantUtils.execute(22L, () -> {
                assertServiceException(() -> batch.validateDictDataList(first, singletonList("A")), DICT_DATA_NOT_ENABLE, "甲");
            });
            TenantUtils.executeIgnore(() -> {
                assertServiceException(() -> batch.validateDictDataList(first, singletonList("A")), DICT_DATA_NOT_ENABLE, "甲");
            });
            batch.validateDictDataList(first, singletonList("A"));
            assertServiceException(() -> dictDataApi.forImport().validateDictDataList(first, singletonList("A")),
                    DICT_DATA_NOT_ENABLE, "甲");
            verify(dictTypeService, times(4)).getDictType(first);
        });
    }

    /** 字典类型仅在存在且启用时允许建立新绑定。 */
    @Test
    void validateNewTypeBinding() {
        DictTypeDO enabled = new DictTypeDO().setType("enabled").setStatus(0);
        when(dictTypeService.getDictType("enabled")).thenReturn(enabled);
        when(dictTypeService.getDictType("ENABLED")).thenReturn(enabled);
        when(dictTypeService.getDictType("disabled")).thenReturn(new DictTypeDO().setType("disabled").setStatus(1));
        assertServiceException(() -> dictDataApi.validateDictTypeEnabled("ENABLED"), DICT_TYPE_NOT_EXISTS);
        assertServiceException(() -> dictDataApi.validateDictTypeEnabled(" "), DICT_TYPE_NOT_EXISTS);
        dictDataApi.validateDictTypeEnabled("enabled");
        assertServiceException(() -> dictDataApi.validateDictTypeEnabled("disabled"), DICT_TYPE_NOT_ENABLE);
        assertServiceException(() -> dictDataApi.validateDictTypeEnabled("missing"), DICT_TYPE_NOT_EXISTS);
    }

    /**
     * 未改动字段继续继承标准值，列表、反查、校验和导出读取同一份展示差异。
     *
     * @since 1.0.0
     */
    @Test
    public void testRoleDisplayAndExport() throws Exception {
        DictDataCommonApi previous = (DictDataCommonApi) ReflectionTestUtils.getField(DictFrameworkUtils.class, "dictDataApi");
        DictFrameworkUtils.init(dictDataApi);
        try {
            TenantUtils.execute(11L, () -> {
                verifyRoleDisplayAndExport();
                return null;
            });
        } finally {
            DictFrameworkUtils.init(previous);
        }
    }

    /** 在已绑定的字典服务下写出工作簿并读取实际标签。 */
    private void verifyRoleDisplayAndExport() throws Exception {
        String type = "system_role_type";
        DictDataSaveReqVO request = new DictDataSaveReqVO().setDictType(type).setValue("2")
                .setSort(2).setLabel("租户角色").setColorType("primary").setCssClass("").setStatus(0);
        dictDataService.saveDisplay(request);
        DictDataDO diff = dictDataMapper.selectByDictTypeAndValue(type, "2");
        assertNull(diff.getSort());
        assertNull(diff.getColorType());
        assertEquals("租户角色", diff.getLabel());
        assertEquals("2", dictDataService.parseDictData(type, "租户角色").getValue());
        DictDataPageReqVO page = new DictDataPageReqVO().setDictType(type).setLabel("租户");
        assertEquals(1, dictDataService.getDictDataPage(page).getTotal());
        assertEquals("primary", dictDataService.getDictData(diff.getDictDataId()).getColorType());
        assertServiceException(() -> dictDataService.deleteDictDataList(singletonList(diff.getDictDataId())),
                DICT_CODE_READ_ONLY);
        assertServiceException(() -> dictDataService.createDictData(request), DICT_CODE_READ_ONLY);
        assertServiceException(() -> dictDataService.saveDisplay(request.setStatus(1)), DICT_CODE_READ_ONLY);
        request.setStatus(0);
        MockHttpServletResponse response = new MockHttpServletResponse();
        ExcelUtils.write(response, "角色.xls", "角色", RoleRespVO.class, singletonList(new RoleRespVO().setType(2)));
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(response.getContentAsByteArray()))) {
            assertEquals("角色类型", workbook.getSheetAt(0).getRow(0).getCell(5).getStringCellValue());
            assertEquals("租户角色", workbook.getSheetAt(0).getRow(1).getCell(5).getStringCellValue());
        }
        dictDataService.saveDisplay(request.setLabel("自定义").setSort(9));
        assertNull(dictDataMapper.selectByDictTypeAndValue(type, "2").getLabel());
        assertEquals(9, dictDataService.getDictData(type, "2").getSort());
        dictDataService.resetDisplay(type, "2");
        assertEquals(0, dictDataMapper.selectCountByDictType(type));
        assertEquals("自定义", DictFrameworkUtils.parseDictDataLabel(type, "2"));
        assertEquals(2, dictDataService.getDictData(type, "2").getSort());
    }

    /**
     * 未登记的旧数据可以展示，但不能变成新业务值。
     *
     * @since 1.0.0
     */
    @Test
    public void testHistoricalValue() {
        String type = "system_role_type";
        dictDataMapper.insert(new DictDataDO().setDictType(type).setValue("9").setLabel("旧角色").setStatus(0).setSort(3));
        assertEquals("旧角色", dictDataService.getDictData(type, "9").getLabel());
        assertEquals(2, dictDataService.getDictDataList(0, type).size());
        assertServiceException(() -> dictDataService.validateDictDataList(type, singletonList("9")),
                DICT_DATA_NOT_ENABLE, "旧角色");
        assertServiceException(() -> dictDataService.resetDisplay(type, "9"), DICT_CODE_READ_ONLY);
    }

    /**
     * 动态字典停用后保留回显，已删除的编码不能被重新赋义。
     *
     * @since 1.0.0
     */
    @Test
    public void testDynamicLifecycle() {
        String type = "delivery_kind";
        DictTypeDO definition = randomDictTypeDO(type).setStatus(0);
        when(dictTypeService.lockDynamicType(type)).thenReturn(definition);
        when(dictTypeService.getDictType(type)).thenReturn(definition);
        DictDataSaveReqVO request = new DictDataSaveReqVO().setDictType(type).setValue("1")
                .setLabel("自提").setStatus(0).setSort(1);
        Long id = dictDataService.createDictData(request);
        assertEquals("自提", dictDataService.getDictData(type, "1").getLabel());
        assertServiceException(() -> dictDataService.updateDictData(request.setId(id).setValue("2")), DICT_CODE_READ_ONLY);
        definition.setStatus(1);
        assertTrue(dictDataService.getDictDataList(0, type).isEmpty());
        assertEquals("自提", dictDataService.getDictData(type, "1").getLabel());
        definition.setStatus(0);
        dictDataService.deleteDictData(id);
        assertServiceException(() -> dictDataService.createDictData(request.setValue("1")), DICT_DATA_VALUE_DUPLICATE);
    }

    /**
     * 旧版短信登录使用 103，历史异常可以回显但不可再录入。
     *
     * @since 1.0.0
     */
    @Test
    public void testLegacyLoginCodes() {
        assertEquals("短信登录", dictDataService.getDictData("system_login_type", "103").getLabel());
        assertEquals("未知异常", dictDataService.getDictData("system_login_result", "100").getLabel());
        assertNull(dictDataService.parseDictData("system_login_result", "未知异常"));
        // 103 和历史 104 同名，按编码读取保留各自状态，按名称导入必须拒绝歧义。
        assertEquals(0, dictDataService.getDictData("system_login_type", "103").getStatus());
        assertEquals("短信登录", dictDataService.getDictData("system_login_type", "104").getLabel());
        assertEquals(1, dictDataService.getDictData("system_login_type", "104").getStatus());
        assertServiceException(() -> dictDataService.parseDictData("system_login_type", "短信登录"),
                DICT_LABEL_AMBIGUOUS);
    }

    /**
     * 跨越动态与标准结果边界时不重复、不漏项，导出与分页总数一致。
     *
     * @since 1.0.0
     */
    @Test
    public void testCombinedPage() {
        dictDataMapper.insert(new DictDataDO().setDictType("custom").setValue("a").setLabel("内置甲").setSort(1));
        dictDataMapper.insert(new DictDataDO().setDictType("custom").setValue("b").setLabel("内置乙").setSort(2));
        DictDataPageReqVO filter = new DictDataPageReqVO().setLabel("内置");
        filter.setPageSize(2);
        PageResult<DictDataDO> first = dictDataService.getDictDataPage(filter);
        assertEquals(2, first.getList().size());
        assertEquals("custom", first.getList().get(0).getDictType());
        filter.setPageNo(2);
        PageResult<DictDataDO> second = dictDataService.getDictDataPage(filter);
        assertTrue(second.getList().stream().anyMatch(row -> "system_role_type".equals(row.getDictType())));
        filter.setPageSize(com.ruoyi.common.model.PageParam.PAGE_SIZE_NONE);
        PageResult<DictDataDO> exported = dictDataService.getDictDataPage(filter);
        assertEquals(first.getTotal().intValue(), exported.getList().size());
        assertEquals(first.getTotal(), second.getTotal());
    }

    /**
     * 缺少动态类型时仍能回显历史标签，单类型和批量查询都不能把孤立记录当作可选项。
     *
     * @since 1.0.0
     */
    @Test
    public void testMissingDynamicType() {
        String type = "missing_parent";
        dictDataMapper.insert(randomDictDataDO(row -> row.setDictType(type).setStatus(0).setLabel("历史项").setValue("x")));
        assertEquals("历史项", dictDataService.getDictData(type, "x").getLabel());
        assertTrue(dictDataService.getDictDataList(0, type).isEmpty());
        assertTrue(dictDataService.getDictDataList(0, null).stream().noneMatch(row -> type.equals(row.getDictType())));
        assertServiceException(() -> dictDataService.validateDictDataList(type, Collections.singleton("x")),
                DICT_DATA_NOT_ENABLE, "历史项");
    }

    /**
     * 批量删除必须完整命中当前租户，重复编号仅处理一次。
     *
     * @since 1.0.0
     */
    @Test
    public void deleteOnlyCompleteSelection() {
        DictDataDO row = randomDictDataDO(o -> o.setDictType("delivery_area"));
        dictDataMapper.insert(row);
        Long id = row.getDictDataId();
        assertServiceException(() -> dictDataService.deleteDictDataList(Arrays.asList(id, id + 1)), DICT_DATA_NOT_EXISTS);
        assertNotNull(dictDataMapper.selectById(id));
        assertServiceException(() -> dictDataService.deleteDictDataList(Collections.emptyList()), DICT_DATA_NOT_EXISTS);
        dictDataService.deleteDictDataList(Arrays.asList(id, id));
        assertNull(dictDataMapper.selectById(id));
    }

    /**
     * 新编码不能依赖不可见的首尾空白与其他选项区分。
     *
     * @since 1.0.0
     */
    @Test
    public void rejectPaddedDynamicCodes() {
        String type = "delivery_kind";
        when(dictTypeService.lockDynamicType(type)).thenReturn(randomDictTypeDO(type).setStatus(0));
        DictDataSaveReqVO row = new DictDataSaveReqVO().setDictType(type).setLabel("自提").setStatus(0).setSort(1);
        for (String code : Arrays.asList(" A", "B　")) {
            ServiceException error = assertThrows(ServiceException.class, () -> dictDataService.createDictData(row.setValue(code)));
            assertTrue(error.getMessage().contains("首尾空白"));
        }
        assertEquals(0, dictDataMapper.selectCountByDictType(type));
    }

    /** 类型被并发停用后，等待锁的修改必须基于锁内状态判定。 */
    @Test
    void rejectUpdateAfterTypeDisabled() {
        String type = "priority";
        DictDataDO item = randomDictDataDO().setDictType(type).setValue("x").setLabel("原标签");
        dictDataMapper.insert(item);
        when(dictTypeService.getDictType(type)).thenReturn(randomDictTypeDO(type).setStatus(0));
        when(dictTypeService.lockDynamicType(type)).thenReturn(randomDictTypeDO(type).setStatus(1));
        DictDataSaveReqVO edit = new DictDataSaveReqVO().setId(item.getDictDataId()).setDictType(type)
                .setValue("x").setLabel("新标签").setStatus(0).setSort(1);
        assertServiceException(() -> dictDataService.updateDictData(edit), DICT_TYPE_NOT_ENABLE);
        assertEquals("原标签", dictDataMapper.selectById(item.getDictDataId()).getLabel());
    }

    /** 空白展示不能写入，也不能将历史空白标签作为反查键。 */
    @Test
    void rejectBlankLabels() {
        String type = "priority";
        when(dictTypeService.lockDynamicType(type)).thenReturn(randomDictTypeDO(type).setStatus(0));
        DictDataSaveReqVO row = new DictDataSaveReqVO().setDictType(type).setValue("a")
                .setLabel("　").setStatus(0).setSort(1);
        assertThrows(ServiceException.class, () -> dictDataService.createDictData(row));
        assertEquals(0, dictDataMapper.selectCountByDictType(type));
        Long id = dictDataService.createDictData(row.setLabel("原标签"));
        assertThrows(ServiceException.class, () -> dictDataService.updateDictData(row.setId(id).setLabel("　")));
        assertEquals("原标签", dictDataMapper.selectById(id).getLabel());
        DictDataSaveReqVO display = new DictDataSaveReqVO().setDictType("system_role_type").setValue("2")
                .setLabel("　").setSort(2).setStatus(0);
        assertTrue(assertThrows(ServiceException.class, () -> dictDataService.saveDisplay(display))
                .getMessage().contains("标签不能为空"));
        assertNull(dictDataService.parseDictData(type, "　"));
    }

    /** 模拟 MySQL 对旧拼写的等价匹配，验证全量列表不会将旧项误判为停用。 */
    @Test
    void groupLegacyChildrenByParentCode() {
        DictTypeDO parent = randomDictTypeDO("area").setStatus(0);
        when(dictTypeService.getDictTypeList()).thenReturn(singletonList(parent));
        when(dictTypeService.getDictType("AREA")).thenReturn(parent);
        DictDataDO row = randomDictDataDO().setDictType("AREA").setStatus(0).setValue("east");
        dictDataMapper.insert(row);
        assertTrue(dictDataService.getDictDataList(0, null).stream()
                .anyMatch(item -> "area".equals(item.getDictType()) && "east".equals(item.getValue())));
        assertEquals("area", dictDataService.getDictData(row.getDictDataId()).getDictType());
        parent.setStatus(1);
        // 项本身启用，管理页按项筛选。父级停用只影响选择，不能改变管理页的状态。
        DictDataPageReqVO page = new DictDataPageReqVO().setDictType("AREA").setStatus(0);
        DictDataDO filtered = dictDataService.getDictDataPage(page).getList().get(0);
        assertEquals("area", filtered.getDictType());
        assertEquals(0, filtered.getStatus());
        page.setDictType(null);
        assertEquals("area", dictDataService.getDictDataPage(page).getList().get(0).getDictType());
        page.setPageSize(com.ruoyi.common.model.PageParam.PAGE_SIZE_NONE);
        assertEquals("area", dictDataService.getDictDataPage(page).getList().get(0).getDictType());
        assertTrue(dictDataService.getDictDataList(0, null).stream()
                .noneMatch(item -> row.getDictDataId().equals(item.getDictDataId())));
    }
}
