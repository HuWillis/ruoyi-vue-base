package com.ruoyi.framework.excel.core.convert;

import cn.hutool.core.collection.ListUtil;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import org.apache.fesod.sheet.metadata.data.ReadCellData;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * {@link MultiDictConvert} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class MultiDictConvertTest extends BaseMockitoUnitTest {

    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    private static final String DICT_TYPE = "test_dict";

    /**
     * 模拟字典数据跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private DictDataCommonApi dictDataApi;

    /**
     * Excel 多值数据字典转换器。
     *
     * @since 1.0.0
     */
    private MultiDictConvert convert;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        convert = new MultiDictConvert();
        DictFrameworkUtils.init(dictDataApi);
        DictFrameworkUtils.clearCache();
    }

    /**
     * 核对 convertToExcelData 在 string 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToExcelData_string() throws NoSuchFieldException {
        mockDictDatas();

        WriteCellData<String> result = convert.convertToExcelData("1,2", mockContentProperty("stringValues"), null);
        assertEquals("男、女", result.getStringValue());
    }

    /**
     * 核对 convertToExcelData 在 single 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToExcelData_single() throws NoSuchFieldException {
        mockDictDatas();

        WriteCellData<String> result = convert.convertToExcelData("1", mockContentProperty("stringValues"), null);
        assertEquals("男", result.getStringValue());
    }

    /**
     * 核对 convertToExcelData 在 order 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToExcelData_order() throws NoSuchFieldException {
        mockDictDatas();

        WriteCellData<String> result = convert.convertToExcelData("2,1", mockContentProperty("stringValues"), null);
        assertEquals("女、男", result.getStringValue());
    }

    /**
     * 验证 convertToExcelData 对空值的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testConvertToExcelData_null() {
        WriteCellData<String> result = convert.convertToExcelData(null, null, null);
        assertEquals("", result.getStringValue());
    }

    /**
     * 核对 convertToExcelData 在 collection 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToExcelData_collection() throws NoSuchFieldException {
        mockDictDatas();

        WriteCellData<String> result = convert.convertToExcelData(ListUtil.of(1, 2),
                mockContentProperty("listValues"), null);
        assertEquals("男、女", result.getStringValue());
    }

    /**
     * 核对 convertToExcelData 在 array 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToExcelData_array() throws NoSuchFieldException {
        mockDictDatas();

        WriteCellData<String> result = convert.convertToExcelData(new int[]{1, 2},
                mockContentProperty("stringValues"), null);
        assertEquals("男、女", result.getStringValue());
    }

    /**
     * 核对 convertToExcelData 在 unknownValue 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToExcelData_unknownValue() throws NoSuchFieldException {
        mockDictDatas();

        WriteCellData<String> result = convert.convertToExcelData("1,3", mockContentProperty("stringValues"), null);
        assertEquals("", result.getStringValue());
    }

    /**
     * 核对 convertToJavaData 在 string 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToJavaData_string() throws NoSuchFieldException {
        mockDictDatas();

        Object result = convert.convertToJavaData(mockReadCellData("男、女"),
                mockContentProperty("stringValues"), null);
        assertEquals("1,2", result);
    }

    /**
     * 核对 convertToJavaData 在 single 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToJavaData_single() throws NoSuchFieldException {
        mockDictDatas();

        Object result = convert.convertToJavaData(mockReadCellData("男"),
                mockContentProperty("stringValues"), null);
        assertEquals("1", result);
    }

    /**
     * 核对 convertToJavaData 在 blank 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToJavaData_blank() throws NoSuchFieldException {
        Object result = convert.convertToJavaData(mockReadCellData(""),
                mockContentProperty("stringValues"), null);
        assertEquals("", result);
    }

    /**
     * 验证 convertToJavaData 在 blankList 场景下的成立条件。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToJavaData_blankList() throws NoSuchFieldException {
        Object result = convert.convertToJavaData(mockReadCellData(""),
                mockContentProperty("listValues"), null);
        assertTrue(result instanceof List);
        assertTrue(((List<?>) result).isEmpty());
    }

    /**
     * 验证 convertToJavaData 在 blankSet 场景下的成立条件。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToJavaData_blankSet() throws NoSuchFieldException {
        Object result = convert.convertToJavaData(mockReadCellData(""),
                mockContentProperty("setValues"), null);
        assertTrue(result instanceof LinkedHashSet);
        assertTrue(((Set<?>) result).isEmpty());
    }

    /**
     * 验证 convertToJavaData 在 blankArray 场景下的处理行为。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToJavaData_blankArray() throws NoSuchFieldException {
        Object result = convert.convertToJavaData(mockReadCellData(""),
                mockContentProperty("arrayValues"), null);
        assertArrayEquals(new Integer[0], (Integer[]) result);
    }

    /**
     * 核对 convertToJavaData 在 list 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testConvertToJavaData_list() throws NoSuchFieldException {
        mockDictDatas();

        Object result = convert.convertToJavaData(mockReadCellData("男、女"),
                mockContentProperty("listValues"), null);
        assertEquals(ListUtil.of(1, 2), (List<Integer>) result);
    }

    /**
     * 核对 convertToJavaData 在 set 场景下的返回值。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testConvertToJavaData_set() throws NoSuchFieldException {
        mockDictDatas();

        Object result = convert.convertToJavaData(mockReadCellData("男，女"),
                mockContentProperty("setValues"), null);
        assertEquals(new LinkedHashSet<>(Arrays.asList(1L, 2L)), (Set<Long>) result);
    }

    /**
     * 验证 convertToJavaData 在 hashSet 场景下的成立条件。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    @SuppressWarnings("SimplifiableAssertion")
    public void testConvertToJavaData_hashSet() throws NoSuchFieldException {
        mockDictDatas();

        Object result = convert.convertToJavaData(mockReadCellData("男，女"),
                mockContentProperty("hashSetValues"), null);
        assertTrue(result instanceof HashSet);
        assertEquals(new HashSet<>(Arrays.asList(1L, 2L)), result);
    }

    /**
     * 验证 convertToJavaData 在 array 场景下的处理行为。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToJavaData_array() throws NoSuchFieldException {
        mockDictDatas();

        Object result = convert.convertToJavaData(mockReadCellData("男,女"),
                mockContentProperty("arrayValues"), null);
        assertArrayEquals(new Integer[]{1, 2}, (Integer[]) result);
    }

    /**
     * 验证 convertToJavaData 在 unknownLabel 场景下的空值结果。
     *
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testConvertToJavaData_unknownLabel() throws NoSuchFieldException {
        mockDictDatas();

        Object result = convert.convertToJavaData(mockReadCellData("男、未知"),
                mockContentProperty("stringValues"), null);
        assertNull(result);
    }

    /**
     * 模拟字典数据查询结果。
     *
     * @since 1.0.0
     */
    private void mockDictDatas() {
        List<DictDataRespDTO> dictDatas = ListUtil.of(
                randomPojo(DictDataRespDTO.class, o -> o.setDictType(DICT_TYPE).setValue("1").setLabel("男")),
                randomPojo(DictDataRespDTO.class, o -> o.setDictType(DICT_TYPE).setValue("2").setLabel("女"))
        );
        when(dictDataApi.getDictDataList(eq(DICT_TYPE))).thenReturn(dictDatas);
    }

    /**
     * 构造读取单元格得到的数据。
     *
     * @param value 值
     * @return 按当前测试场景配置的 ReadCellData 模拟对象
     * @since 1.0.0
     */
    private static ReadCellData<?> mockReadCellData(String value) {
        ReadCellData<?> readCellData = mock(ReadCellData.class);
        when(readCellData.getStringValue()).thenReturn(value);
        return readCellData;
    }

    /**
     * 模拟内容属性。
     *
     * @param fieldName 字段名
     * @return 按当前测试场景配置的 ExcelContentProperty 模拟对象
     * @throws NoSuchFieldException 底层操作失败时抛出
     * @since 1.0.0
     */
    private static ExcelContentProperty mockContentProperty(String fieldName) throws NoSuchFieldException {
        Field field = TestExcelVO.class.getDeclaredField(fieldName);
        ExcelContentProperty contentProperty = mock(ExcelContentProperty.class);
        when(contentProperty.getField()).thenReturn(field);
        return contentProperty;
    }

    /**
     * 供 MultiDictConvertTest 验证Excel视图对象行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    static class TestExcelVO {

        /**
         * 字符串值。
         *
         * @since 1.0.0
         */
        @DictFormat(DICT_TYPE)
        private String stringValues;

        /**
         * 列表值。
         *
         * @since 1.0.0
         */
        @DictFormat(DICT_TYPE)
        private List<Integer> listValues;

        /**
         * 集合值。
         *
         * @since 1.0.0
         */
        @DictFormat(DICT_TYPE)
        private Set<Long> setValues;

        /**
         * 哈希集合值。
         *
         * @since 1.0.0
         */
        @DictFormat(DICT_TYPE)
        private HashSet<Long> hashSetValues;

        /**
         * 数组值。
         *
         * @since 1.0.0
         */
        @DictFormat(DICT_TYPE)
        private Integer[] arrayValues;

    }

}
