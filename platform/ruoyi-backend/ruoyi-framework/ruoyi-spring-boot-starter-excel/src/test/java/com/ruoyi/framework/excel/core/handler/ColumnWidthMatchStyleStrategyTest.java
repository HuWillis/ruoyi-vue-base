package com.ruoyi.framework.excel.core.handler;

import cn.hutool.core.util.StrUtil;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ColumnWidthMatchStyleStrategy} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class ColumnWidthMatchStyleStrategyTest {

    /**
     * 验证 write 在 emptyChineseHeader 场景下的成立条件。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testWrite_emptyChineseHeader() throws Exception {
        try (XSSFWorkbook workbook = write(Collections.emptyList())) {
            // 断言：空列表导出的中文短表头也保留足够宽度
            assertEquals("标题", workbook.getSheetAt(0).getRow(0).getCell(0).getStringCellValue());
            assertTrue(workbook.getSheetAt(0).getColumnWidth(0) >= 8 * 256);
        }
    }

    /**
     * 验证 write 在 longestValue 场景下的成立条件。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testWrite_longestValue() throws Exception {
        TestRow row = new TestRow();
        row.setName("自动化测试工作项标题");

        try (XSSFWorkbook workbook = write(Collections.singletonList(row))) {
            // 断言：数据内容比表头长时继续扩展列宽
            assertTrue(workbook.getSheetAt(0).getColumnWidth(0) > 8 * 256);
            assertEquals(row.getName(), workbook.getSheetAt(0).getRow(1).getCell(0).getStringCellValue());
        }
    }

    /**
     * 核对 write 在 maxColumnWidth 场景下的返回值。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testWrite_maxColumnWidth() throws Exception {
        TestRow row = new TestRow();
        row.setName(StrUtil.repeat("测试", 100));

        try (XSSFWorkbook workbook = write(Collections.singletonList(row))) {
            // 断言：留白后仍不超过 Excel 的列宽上限
            assertEquals(255 * 256, workbook.getSheetAt(0).getColumnWidth(0));
        }
    }

    /**
     * 将测试数据写入目标输出流。
     *
     * @param rows 行
     * @return 可供检查列宽与单元格内容的工作簿
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private XSSFWorkbook write(List<TestRow> rows) throws Exception {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        FesodSheet.write(outputStream, TestRow.class)
                .registerWriteHandler(new ColumnWidthMatchStyleStrategy()).sheet().doWrite(rows);
        return new XSSFWorkbook(new ByteArrayInputStream(outputStream.toByteArray()));
    }

    /**
     * 供 ColumnWidthMatchStyleStrategyTest 验证行行为的测试类型。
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
        @ExcelProperty("标题")
        private String name;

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

}
