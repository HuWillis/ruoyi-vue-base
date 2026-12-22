package com.ruoyi.system.dict.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.ArrayUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dict.mapper.DictDataMapper;
import com.ruoyi.system.dict.mapper.DictTypeMapper;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import com.ruoyi.system.dict.model.vo.type.DictTypePageReqVO;
import com.ruoyi.system.dict.model.vo.type.DictTypeSaveReqVO;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证 DictTypeServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({DictTypeServiceImpl.class, DictCatalog.class})
public class DictTypeServiceImplTest extends BaseDbUnitTest {

    /**
     * 字典类型服务。
     *
     * @since 1.0.0
     */
    @Resource
    private DictTypeServiceImpl dictTypeService;

    /**
     * 字典类型数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictTypeMapper dictTypeMapper;
    /**
     * 直接查询关联数据，验证删除保护。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataMapper dictDataMapper;

    /**
     * 逐项核对 getDictTypePage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDictTypePage() {
       DictTypeDO dbDictType = randomPojo(DictTypeDO.class, o -> { // 等会查询到
           o.setName("yunai");
           o.setType("芋艿");
           o.setStatus(CommonStatusEnum.ENABLE.getStatus());
           o.setCreateTime(buildTime(2021, 1, 15));
       });
       dictTypeMapper.insert(dbDictType);
       // 测试 name 不匹配
       dictTypeMapper.insert(cloneIgnoreId(dbDictType, o -> o.setName("tudou")));
       // 测试 type 不匹配
       dictTypeMapper.insert(cloneIgnoreId(dbDictType, o -> o.setType("土豆")));
       // 测试 status 不匹配
       dictTypeMapper.insert(cloneIgnoreId(dbDictType, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
       // 测试 createTime 不匹配
       dictTypeMapper.insert(cloneIgnoreId(dbDictType, o -> o.setCreateTime(buildTime(2021, 1, 1))));
       DictTypePageReqVO reqVO = new DictTypePageReqVO();
       reqVO.setName("nai");
       reqVO.setType("艿");
       reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
       reqVO.setCreateTime(buildBetweenTime(2021, 1, 10, 2021, 1, 20));

       PageResult<DictTypeDO> pageResult = dictTypeService.getDictTypePage(reqVO);
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbDictType, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getDictType 在 id 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDictType_id() {
        DictTypeDO dbDictType = randomDictTypeDO();
        dictTypeMapper.insert(dbDictType);
        Long id = dbDictType.getDictTypeId();

        DictTypeDO dictType = dictTypeService.getDictType(id);
        assertNotNull(dictType);
        assertPojoEquals(dbDictType, dictType);
    }

    /**
     * 逐项核对 getDictType 在 type 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDictType_type() {
        DictTypeDO dbDictType = randomDictTypeDO();
        dictTypeMapper.insert(dbDictType);
        String type = dbDictType.getType();

        DictTypeDO dictType = dictTypeService.getDictType(type);
        assertNotNull(dictType);
        assertPojoEquals(dbDictType, dictType);
    }

    /**
     * 验证 createDictType 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateDictType_success() {
        DictTypeSaveReqVO reqVO = randomPojo(DictTypeSaveReqVO.class,
                o -> o.setStatus(randomEle(CommonStatusEnum.values()).getStatus()))
                .setType("custom_type").setId(null);

        Long dictTypeId = dictTypeService.createDictType(reqVO);
        assertNotNull(dictTypeId);
        DictTypeDO dictType = dictTypeMapper.selectById(dictTypeId);
        assertPojoEquals(reqVO, dictType, "id");
    }

    /**
     * 验证 updateDictType 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateDictType_success() {
        DictTypeDO dbDictType = randomDictTypeDO();
        dictTypeMapper.insert(dbDictType);// @Sql: 先插入出一条存在的数据
        DictTypeSaveReqVO reqVO = randomPojo(DictTypeSaveReqVO.class, o -> {
            o.setType(dbDictType.getType());
            o.setId(dbDictType.getDictTypeId()); // 设置更新的 ID
            o.setStatus(randomEle(CommonStatusEnum.values()).getStatus());
        });

        dictTypeService.updateDictType(reqVO);
        DictTypeDO dictType = dictTypeMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, dictType);
    }

    /**
     * 验证 deleteDictType 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDictType_success() {
        DictTypeDO dbDictType = randomDictTypeDO();
        dictTypeMapper.insert(dbDictType);// @Sql: 先插入出一条存在的数据
        Long id = dbDictType.getDictTypeId();

        dictTypeService.deleteDictType(id);
        assertNull(dictTypeMapper.selectById(id));
    }

    /**
     * 验证 deleteDictType 在 hasChildren 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteDictType_hasChildren() {
        DictTypeDO dbDictType = randomDictTypeDO();
        dictTypeMapper.insert(dbDictType);// @Sql: 先插入出一条存在的数据
        Long id = dbDictType.getDictTypeId();
        dictDataMapper.insert(new DictDataDO().setDictType(dbDictType.getType()).setLabel("选项").setValue("1").setSort(1));

        assertServiceException(() -> dictTypeService.deleteDictType(id), DICT_TYPE_HAS_CHILDREN);
    }

    /**
     * 逐项核对 getDictTypeList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDictTypeList() {
        DictTypeDO dictTypeDO01 = randomDictTypeDO();
        dictTypeMapper.insert(dictTypeDO01);
        DictTypeDO dictTypeDO02 = randomDictTypeDO();
        dictTypeMapper.insert(dictTypeDO02);

        List<DictTypeDO> dictTypeDOList = dictTypeService.getDictTypeList();
        assertEquals(2, dictTypeDOList.stream().filter(row -> row.getDictTypeId() != null).count());
        assertEquals(1, dictTypeDOList.stream().filter(row -> "system_role_type".equals(row.getType())).count());
        assertPojoEquals(dictTypeDO01, dictTypeDOList.get(0));
        assertPojoEquals(dictTypeDO02, dictTypeDOList.get(1));
    }

    /**
     * 验证 insert 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataExists_success() {
        DictTypeDO dbDictType = randomDictTypeDO();
        dictTypeMapper.insert(dbDictType);// @Sql: 先插入出一条存在的数据

        // 调用成功
        dictTypeService.validateDictTypeExists(dbDictType.getDictTypeId());
    }

    /**
     * 验证 validateDictTypeExists 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataExists_notExists() {
        assertServiceException(() -> dictTypeService.validateDictTypeExists(randomLongId()), DICT_TYPE_NOT_EXISTS);
    }

    /**
     * 验证 validateDictTypeUnique 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictTypeUnique_success() {
        // 调用，成功
        dictTypeService.validateDictTypeUnique(randomLongId(), randomString());
    }

    /**
     * 验证 validateDictTypeUnique 在 valueDuplicateForCreate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictTypeUnique_valueDuplicateForCreate() {
        String type = randomString();
        dictTypeMapper.insert(randomDictTypeDO(o -> o.setType(type)));

        assertServiceException(() -> dictTypeService.validateDictTypeUnique(null, type),
                DICT_TYPE_TYPE_DUPLICATE);
    }

    /**
     * 验证 validateDictTypeUnique 在 valueDuplicateForUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictTypeUnique_valueDuplicateForUpdate() {
        Long id = randomLongId();
        String type = randomString();
        dictTypeMapper.insert(randomDictTypeDO(o -> o.setType(type)));

        assertServiceException(() -> dictTypeService.validateDictTypeUnique(id, type),
                DICT_TYPE_TYPE_DUPLICATE);
    }

    /**
     * 验证 validateDictTypeNameUnique 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictTypNameUnique_success() {
        // 调用，成功
        dictTypeService.validateDictTypeNameUnique(randomLongId(), randomString());
    }

    /**
     * 验证 validateDictTypeNameUnique 在 nameDuplicateForCreate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictTypeNameUnique_nameDuplicateForCreate() {
        String name = randomString();
        dictTypeMapper.insert(randomDictTypeDO(o -> o.setName(name)));

        assertServiceException(() -> dictTypeService.validateDictTypeNameUnique(null, name),
                DICT_TYPE_NAME_DUPLICATE);
    }

    /**
     * 验证 validateDictTypeNameUnique 在 nameDuplicateForUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictTypeNameUnique_nameDuplicateForUpdate() {
        Long id = randomLongId();
        String name = randomString();
        dictTypeMapper.insert(randomDictTypeDO(o -> o.setName(name)));

        assertServiceException(() -> dictTypeService.validateDictTypeNameUnique(id, name),
                DICT_TYPE_NAME_DUPLICATE);
    }

    // ========== 随机对象 ==========

    /**
     * 为测试构造字典类型数据对象。
     *
     * @param consumers 消费者集合
     * @return 字典类型表
     * @since 1.0.0
     */
    @SafeVarargs
    private static DictTypeDO randomDictTypeDO(Consumer<DictTypeDO>... consumers) {
        Consumer<DictTypeDO> consumer = (o) -> {
            o.setStatus(randomEle(CommonStatusEnum.values()).getStatus()); // 保证 status 的范围
        };
        return randomPojo(DictTypeDO.class, ArrayUtils.append(consumer, consumers));
    }

