package com.ruoyi.common.util.object;

import com.google.common.collect.ImmutableList;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.model.PageResult;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link PageUtils} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class PageUtilsTest {

    /**
     * 核对 buildPageResult 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildPageResult() {
        PageParam pageParam = new PageParam();
        pageParam.setPageSize(2);
        List<Integer> list = ImmutableList.of(1, 2, 3);

        // 调用并断言首页和末页
        PageResult<Integer> result = PageUtils.buildPageResult(pageParam, list);
        assertEquals(3L, result.getTotal());
        assertEquals(ImmutableList.of(1, 2), result.getList());
        pageParam.setPageNo(2);
        result = PageUtils.buildPageResult(pageParam, list);
        assertEquals(3L, result.getTotal());
        assertEquals(Collections.singletonList(3), result.getList());
        assertEquals(ImmutableList.of(1, 2, 3), list);
    }

    /**
     * 验证 buildPageResult 对空集合的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildPageResult_empty() {
        PageParam pageParam = new PageParam();
        assertEquals(0L, PageUtils.buildPageResult(pageParam, Collections.emptyList()).getTotal());
        assertTrue(PageUtils.buildPageResult(pageParam, null).getList().isEmpty());
    }

    /**
     * 验证 buildPageResult 在 pastLastPage 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildPageResult_pastLastPage() {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(Integer.MAX_VALUE);
        pageParam.setPageSize(200);

        PageResult<Integer> result = PageUtils.buildPageResult(pageParam, ImmutableList.of(1, 2, 3));

        assertEquals(3L, result.getTotal());
        assertTrue(result.getList().isEmpty());
    }

    /**
     * 核对 buildPageResult 在 noPagination 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildPageResult_noPagination() {
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(2);
        pageParam.setPageSize(PageParam.PAGE_SIZE_NONE);

        PageResult<Integer> result = PageUtils.buildPageResult(pageParam, ImmutableList.of(1, 2, 3));

        assertEquals(3L, result.getTotal());
        assertEquals(ImmutableList.of(1, 2, 3), result.getList());
    }

}
