package com.ruoyi.framework.dict.core.util;

import cn.hutool.core.collection.ListUtil;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.List;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * {@link DictFrameworkUtils} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class DictFrameworkUtilsTest extends BaseMockitoUnitTest {

    /**
     * 模拟字典数据跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private DictDataCommonApi dictDataApi;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        DictFrameworkUtils.init(dictDataApi);
        DictFrameworkUtils.clearCache();
    }

    /**
     * 核对 parseDictDataLabel 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testParseDictDataLabel() {
        List<DictDataRespDTO> dictDatas = ListUtil.of(
                randomPojo(DictDataRespDTO.class, o -> o.setStatus(0).setDictType("animal").setValue("cat").setLabel("猫")),
                randomPojo(DictDataRespDTO.class, o -> o.setStatus(0).setDictType("animal").setValue("dog").setLabel("狗"))
        );
        when(dictDataApi.getDictDataList(eq("animal"))).thenReturn(dictDatas);

        // 断言返回值
        assertEquals("狗", DictFrameworkUtils.parseDictDataLabel("animal", "dog"));
    }

    /**
     * 核对 parseDictDataValue 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testParseDictDataValue() {
        List<DictDataRespDTO> dictDatas = ListUtil.of(
                randomPojo(DictDataRespDTO.class, o -> o.setStatus(0).setDictType("animal").setValue("cat").setLabel("猫")),
                randomPojo(DictDataRespDTO.class, o -> o.setStatus(0).setDictType("animal").setValue("dog").setLabel("狗"))
        );
        when(dictDataApi.getDictDataList(eq("animal"))).thenReturn(dictDatas);

        // 断言返回值
        assertEquals("dog", DictFrameworkUtils.parseDictDataValue("animal", "狗"));
    }

    /** 禁用值可读不可写，重复标签不能用于反查，租户缓存互相独立。 */
    @Test
    public void testTenantIndex() {
        when(dictDataApi.getDictTenantId()).thenReturn(11L);
        when(dictDataApi.getDictDataList("state")).thenReturn(ListUtil.of(
                new DictDataRespDTO().setValue("1").setLabel("申请").setStatus(0),
                new DictDataRespDTO().setValue("2").setLabel(" 申请 ").setStatus(0),
                new DictDataRespDTO().setValue("3").setLabel("已退役").setStatus(1)));
        assertEquals("已退役", DictFrameworkUtils.parseDictDataLabel("state", "3"));
        assertEquals(ListUtil.of("1", "2"), DictFrameworkUtils.getDictDataValueList("state"));
        assertNull(DictFrameworkUtils.parseDictDataValue("state", "已退役"));
        assertNull(DictFrameworkUtils.parseDictDataValue("state", "申请"));
        assertEquals(0, DictFrameworkUtils.getDictDataLabelList("state").size());
        when(dictDataApi.getDictTenantId()).thenReturn(22L);
        when(dictDataApi.getDictDataList("state")).thenReturn(ListUtil.of(
                new DictDataRespDTO().setValue("1").setLabel("提交").setStatus(0)));
        assertEquals("提交", DictFrameworkUtils.parseDictDataLabel("state", "1"));
        when(dictDataApi.getDictTenantId()).thenReturn(11L);
        assertEquals("申请", DictFrameworkUtils.parseDictDataLabel("state", "1"));
    }

}
