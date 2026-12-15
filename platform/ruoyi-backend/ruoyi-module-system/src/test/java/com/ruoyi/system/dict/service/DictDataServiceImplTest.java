package com.ruoyi.system.dict.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.ArrayUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dict.model.vo.data.DictDataPageReqVO;
import com.ruoyi.system.dict.model.vo.data.DictDataSaveReqVO;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import com.ruoyi.system.dict.mapper.DictDataMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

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
import static org.mockito.Mockito.when;

/**
 * 验证 DictDataServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(DictDataServiceImpl.class)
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
        when(dictTypeService.getDictType(eq(reqVO.getDictType()))).thenReturn(randomDictTypeDO(reqVO.getDictType()));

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
            o.setId(dbDictData.getDictDataId()); // 设置更新的 ID
            o.setStatus(randomCommonStatus());
        });
        // mock 方法，字典类型
        when(dictTypeService.getDictType(eq(reqVO.getDictType()))).thenReturn(randomDictTypeDO(reqVO.getDictType()));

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
     * 验证 validateDictTypeExists 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictTypeExists_success() {
        // mock 方法，数据类型被禁用
        String type = randomString();
        when(dictTypeService.getDictType(eq(type))).thenReturn(randomDictTypeDO(type));

        // 调用, 成功
        dictDataService.validateDictTypeExists(type);
    }

    /**
     * 验证 validateDictTypeExists 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictTypeExists_notExists() {
        assertServiceException(() -> dictDataService.validateDictTypeExists(randomString()), DICT_TYPE_NOT_EXISTS);
    }

    /**
     * 验证 validateDictTypeExists 在 notEnable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictTypeExists_notEnable() {
        // mock 方法，数据类型被禁用
        String dictType = randomString();
        when(dictTypeService.getDictType(eq(dictType))).thenReturn(
                randomPojo(DictTypeDO.class, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));

        assertServiceException(() -> dictDataService.validateDictTypeExists(dictType), DICT_TYPE_NOT_ENABLE);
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
        DictDataDO dictDataDO = randomDictDataDO().setDictType("yunai").setLabel("1");
        dictDataMapper.insert(dictDataDO);
        DictDataDO dictDataDO02 = randomDictDataDO().setDictType("yunai").setLabel("2");
        dictDataMapper.insert(dictDataDO02);
        String dictType = "yunai";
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

}
