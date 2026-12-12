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
                randomPojo(DictDataRespDTO.class, o -> o.setDictType("animal").setValue("cat").setLabel("猫")),
                randomPojo(DictDataRespDTO.class, o -> o.setDictType("animal").setValue("dog").setLabel("狗"))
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
                randomPojo(DictDataRespDTO.class, o -> o.setDictType("animal").setValue("cat").setLabel("猫")),
                randomPojo(DictDataRespDTO.class, o -> o.setDictType("animal").setValue("dog").setLabel("狗"))
        );
        when(dictDataApi.getDictDataList(eq("animal"))).thenReturn(dictDatas);

        // 断言返回值
        assertEquals("dog", DictFrameworkUtils.parseDictDataValue("animal", "狗"));
    }

}
