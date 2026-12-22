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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

    /**
     * 租户的标签变更不得清空其他租户或其他字典的索引。
     *
     * @since 1.0.0
     */
    @Test
    public void invalidateOnlyChangedType() {
        when(dictDataApi.getDictTenantId()).thenReturn(11L);
        when(dictDataApi.getDictDataList("state")).thenReturn(
                ListUtil.of(new DictDataRespDTO().setValue("1").setLabel("原标签").setStatus(0)));
        assertEquals("原标签", DictFrameworkUtils.parseDictDataLabel("state", "1"));
        when(dictDataApi.getDictTenantId()).thenReturn(22L);
        assertEquals("原标签", DictFrameworkUtils.parseDictDataLabel("state", "1"));
        when(dictDataApi.getDictDataList("state")).thenReturn(
                ListUtil.of(new DictDataRespDTO().setValue("1").setLabel("新标签").setStatus(0)));
        DictFrameworkUtils.invalidate("other");
        assertEquals("原标签", DictFrameworkUtils.parseDictDataLabel("state", "1"));
        DictFrameworkUtils.invalidate("STATE");
        assertEquals("新标签", DictFrameworkUtils.parseDictDataLabel("state", "1"));
        when(dictDataApi.getDictTenantId()).thenReturn(11L);
        assertEquals("原标签", DictFrameworkUtils.parseDictDataLabel("state", "1"));
    }

    /**
     * 存量类型可能只有前导空格不同，缓存命中时也须按原始类型取值。
     *
     * @since 1.0.0
     */
    @Test
    public void keepLegacyKeysDistinct() {
        when(dictDataApi.getDictTenantId()).thenReturn(11L);
        when(dictDataApi.getDictDataList("price")).thenReturn(
                ListUtil.of(new DictDataRespDTO().setValue("1").setLabel("普通").setStatus(0)));
        when(dictDataApi.getDictDataList(" price")).thenReturn(
                ListUtil.of(new DictDataRespDTO().setValue("1").setLabel("紧急").setStatus(0)));
        assertEquals("普通", DictFrameworkUtils.parseDictDataLabel("price", "1"));
        assertEquals("紧急", DictFrameworkUtils.parseDictDataLabel(" price", "1"));
        assertEquals("普通", DictFrameworkUtils.parseDictDataLabel("price", "1"));
    }

    /** 提交后失效时，已获取旧标签的首次导出不能再污染下一次导出。 */
    @Test
    void invalidateDuringInitialLoad() throws Exception {
        CountDownLatch read = new CountDownLatch(1);
        CountDownLatch resume = new CountDownLatch(1);
        AtomicReference<String> label = new AtomicReference<>("旧标签");
        when(dictDataApi.getDictTenantId()).thenReturn(11L);
        when(dictDataApi.getDictDataList("state")).thenAnswer(invocation -> {
            String snapshot = label.get();
            read.countDown();
            assertTrue(resume.await(5, TimeUnit.SECONDS));
            return ListUtil.of(new DictDataRespDTO().setValue("1").setLabel(snapshot).setStatus(0));
        });
        CompletableFuture<String> first = CompletableFuture.supplyAsync(() ->
                DictFrameworkUtils.parseDictDataLabel("state", "1"));
        try {
            assertTrue(read.await(5, TimeUnit.SECONDS));
            label.set("新标签");
            DictFrameworkUtils.invalidate("state");
        } finally {
            resume.countDown();
        }
        assertEquals("旧标签", first.get(5, TimeUnit.SECONDS));
        assertEquals("新标签", DictFrameworkUtils.parseDictDataLabel("state", "1"));
        assertEquals("新标签", DictFrameworkUtils.withImportSnapshot(() ->
                DictFrameworkUtils.parseDictDataLabel("state", "1")));
    }
}
