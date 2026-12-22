package com.ruoyi.system.dict.controller.app;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.security.core.LoginUser;
import com.ruoyi.framework.security.core.util.SecurityFrameworkUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.dict.model.vo.AppDictDataRespVO;
import com.ruoyi.system.dict.service.DictCatalog;
import com.ruoyi.system.dict.service.DictDataServiceImpl;
import com.ruoyi.system.dict.service.DictTypeServiceImpl;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 校验 App 字典的匿名访问范围及已登录查询。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import({AppDictDataController.class, DictCatalog.class, DictDataServiceImpl.class, DictTypeServiceImpl.class})
@TestPropertySource(properties = "ruoyi.dict.anonymous-types=common_status,system_user_sex")
class AppDictDataControllerTest extends BaseDbUnitTest {

    /** 使用实际控制器、字典服务和测试数据库。 */
    @Resource
    private AppDictDataController controller;

    /**
     * 空白类型不能退化成全量读取，匿名查询仅匹配显式配置的类型。
     *
     * @since 1.0.0
     */
    @Test
    void anonymousAccessRequiresExactMatch() {
        assertEquals(400, assertThrows(ServiceException.class,
                () -> controller.getDictDataListByType("　 ")).getCode().intValue());
        assertEquals(401, assertThrows(ServiceException.class,
                () -> controller.getDictDataListByType("system_role_type")).getCode().intValue());
        assertEquals(401, assertThrows(ServiceException.class,
                () -> controller.getDictDataListByType("COMMON_STATUS")).getCode().intValue());
        assertEquals(2, controller.getDictDataListByType("common_status").getData().size());
    }

    /**
     * 登录后可以读取非公开类型，平台主键不作为租户记录编号返回。
     *
     * @since 1.0.0
     */
    @Test
    void signedInUserReadsOneType() {
        try {
            SecurityFrameworkUtils.setLoginUser(new LoginUser().setId(1L), new MockHttpServletRequest());
            List<AppDictDataRespVO> rows = controller.getDictDataListByType("system_role_type").getData();
            assertEquals(2, rows.size());
            for (AppDictDataRespVO row : rows) {
                assertNull(row.getId());
                assertEquals("system_role_type", row.getDictType());
            }
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