    /**
     * 标准类型没有数据库主键，保留编码不能通过动态新增或改名占用。
     *
     * @since 1.0.0
     */
    @Test
    public void testCategoryAndReservedCode() {
        DictTypePageReqVO filter = new DictTypePageReqVO().setCategory("SYSTEM").setType("system_role_type");
        PageResult<DictTypeDO> page = dictTypeService.getDictTypePage(filter);
        assertEquals(1, page.getTotal());
        assertNull(page.getList().get(0).getDictTypeId());
        assertEquals(0, dictTypeService.getDictTypePage(filter.setCategory("DYNAMIC")).getTotal());
        DictTypeSaveReqVO request = new DictTypeSaveReqVO().setType("SYSTEM_ROLE_TYPE").setName("自建类型").setStatus(0);
        assertServiceException(() -> dictTypeService.createDictType(request), DICT_CODE_READ_ONLY);
        Long id = dictTypeService.createDictType(request.setType("custom_type"));
        assertServiceException(() -> dictTypeService.updateDictType(request.setId(id).setType("system_role_type")),
                DICT_CODE_READ_ONLY);
    }

    /**
     * 后一类型有子项时回滚前一类型的删除，清空后重复编号只删除一次。
     *
     * @since 1.0.0
     */
    @Test
    public void testBatchDeleteAtomic() {
        DictTypeDO first = randomDictTypeDO(o -> o.setDictTypeId(101L));
        DictTypeDO second = randomDictTypeDO(o -> o.setDictTypeId(102L));
        dictTypeMapper.insert(first);
        dictTypeMapper.insert(second);
        DictDataDO child = new DictDataDO().setDictType(second.getType()).setLabel("选项").setValue("1").setSort(1);
        dictDataMapper.insert(child);
        List<Long> ids = Arrays.asList(102L, 101L, 101L);
        assertServiceException(() -> dictTypeService.deleteDictTypeList(ids), DICT_TYPE_HAS_CHILDREN);
        assertNotNull(dictTypeMapper.selectById(101L));
        assertNotNull(dictTypeMapper.selectById(102L));

        dictDataMapper.deleteById(child.getDictDataId());
        dictTypeService.deleteDictTypeList(ids);
        assertNull(dictTypeMapper.selectById(101L));
        assertNull(dictTypeMapper.selectById(102L));
    }

