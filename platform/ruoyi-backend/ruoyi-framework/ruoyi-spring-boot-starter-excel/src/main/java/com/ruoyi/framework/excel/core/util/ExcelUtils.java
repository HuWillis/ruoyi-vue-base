package com.ruoyi.framework.excel.core.util;

import com.ruoyi.common.exception.util.ServiceExceptionUtil;
import com.ruoyi.common.util.http.HttpUtils;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.excel.core.annotations.DictFormat;
import com.ruoyi.framework.excel.core.handler.ColumnWidthMatchStyleStrategy;
import com.ruoyi.framework.excel.core.handler.SelectSheetWriteHandler;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.context.AnalysisContext;
import org.apache.fesod.sheet.exception.ExcelDataConvertException;
import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.converters.longconverter.LongStringConverter;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.read.listener.ReadListener;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Excel 工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class ExcelUtils {

    /**
     * Long 转 String 的转换器，避免 Long 类型丢失精度。
     * <p>
     * 参考 <a href="https://t.zsxq.com/a0w1V">讨论记录</a> 帖子：Fesod 写入 xlsx 时，按 supportExcelTypeKey 为 null 查找全局转换器，
     * 所以需要返回 null，否则 registerConverter 的 LongStringConverter 不生效。关联 <a href="https://github.com/apache/fesod/issues/648">apache/fesod #648</a>
     *
     * @since 1.0.0
     */
    private static final Converter<Long> LONG_STRING_CONVERTER = new LongStringConverter() {

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        public CellDataTypeEnum supportExcelTypeKey() {
            return null;
        }

    };

    /**
     * 将列表以 Excel 响应给前端。
     *
     * @param <T> 泛型，保证 head 和 data 类型的一致性
     * @param response 响应
     * @param filename 文件名
     * @param sheetName Excel sheet 名
     * @param head Excel head 头
     * @param data 数据列表哦
     * @throws IOException 写入失败的情况
     * @since 1.0.0
     */
    public static <T> void write(HttpServletResponse response, String filename, String sheetName,
                                 Class<T> head, List<T> data) throws IOException {
        // 输出 Excel
        FesodSheet.write(response.getOutputStream(), head)
                .autoCloseStream(false) // 不要自动关闭，交给 Servlet 自己处理
                .registerWriteHandler(new ColumnWidthMatchStyleStrategy()) // 基于 column 长度，自动适配。最大 255 宽度
                .registerWriteHandler(new SelectSheetWriteHandler(head)) // 基于固定 sheet 实现下拉框
                .registerConverter(LONG_STRING_CONVERTER) // 避免 Long 类型丢失精度
                .sheet(sheetName).doWrite(data);
        // 设置 header 和 contentType。写在最后的原因是，避免报错时，响应 contentType 已经被修改了
        response.addHeader("Content-Disposition", "attachment;filename=" + HttpUtils.encodeUtf8(filename));
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
    }

    /**
     * 将动态表头和数据以 Excel 响应给前端。
     *
     * @param response 响应
     * @param filename 文件名
     * @param sheetName Excel sheet 名
     * @param head Excel head 头
     * @param data 数据列表
     * @throws IOException 写入失败的情况
     * @since 1.0.0
     */
    public static void write(HttpServletResponse response, String filename, String sheetName,
                             List<List<String>> head, List<List<Object>> data) throws IOException {
        // 输出 Excel
        FesodSheet.write(response.getOutputStream())
                .autoCloseStream(false) // 不要自动关闭，交给 Servlet 自己处理
                .registerWriteHandler(new ColumnWidthMatchStyleStrategy()) // 基于 column 长度，自动适配。最大 255 宽度
                .registerConverter(LONG_STRING_CONVERTER) // 避免 Long 类型丢失精度
                .head(head).sheet(sheetName).doWrite(data);
        // 设置 header 和 contentType。写在最后的原因是，避免报错时，响应 contentType 已经被修改了
        response.addHeader("Content-Disposition", "attachment;filename=" + HttpUtils.encodeUtf8(filename));
        response.setContentType("application/vnd.ms-excel;charset=UTF-8");
    }

    /**
     * 读取输入内容。
     *
     * @param <T> 数据类型
     * @param file 文件
     * @param head 表头信息
     * @return 匹配记录列表
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    public static <T> List<T> read(MultipartFile file, Class<T> head) throws IOException {
        if (file == null || file.isEmpty()) {
            return Collections.emptyList();
        }
        // 参考 https://t.zsxq.com/zM77F 帖子，增加 try 处理，兼容 windows 场景
        try (InputStream inputStream = file.getInputStream()) {
            return DictFrameworkUtils.withImportSnapshot(() -> FesodSheet.read(inputStream, head, null)
                    .autoCloseStream(false).doReadAllSync());
        } catch (ExcelDataConvertException ex) {
            throw importError(ex);
        }
    }

    /**
     * 读取指定数量以内的 Excel 数据，达到上限后停止继续解析。
     *
     * @param <T> 数据类型
     * @param file Excel 文件，可为空
     * @param head Excel 表头类型
     * @param maxRowCount 最大读取行数
     * @return Excel 数据
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    public static <T> List<T> read(MultipartFile file, Class<T> head, int maxRowCount) throws IOException {
        if (file == null || file.isEmpty()) {
            return Collections.emptyList();
        }
        if (maxRowCount <= 0) {
            throw new IllegalArgumentException("maxRowCount must be greater than 0");
        }
        List<T> rows = new ArrayList<>(Math.min(maxRowCount, 1024));
        try (InputStream inputStream = file.getInputStream()) {
            ReadListener<T> listener = new ReadListener<T>() {

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                public void invoke(T data, AnalysisContext context) {
                    rows.add(data);
                }

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    // 无需处理
                }

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                public boolean hasNext(AnalysisContext context) {
                    return rows.size() < maxRowCount;
                }

            };
            return DictFrameworkUtils.withImportSnapshot(() -> {
                FesodSheet.read(inputStream, head, listener).autoCloseStream(false).doReadAll();
                return rows;
            });
        } catch (ExcelDataConvertException ex) {
            throw importError(ex);
        }
    }

    /**
     * 读取动态表头 Excel 数据。
     *
     * @param file Excel 文件，可为空
     * @return 按列下标存储的行数据
     * @throws IOException 读取失败
     * @since 1.0.0
     */
    public static List<Map<Integer, String>> read(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return Collections.emptyList();
        }
        // 参考 https://t.zsxq.com/zM77F 帖子，增加 try 处理，兼容 windows 场景
        try (InputStream inputStream = file.getInputStream()) {
            return FesodSheet.read(inputStream)
                    .autoCloseStream(false) // 不要自动关闭，交给 Servlet 自己处理
                    .headRowNumber(1)
                    .sheet()
                    .doReadSync();
        }
    }

    /**
     * 字典输入错误用表头和从一开始的行列定位，响应中不返回单元格原文。
     *
     * @param ex Fesod 包装后的转换异常
     * @return 字典输入错误或原始转换异常
     * @since 1.0.0
     */
    private static RuntimeException importError(ExcelDataConvertException ex) {
        Field field = ex.getExcelContentProperty() == null ? null : ex.getExcelContentProperty().getField();
        if (field == null || !field.isAnnotationPresent(DictFormat.class)
                || !(ex.getCause() instanceof IllegalArgumentException)) {
            return ex;
        }
        ExcelProperty header = field.getAnnotation(ExcelProperty.class);
        String name = header == null || header.value().length == 0 ? field.getName()
                : header.value()[header.value().length - 1];
        return ServiceExceptionUtil.invalidParamException(
                "Excel 第 {} 行第 {} 列（{}）请填写已启用且唯一的字典文本标签，并确认编码与字段类型匹配",
                ex.getRowIndex() + 1, ex.getColumnIndex() + 1, name);
    }

}
