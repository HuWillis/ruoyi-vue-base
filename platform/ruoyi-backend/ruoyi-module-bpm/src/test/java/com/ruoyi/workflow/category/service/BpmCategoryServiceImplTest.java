package com.ruoyi.workflow.category.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.workflow.category.model.vo.BpmCategoryPageReqVO;
import com.ruoyi.workflow.category.model.vo.BpmCategorySaveReqVO;
import com.ruoyi.workflow.category.model.entity.BpmCategoryDO;
import com.ruoyi.workflow.category.mapper.BpmCategoryMapper;
import com.ruoyi.workflow.category.service.BpmCategoryServiceImpl;
import com.ruoyi.workflow.model.service.BpmModelService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.CATEGORY_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link BpmCategoryServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(BpmCategoryServiceImpl.class)
public class BpmCategoryServiceImplTest extends BaseDbUnitTest {

    /**
     * 分类服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmCategoryServiceImpl categoryService;

    /**
     * 模拟流程模型接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private BpmModelService modelService;

    /**
     * BPM 流程分类数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmCategoryMapper categoryMapper;

    /**
     * 验证 createCategory 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateCategory_success() {
        BpmCategorySaveReqVO createReqVO = randomPojo(BpmCategorySaveReqVO.class).setId(null)
                .setStatus(randomCommonStatus());

        Long categoryId = categoryService.createCategory(createReqVO);
        assertNotNull(categoryId);
        BpmCategoryDO category = categoryMapper.selectById(categoryId);
        assertPojoEquals(createReqVO, category, "id");
    }

    /**
     * 验证 updateCategory 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateCategory_success() {
        BpmCategoryDO dbCategory = randomPojo(BpmCategoryDO.class);
        categoryMapper.insert(dbCategory);// @Sql: 先插入出一条存在的数据
        BpmCategorySaveReqVO updateReqVO = randomPojo(BpmCategorySaveReqVO.class, o -> {
            o.setId(dbCategory.getCategoryId()); // 设置更新的 ID
            o.setStatus(randomCommonStatus());
        });

        org.mockito.Mockito.when(modelService.getModelCountByCategory(dbCategory.getCode())).thenReturn(1L, 0L);
        org.junit.jupiter.api.Assertions.assertThrows(com.ruoyi.common.exception.ServiceException.class,
                () -> categoryService.updateCategory(updateReqVO));
        assertEquals(dbCategory.getCode(), categoryMapper.selectById(dbCategory.getCategoryId()).getCode());
        categoryService.updateCategory(updateReqVO);
        BpmCategoryDO category = categoryMapper.selectById(updateReqVO.getId()); // 获取最新的
        assertPojoEquals(updateReqVO, category);
    }

    /**
     * 验证 updateCategory 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateCategory_notExists() {
        BpmCategorySaveReqVO updateReqVO = randomPojo(BpmCategorySaveReqVO.class);

        assertServiceException(() -> categoryService.updateCategory(updateReqVO), CATEGORY_NOT_EXISTS);
    }

    /**
     * 验证 deleteCategory 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteCategory_success() {
        BpmCategoryDO dbCategory = randomPojo(BpmCategoryDO.class);
        categoryMapper.insert(dbCategory);// @Sql: 先插入出一条存在的数据
        Long id = dbCategory.getCategoryId();

        categoryService.deleteCategory(id);
       assertNull(categoryMapper.selectById(id));
    }

    /**
     * 验证 deleteCategory 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteCategory_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> categoryService.deleteCategory(id), CATEGORY_NOT_EXISTS);
    }

    /**
     * 逐项核对 getCategoryPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetCategoryPage() {
       BpmCategoryDO dbCategory = randomPojo(BpmCategoryDO.class, o -> { // 等会查询到
           o.setName("芋头");
           o.setCode("xiaodun");
           o.setStatus(CommonStatusEnum.ENABLE.getStatus());
           o.setCreateTime(buildTime(2023, 2, 2));
       });
       categoryMapper.insert(dbCategory);
       // 测试 name 不匹配
       categoryMapper.insert(cloneIgnoreId(dbCategory, o -> o.setName("小盾")));
       // 测试 code 不匹配
       categoryMapper.insert(cloneIgnoreId(dbCategory, o -> o.setCode("tudou")));
       // 测试 status 不匹配
       categoryMapper.insert(cloneIgnoreId(dbCategory, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
       // 测试 createTime 不匹配
       categoryMapper.insert(cloneIgnoreId(dbCategory, o -> o.setCreateTime(buildTime(2024, 2, 2))));
       BpmCategoryPageReqVO reqVO = new BpmCategoryPageReqVO();
       reqVO.setName("芋");
       reqVO.setCode("xiao");
       reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
       reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

       PageResult<BpmCategoryDO> pageResult = categoryService.getCategoryPage(reqVO);
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbCategory, pageResult.getList().get(0));
    }

}
