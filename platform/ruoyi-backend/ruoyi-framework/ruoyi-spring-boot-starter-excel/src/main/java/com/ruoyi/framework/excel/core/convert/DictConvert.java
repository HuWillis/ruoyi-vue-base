package com.ruoyi.framework.excel.core.convert;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.excel.core.annotations.DictFormat;
import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.metadata.GlobalConfiguration;
import org.apache.fesod.sheet.metadata.data.ReadCellData;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty;

/**
 * Excel 数据字典转换器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class DictConvert implements Converter<Object> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Class<?> supportJavaTypeKey() {
        throw new UnsupportedOperationException("暂不支持，也不需要");
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        throw new UnsupportedOperationException("暂不支持，也不需要");
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Object convertToJavaData(ReadCellData readCellData, ExcelContentProperty contentProperty,
                                    GlobalConfiguration globalConfiguration) {
        // 使用字典解析
        DictFormat format = contentProperty.getField().getAnnotation(DictFormat.class);
        String type = format.value();
        String label = readLabel(readCellData);
        if (StrUtil.isBlank(label)) {
            return null;
        }
        String value = parseValue(format, label);
        if (value == null) {
            throw new IllegalArgumentException("字典 " + type + " 的标签不存在、已停用或不唯一：" + label);
        }
        return convertCode(contentProperty.getField().getType(), value);
    }

    /** 导出按字符串编码查找。导入后的值必须能还原同一个键，防止前导零、溢出或布尔别名串项。 */
    static Object convertCode(Class<?> target, String code) {
        if (target == String.class) {
            return code;
        }
        Object converted = Convert.convertQuietly(target, code, null);
        if (converted == null || !code.equals(converted.toString())) {
            throw new IllegalArgumentException("字典编码不能无损转换为 " + target.getSimpleName());
        }
        return converted;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public WriteCellData<String> convertToExcelData(Object object, ExcelContentProperty contentProperty,
                                                    GlobalConfiguration globalConfiguration) {
        // 空时，返回空
        if (object == null) {
            return new WriteCellData<>("");
        }

        return new WriteCellData<>(formatLabel(contentProperty.getField().getAnnotation(DictFormat.class),
                String.valueOf(object)));
    }

    /** 普通报表保留未知编码。模板也带上原始键，避免回退文本被识别为另一项的标签。 */
    static String formatLabel(DictFormat format, String value) {
        String label = DictFrameworkUtils.parseDictDataLabel(format.value(), value);
        String text = label == null ? value : label;
        boolean fallbackConflict = label == null && DictFrameworkUtils.hasLabel(format.value(), value);
        return format.includeCode() || fallbackConflict ? codePrefix(value) + text : text;
    }

    /** 旧模板按唯一标签导入。新模板校验编码和标签一致，任何不匹配均交给调用方报错。 */
    static String parseValue(DictFormat format, String text) {
        String label = StrUtil.trim(text);
        if (!label.startsWith("【编码=")) {
            return DictFrameworkUtils.parseDictDataValue(format.value(), label);
        }
        int end = label.indexOf('】');
        if (!format.includeCode() || end < 0 || DictFrameworkUtils.hasLabel(format.value(), label)) {
            return null;
        }
        String value = DictFrameworkUtils.parseDictDataValue(format.value(), label.substring(end + 1));
        return value != null && label.startsWith(codePrefix(value)) ? value : null;
    }

    /** 转义前缀结束符和百分号，保留前导零、空白及中文编码。 */
    private static String codePrefix(String value) {
        return "【编码=" + value.replace("%", "%25").replace("】", "%E3%80%91") + "】";
    }

    /**
     * 仅文本标签可参与反查。数值和布尔单元格的字符串属性为空，不能将其当作未填写。
     *
     * @param cell Excel 单元格
     * @return 原始标签，空单元格返回 null
     * @since 1.0.0
     */
    static String readLabel(ReadCellData<?> cell) {
        CellDataTypeEnum type = cell.getType();
        if (type == CellDataTypeEnum.EMPTY) {
            return null;
        }
        if (type != CellDataTypeEnum.STRING && type != CellDataTypeEnum.DIRECT_STRING
                && type != CellDataTypeEnum.RICH_TEXT_STRING) {
            throw new IllegalArgumentException("字典列只接受文本标签");
        }
        return cell.getStringValue();
    }

}