    /**
     * 按类型定位的锁只返回仍存在的记录，不能锁到已删除的历史版本。
     *
     * @since 1.0.0
     */
    @Test
    @Transactional
    public void testLockDynamicType() {
        DictTypeDO row = randomDictTypeDO();
        dictTypeMapper.insert(row);
        assertEquals(row.getDictTypeId(), dictTypeService.lockDynamicType(row.getType()).getDictTypeId());
        dictTypeService.deleteDictType(row.getDictTypeId());
        assertNull(dictTypeService.lockDynamicType(row.getType()));
    }

    /**
     * 新增时约束编码，已有非规范编码仍可按原值维护名称。
     *
     * @since 1.0.0
     */
    @Test
    public void validateNewTypeOnly() {
        DictTypeSaveReqVO request = new DictTypeSaveReqVO().setName("配送区域").setStatus(0);
        for (String type : Arrays.asList(" area", "Area", "area/a", "area#x", "9area")) {
            assertEquals(400, assertThrows(ServiceException.class,
                    () -> dictTypeService.createDictType(request.setType(type))).getCode().intValue());
        }
        DictTypeDO legacy = randomDictTypeDO(o -> o.setType("area/a"));
        dictTypeMapper.insert(legacy);
        dictTypeService.updateDictType(request.setId(legacy.getDictTypeId()).setType(legacy.getType()));
        assertEquals("配送区域", dictTypeMapper.selectById(legacy.getDictTypeId()).getName());
    }

    /** 动态类型不能使用枚举已占用的名称，创建与修改共用此校验。 */
    @Test
    void rejectStandardName() {
        assertServiceException(() -> dictTypeService.validateDictTypeNameUnique(null, "角色类型"), DICT_TYPE_NAME_DUPLICATE);
        assertServiceException(() -> dictTypeService.validateDictTypeNameUnique(5L, " 角色类型 "), DICT_TYPE_NAME_DUPLICATE);
    }


    /** Unicode 换行符也属于数据库会去除的边界空白，不能让同名类型先保存后冲突。 */
    @Test
    void normalizeUnicodeWhitespaceBeforeWrite() {
        DictTypeSaveReqVO request = new DictTypeSaveReqVO().setType("custom_area").setStatus(0)
                .setName("\u0085角色类型");
        assertServiceException(() -> dictTypeService.createDictType(request), DICT_TYPE_NAME_DUPLICATE);
        Long id = dictTypeService.createDictType(request.setName("\u0085配送区域　"));
        assertEquals("配送区域", dictTypeMapper.selectById(id).getName());
    }
}
