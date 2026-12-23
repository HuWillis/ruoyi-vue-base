package com.ruoyi.framework.excel.core.util;

import cn.hutool.core.collection.ListUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.excel.core.annotations.ExcelColumnSelect;
import com.ruoyi.framework.excel.core.convert.DictConvert;
import com.ruoyi.framework.excel.core.convert.MultiDictConvert;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import lombok.Data;
import lombok.experimental.Accessors;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link ExcelUtils} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class ExcelUtilsTest extends BaseMockitoUnitTest {

    /**
     * 字典类型。
     *
     * @since 1.0.0
     */
    private static final String DICT_TYPE = "test_status";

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
     * 字段未配置 converter 的 Long 编号，需要导出为文本，避免丢失精度。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testWrite_class() throws Exception {
        mockDictDatas();
        MockHttpServletResponse response = new MockHttpServletResponse();
        List<TestUser> list = Arrays.asList(
                new TestUser().setId(1981234567890123456L).setAge(18).setStatus(0),
                new TestUser().setId(Long.MAX_VALUE).setAge(20).setStatus(1));

        ExcelUtils.write(response, "用户.xls", "数据", TestUser.class, list);
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(response.getContentAsByteArray()))) {
            Sheet sheet = workbook.getSheet("数据");
            // 断言 Long 编号
            assertStringCell("1981234567890123456", sheet.getRow(1).getCell(0));
            assertStringCell("9223372036854775807", sheet.getRow(2).getCell(0));
            // 断言普通数值
            assertNumericCell(18, sheet.getRow(1).getCell(1));
            assertNumericCell(20, sheet.getRow(2).getCell(1));
            // 断言字典转换
            assertStringCell("开启", sheet.getRow(1).getCell(2));
            assertStringCell("关闭", sheet.getRow(2).getCell(2));
            // 断言下拉框
            assertNotNull(workbook.getSheet("字典sheet"));
            assertEquals(1, sheet.getDataValidations().size());
            // 断言列宽：19 位 Long 字符串，加上 2 个字符的留白
            assertEquals((19 + 2) * 256, sheet.getColumnWidth(0));
        }
    }

    /**
     * 验证 write 在 dynamicHead 场景下的处理行为。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testWrite_dynamicHead() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        List<List<String>> head = Arrays.asList(Collections.singletonList("编号"), Collections.singletonList("年龄"));
        List<List<Object>> list = Arrays.asList(
                Arrays.asList(1981234567890123456L, 18),
                Arrays.asList(Long.MAX_VALUE, 20));

        ExcelUtils.write(response, "用户.xls", "数据", head, list);
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(response.getContentAsByteArray()))) {
            Sheet sheet = workbook.getSheet("数据");
            assertStringCell("编号", sheet.getRow(0).getCell(0));
            // 断言 Long 编号
            assertStringCell("1981234567890123456", sheet.getRow(1).getCell(0));
            assertStringCell("9223372036854775807", sheet.getRow(2).getCell(0));
            // 断言普通数值
            assertNumericCell(18, sheet.getRow(1).getCell(1));
            assertNumericCell(20, sheet.getRow(2).getCell(1));
        }
    }

    /**
     * 核对 read 在 maxRowCount 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testRead_maxRowCount() throws Exception {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        FesodSheet.write(outputStream, TestRow.class).sheet().doWrite(Arrays.asList(
                new TestRow("员工一"), new TestRow("员工二"), new TestRow("员工三")));
        MockMultipartFile file = new MockMultipartFile(
                "file", "employees.xlsx", null, outputStream.toByteArray());

        List<TestRow> rows = ExcelUtils.read(file, TestRow.class, 2);

        assertEquals(2, rows.size());
        assertEquals("员工一", rows.get(0).getName());
        assertEquals("员工二", rows.get(1).getName());
    }

    /**
     * 模拟字典数据查询结果。
     *
     * @since 1.0.0
     */
    private void mockDictDatas() {
        List<DictDataRespDTO> dictDatas = ListUtil.of(
                randomPojo(DictDataRespDTO.class, o -> o.setStatus(0).setDictType(DICT_TYPE).setValue("0").setLabel("开启")),
                randomPojo(DictDataRespDTO.class, o -> o.setStatus(0).setDictType(DICT_TYPE).setValue("1").setLabel("关闭"))
        );
        when(dictDataApi.getDictDataList(eq(DICT_TYPE))).thenReturn(dictDatas);
    }

    /**
     * 核对字符串单元格。
     *
     * @param expected 预期结果
     * @param cell 单元格
     * @since 1.0.0
     */
    private static void assertStringCell(String expected, Cell cell) {
        assertEquals(CellType.STRING, cell.getCellType());
        assertEquals(expected, cell.getStringCellValue());
    }

    /**
     * 核对表格单元格的数值类型和内容。
     *
     * @param expected 预期结果
     * @param cell 单元格
     * @since 1.0.0
     */
    private static void assertNumericCell(double expected, Cell cell) {
        assertEquals(CellType.NUMERIC, cell.getCellType());
        assertEquals(expected, cell.getNumericCellValue());
    }

    /**
     * 供 ExcelUtilsTest 验证用户行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    @Accessors(chain = true)
    public static class TestUser {

        /**
         * 编号。
         *
         * @since 1.0.0
         */
        @ExcelProperty("编号")
        private Long id;

        /**
         * 年龄，单位为岁。
         *
         * @since 1.0.0
         */
        @ExcelProperty("年龄")
        private Integer age;

        /**
         * 状态。
         *
         * @since 1.0.0
         */
        @ExcelProperty(value = "状态", converter = DictConvert.class)
        @DictFormat(DICT_TYPE)
        @ExcelColumnSelect(dictType = DICT_TYPE)
        private Integer status;

    }

    /**
     * 供 ExcelUtilsTest 验证行行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    public static class TestRow {

        /**
         * 名称。
         *
         * @since 1.0.0
         */
        @ExcelProperty("姓名")
        private String name;

        /**
         * 创建 TestRow 实例。
         *
         * @since 1.0.0
         */
        public TestRow() {
        }

        /**
         * 创建 TestRow 实例并初始化名称。
         *
         * @param name 名称
         * @since 1.0.0
         */
        public TestRow(String name) {
            this.name = name;
        }

        /**
         * 读取当前对象的名称。
         *
         * @return 当前对象的名称
         * @since 1.0.0
         */
        public String getName() {
            return name;
        }

        /**
         * 设置对象名称。
         *
         * @param name 名称
         * @since 1.0.0
         */
        public void setName(String name) {
            this.name = name;
        }

    }

    /**
     * 两种文件格式均须区分空白和非法单元格，防止数字状态被当作未填写。
     *
     * @throws Exception 测试文件读写失败
     * @since 1.0.0
     */
    @Test
    public void testDictionaryInput() throws Exception {
        mockDictDatas();
        for (boolean xlsx : new boolean[]{true, false}) {
            assertEquals(1, ExcelUtils.read(statusFile(xlsx, " 关闭 "), TestUser.class).get(0).getStatus());
            assertNull(ExcelUtils.read(statusFile(xlsx, null), TestUser.class).get(0).getStatus());
            for (Object invalid : Arrays.asList(1, true, "1", "未知状态")) {
                MockMultipartFile file = statusFile(xlsx, invalid);
                ServiceException error = assertThrows(ServiceException.class, () -> ExcelUtils.read(file, TestUser.class));
                assertEquals(400, error.getCode());
                assertTrue(error.getMessage().contains("第 2 行第 3 列（状态）"), error.getMessage());
                assertThrows(ServiceException.class, () -> ExcelUtils.read(file, TestUser.class, 1));
            }
        }
    }

    /**
     * 保留单元格的真实数据类型，避免测试预先把数值转成文本。
     *
     * @param xlsx 为 true 时生成 XLSX，否则生成 XLS
     * @param value 原始单元格值
     * @return 可通过导入接口读取的工作簿
     * @throws Exception 文件读写失败
     * @since 1.0.0
     */
    private MockMultipartFile statusFile(boolean xlsx, Object value) throws Exception {
        try (Workbook book = xlsx ? new XSSFWorkbook() : new HSSFWorkbook()) {
            Sheet sheet = book.createSheet();
            sheet.createRow(0).createCell(2).setCellValue("状态");
            sheet.createRow(1).createCell(0).setCellValue("1");
            Cell cell = sheet.getRow(1).createCell(2);
            if (value instanceof Integer) {
                cell.setCellValue((Integer) value);
            } else if (value instanceof Boolean) {
                cell.setCellValue((Boolean) value);
            } else if (value != null) {
                cell.setCellValue((String) value);
            }
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            book.write(stream);
            return new MockMultipartFile("file", xlsx ? "status.xlsx" : "status.xls", null, stream.toByteArray());
        }
    }

    /**
     * 验证真实工作簿往返后，组合标签与两个独立选项仍能区分。
     *
     * @throws Exception 工作簿读写失败
     * @since 1.0.0
     */
    @Test
    public void roundTripMultiSelectWorkbook() throws Exception {
        when(dictDataApi.getDictDataList(DICT_TYPE)).thenReturn(ListUtil.of(
                new DictDataRespDTO().setValue("A").setLabel("华东、华南").setStatus(0),
                new DictDataRespDTO().setValue("B").setLabel("华东").setStatus(0),
                new DictDataRespDTO().setValue("C").setLabel("华南").setStatus(0)));
        List<RegionRow> rows = Arrays.asList(new RegionRow().setCodes("A"), new RegionRow().setCodes("B,C"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        ExcelUtils.write(response, "区域.xlsx", "区域", RegionRow.class, rows);
        MockMultipartFile file = new MockMultipartFile("file", "区域.xlsx", null, response.getContentAsByteArray());
        assertEquals(rows, ExcelUtils.read(file, RegionRow.class));
    }

    /** 旧标签可跨越带引号的选项边界，不能绕过停用校验或被拆成其他编码。 */
    @Test
    void rejectAmbiguousQuotedFragmentsInWorkbook() throws Exception {
        when(dictDataApi.getDictDataList(DICT_TYPE)).thenReturn(ListUtil.of(
                new DictDataRespDTO().setValue("B").setLabel("华东").setStatus(0),
                new DictDataRespDTO().setValue("C").setLabel("华北").setStatus(0),
                new DictDataRespDTO().setValue("D").setLabel("华东、\"华北\"").setStatus(1),
                new DictDataRespDTO().setValue("E").setLabel("甲、乙、丙、丁").setStatus(0),
                new DictDataRespDTO().setValue("F").setLabel("乙、丙").setStatus(1)));
        for (String text : Arrays.asList("华北、华东、\"华北\"", "华东、\"华北\"、华北",
                "华北， 华东、\"华北\"　,华东")) {
            MockMultipartFile file = regionFile(text);
            assertThrows(ServiceException.class, () -> ExcelUtils.read(file, RegionRow.class), text);
        }
        assertEquals("E,C", ExcelUtils.read(regionFile("\"甲、乙、丙、丁\"、华北"), RegionRow.class)
                .get(0).getCodes());
        assertEquals("B,C", ExcelUtils.read(regionFile("\"华东\"、\"华北\""), RegionRow.class).get(0).getCodes());
    }

    /** 直接写入旧格式单元格，避免新导出器预先转义输入。 */
    private MockMultipartFile regionFile(String text) {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        FesodSheet.write(stream).sheet().doWrite(Arrays.asList(
                Collections.singletonList("区域"), Collections.singletonList(text)));
        return new MockMultipartFile("file", "区域.xlsx", null, stream.toByteArray());
    }

    /**
     * 区域多选列。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    @Accessors(chain = true)
    public static class RegionRow {

        /** 按选择顺序保存的区域编码。 */
        @ExcelProperty(value = "区域", converter = MultiDictConvert.class)
        @DictFormat(DICT_TYPE)
        private String codes;
    }

    /**
     * 停用与启用标签重名时，导出的历史值不得被导入为另一编码。
     *
     * @throws Exception 测试工作簿读写失败
     * @since 1.0.0
     */
    @Test
    public void rejectHistoricalLabelCollision() throws Exception {
        when(dictDataApi.getDictDataList(DICT_TYPE)).thenReturn(ListUtil.of(
                new DictDataRespDTO().setValue("0").setLabel("未知").setStatus(1),
                new DictDataRespDTO().setValue("1").setLabel("未知").setStatus(0),
                new DictDataRespDTO().setValue("2").setLabel("　正常　").setStatus(0)));
        for (boolean xlsx : new boolean[]{true, false}) {
            MockMultipartFile file = statusFile(xlsx, DictFrameworkUtils.parseDictDataLabel(DICT_TYPE, "0"));
            ServiceException error = assertThrows(ServiceException.class, () -> ExcelUtils.read(file, TestUser.class));
            assertTrue(error.getMessage().contains("第 2 行第 3 列（状态）"), error.getMessage());
            assertEquals(2, ExcelUtils.read(statusFile(xlsx, " 正常 "), TestUser.class).get(0).getStatus());
        }
    }

    /**
     * 数组中的历史原始编码须按完整键查询，不得套用另一项的标签。
     *
     * @throws Exception 工作簿读写失败
     * @since 1.0.0
     */
    @Test
    public void preserveWhitespaceInArrayCodes() throws Exception {
        when(dictDataApi.getDictDataList(DICT_TYPE)).thenReturn(Arrays.asList(
                new DictDataRespDTO().setValue(" A").setLabel("甲区").setStatus(0),
                new DictDataRespDTO().setValue("A").setLabel("乙区").setStatus(0)));
        MockHttpServletResponse response = new MockHttpServletResponse();
        AreaRow row = new AreaRow().setCodes(new String[]{" A", "A"});
        ExcelUtils.write(response, "区域.xlsx", "区域", AreaRow.class, Collections.singletonList(row));
        MockMultipartFile file = new MockMultipartFile("file", response.getContentAsByteArray());
        assertEquals(Arrays.asList(" A", "A"), Arrays.asList(ExcelUtils.read(file, AreaRow.class).get(0).getCodes()));
    }

    /**
     * 保留历史编码的区域数组。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    @Accessors(chain = true)
    public static class AreaRow {

        /** 每项独立保存原始编码。 */
        @ExcelProperty(value = "区域", converter = MultiDictConvert.class)
        @DictFormat(DICT_TYPE)
        private String[] codes;
    }

    /**
     * 同一工作簿复用本次读取的索引，热缓存和失败文件都不能影响下一个文件。
     *
     * @throws Exception 工作簿读写失败
     * @since 1.0.0
     */
    @Test
    public void readFreshDictionaryOncePerFile() throws Exception {
        when(dictDataApi.getDictTenantId()).thenReturn(11L);
        DictDataRespDTO enabled = new DictDataRespDTO().setValue("0").setLabel("开启").setStatus(0);
        DictDataRespDTO renamed = new DictDataRespDTO().setValue("1").setLabel("开启").setStatus(0);
        when(dictDataApi.getDictDataList(DICT_TYPE)).thenReturn(Collections.singletonList(enabled))
                .thenReturn(Arrays.asList(enabled, renamed)).thenReturn(Collections.singletonList(renamed));
        TestUser user = new TestUser().setStatus(0);
        MockHttpServletResponse response = new MockHttpServletResponse();
        ExcelUtils.write(response, "状态.xlsx", "状态", TestUser.class, Arrays.asList(user, user));
        MockMultipartFile file = new MockMultipartFile("file", response.getContentAsByteArray());
        assertThrows(ServiceException.class, () -> ExcelUtils.read(file, TestUser.class));
        List<TestUser> rows = ExcelUtils.read(file, TestUser.class, 2);
        assertEquals(2, rows.size());
        assertEquals(1, rows.get(0).getStatus());
        assertEquals(1, rows.get(1).getStatus());
        assertEquals("0", DictFrameworkUtils.parseDictDataValue(DICT_TYPE, "开启"));
        verify(dictDataApi, times(3)).getDictDataList(DICT_TYPE);
    }

    /** 导入整数字段时，编码不能因前导零丢失或溢出而指向另一项。 */
    @Test
    void rejectLossyIntegerCodes() throws Exception {
        when(dictDataApi.getDictDataList(DICT_TYPE)).thenReturn(ListUtil.of(
                new DictDataRespDTO().setValue("001").setLabel("甲").setStatus(0),
                new DictDataRespDTO().setValue("1").setLabel("乙").setStatus(0),
                new DictDataRespDTO().setValue("4294967297").setLabel("丙").setStatus(0)));
        for (boolean xlsx : new boolean[]{true, false}) {
            for (String label : Arrays.asList("甲", "丙")) {
                MockMultipartFile file = statusFile(xlsx, label);
                ServiceException error = assertThrows(ServiceException.class,
                        () -> ExcelUtils.read(file, TestUser.class));
                assertTrue(error.getMessage().contains("第 2 行第 3 列（状态）"));
                assertTrue(error.getMessage().contains("编码"));
            }
            assertEquals(1, ExcelUtils.read(statusFile(xlsx, "乙"), TestUser.class).get(0).getStatus());
        }
    }
}
