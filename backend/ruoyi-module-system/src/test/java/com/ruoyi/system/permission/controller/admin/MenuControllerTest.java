package com.ruoyi.system.permission.controller.admin;

import com.ruoyi.common.model.CommonResult;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.system.permission.model.vo.menu.MenuListReqVO;
import com.ruoyi.system.permission.model.vo.menu.MenuRespVO;
import com.ruoyi.system.permission.model.entity.MenuDO;
import com.ruoyi.system.permission.service.MenuService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * {@link AdminMenuController} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class MenuControllerTest extends BaseMockitoUnitTest {

    /**
     * 菜单控制器。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private AdminMenuController menuController;

    /**
     * 模拟菜单服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private MenuService menuService;

    /**
     * 核对 getMenuList 在 filterByTenant 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMenuList_filterByTenant() {
        MenuListReqVO reqVO = new MenuListReqVO();
        // mock 方法：租户过滤后的菜单
        MenuDO menu1 = randomPojo(MenuDO.class, o -> o.setMenuId(1L).setSort(2));
        MenuDO menu2 = randomPojo(MenuDO.class, o -> o.setMenuId(2L).setSort(1));
        when(menuService.getMenuListByTenant(same(reqVO))).thenReturn(new ArrayList<>(Arrays.asList(menu1, menu2)));

        CommonResult<List<MenuRespVO>> result = menuController.getMenuList(reqVO);
        // 断言：按照 sort 排序，且只使用租户过滤后的菜单
        assertEquals(Arrays.asList(2L, 1L), convertList(result.getData(), MenuRespVO::getId));
        verify(menuService).getMenuListByTenant(same(reqVO));
        verify(menuService, never()).getMenuList(any(MenuListReqVO.class));
    }

}
