package com.ruoyi.framework.excel.core.convert;

import cn.hutool.core.util.CharUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.ruoyi.framework.excel.core.annotations.DictFormat;
import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.metadata.GlobalConfiguration;
import org.apache.fesod.sheet.metadata.data.ReadCellData;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Excel 多值数据字典转换器。
 * <p>
 * 数据库存储值使用半角逗号分隔，例如 {@code 1,2}
 * Excel 使用顿号分隔。组合标签用双引号包裹，标签内双引号写两次。
 * 使用时，需要在字段上同时配置
 * {@code @ExcelProperty(converter = MultiDictConvert.class)} 和 {@link DictFormat}
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class MultiDictConvert implements Converter<Object> {

    /**
     * 表格单元格中的多值分隔符。
     *
     * @since 1.0.0
     */
    private static final String EXCEL_SEPARATOR = "、";
    /**
     * 数据库字段中的多值分隔符。
     *
     * @since 1.0.0
     */
    private static final String DB_SEPARATOR = ",";
    /**
     * 旧版工作簿支持的多值分隔符。
     *
     * @since 1.0.0
     */
    private static final String SEPARATORS = "、,，";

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
        // 空时，返回空值
        Field field = contentProperty.getField();
        String labels = DictConvert.readLabel(readCellData);
        if (StrUtil.isBlank(labels)) {
            return convertToFieldValue(field, new ArrayList<>());
        }

        // 使用字典解析
        DictFormat format = contentProperty.getField().getAnnotation(DictFormat.class);
        String type = format.value();
        List<String> values = new ArrayList<>();
        for (String label : splitLabels(type, StrUtil.trim(labels))) {
            String value = DictConvert.parseValue(format, label);
            if (value == null) {
                throw new IllegalArgumentException("字典 " + type + " 的标签不存在、已停用或不唯一：" + label);
            }
            values.add(value);
        }
        if (field.getType() == String.class) {
            checkStringCodes(type, String.join(DB_SEPARATOR, values));
        }
        return convertToFieldValue(field, values);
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

        // 使用字典格式化
        DictFormat format = contentProperty.getField().getAnnotation(DictFormat.class);
        String type = format.value();
        if (object instanceof String) {
            checkStringCodes(type, (String) object);
        }
        List<String> values = convertToStringList(object);
        List<String> labels = new ArrayList<>(values.size());
        for (String value : values) {
            labels.add(DictConvert.formatLabel(format, value));
        }
        String text = String.join(EXCEL_SEPARATOR, labels);
        if (labels.stream().anyMatch(MultiDictConvert::needsQuotes)
                || (labels.size() > 1 && DictFrameworkUtils.containsCompoundLabel(type, text))) {
            text = labels.stream().map(label -> "\"" + label.replace("\"", "\"\"") + "\"")
                    .collect(Collectors.joining(EXCEL_SEPARATOR));
        }
        return new WriteCellData<>(text);
    }

    /** 数组和集合保留原有边界，只有逗号拼接的字符串可能丢失编码含义。 */
    private static void checkStringCodes(String type, String codes) {
        if (DictFrameworkUtils.containsCompoundCode(type, codes)) {
            throw new IllegalArgumentException("字典 " + type + " 的多选编码存在歧义，请使用数组或集合");
        }
    }

    /** 引号与分隔符须转义，其余标签保持原有可读格式。 */
    private static boolean needsQuotes(String label) {
        return label.indexOf('"') >= 0 || label.chars().anyMatch(ch -> SEPARATORS.indexOf(ch) >= 0);
    }

    /** 按带引号字段和普通字段分段读取。原始多选文本有两种解释时要求显式加引号。 */
    private static List<String> splitLabels(String type, String text) {
        if (text.indexOf('"') >= 0 && DictFrameworkUtils.hasLabel(type, text)) {
            throw new IllegalArgumentException("多选文本与已有组合标签冲突，请核对标签和引号");
        }
        List<String> labels = new ArrayList<>();
        int offset = 0;
        while (offset < text.length()) {
            int start = offset;
            if (text.charAt(start) == '"') {
                offset = readQuoted(type, text, start, labels);
            } else {
                int quote = text.indexOf('"', start);
                offset = quote < 0 ? text.length() : quote;
                String plain = StrUtil.trim(text.substring(start, offset));
                if (quote >= 0) {
                    if (plain.isEmpty() || SEPARATORS.indexOf(plain.charAt(plain.length() - 1)) < 0) {
                        throw new IllegalArgumentException("多选标签的引号位置不正确");
                    }
                    plain = plain.substring(0, plain.length() - 1);
                }
                if (needsQuotes(plain) && DictFrameworkUtils.containsCompoundLabel(type, plain)) {
                    throw new IllegalArgumentException("多选标签存在歧义，请分别用双引号包裹");
                }
                for (String label : plain.split("[" + SEPARATORS + "]", -1)) {
                    if (StrUtil.isBlank(label)) {
                        throw new IllegalArgumentException("多选标签不能为空");
                    }
                    labels.add(StrUtil.trim(label));
                }
            }
        }
        return labels;
    }

    /** 成对双引号表示标签内的一个引号，结束引号后仅允许空白、分隔符或单元格结束。 */
    private static int readQuoted(String type, String text, int start, List<String> labels) {
        StringBuilder label = new StringBuilder();
        for (int i = start + 1; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch != '"') {
                label.append(ch);
            } else if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                label.append('"');
                i++;
            } else {
                int next = i + 1;
                while (next < text.length() && CharUtil.isBlankChar(text.charAt(next))) {
                    next++;
                }
                if (StrUtil.isBlank(label) || (next < text.length() && SEPARATORS.indexOf(text.charAt(next)) < 0)) {
                    throw new IllegalArgumentException("多选标签为空或缺少分隔符");
                }
                if (DictFrameworkUtils.hasLabel(type, text.substring(start, i + 1))) {
                    throw new IllegalArgumentException("双引号与已有标签冲突，请重新下载导入模板");
                }
                labels.add(label.toString());
                if (next == text.length()) {
                    return next;
                }
                next++;
                while (next < text.length() && CharUtil.isBlankChar(text.charAt(next))) {
                    next++;
                }
                if (next == text.length()) {
                    throw new IllegalArgumentException("多选标签不能为空");
                }
                return next;
            }
        }
        throw new IllegalArgumentException("多选标签缺少结束引号");
    }

    /**
     * 将单元格内容转换为字段值。
     *
     * @param field 字段
     * @param values 值集合
     * @return 转换后的目标对象
     * @since 1.0.0
     */
    private static Object convertToFieldValue(Field field, List<String> values) {
        Class<?> fieldClazz = field.getType();
        if (String.class == fieldClazz) {
            return String.join(DB_SEPARATOR, values);
        }
        if (fieldClazz.isArray()) {
            return convertToArray(fieldClazz.getComponentType(), values);
        }
        if (Collection.class.isAssignableFrom(fieldClazz)) {
            return convertToCollection(field, values);
        }
        return values.isEmpty() ? null : DictConvert.convertCode(fieldClazz, String.join(DB_SEPARATOR, values));
    }

    /**
     * 将输入元素转换为数组。
     *
     * @param componentType 组件类型
     * @param values 值集合
     * @return 转换后的目标对象
     * @since 1.0.0
     */
    private static Object convertToArray(Class<?> componentType, List<String> values) {
        Object array = Array.newInstance(componentType, values.size());
        for (int i = 0; i < values.size(); i++) {
            Array.set(array, i, DictConvert.convertCode(componentType, values.get(i)));
        }
        return array;
    }

    /**
     * 将输入元素转换为集合。
     *
     * @param field 字段
     * @param values 值集合
     * @return 匹配记录列表
     * @since 1.0.0
     */
    private static Collection<?> convertToCollection(Field field, List<String> values) {
        Class<?> elementClazz = getCollectionElementClazz(field);
        Collection<Object> result = createCollection(field.getType());
        for (String value : values) {
            result.add(DictConvert.convertCode(elementClazz, value));
        }
        return result;
    }

    /**
     * 创建待处理集合。
     *
     * @param fieldClazz 字段类型
     * @return 匹配记录列表
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    private static Collection<Object> createCollection(Class<?> fieldClazz) {
        if (!fieldClazz.isInterface() && !Modifier.isAbstract(fieldClazz.getModifiers())) {
            try {
                return (Collection<Object>) fieldClazz.getDeclaredConstructor().newInstance();
            } catch (Exception ignored) {
                // 使用默认集合实现
            }
        }
        return Set.class.isAssignableFrom(fieldClazz) ? new LinkedHashSet<>() : new ArrayList<>();
    }

    /**
     * 解析集合声明中的元素类型。
     *
     * @param field 字段
     * @return 集合声明中的元素类型
     * @since 1.0.0
     */
    private static Class<?> getCollectionElementClazz(Field field) {
        Type genericType = field.getGenericType();
        if (!(genericType instanceof ParameterizedType)) {
            return String.class;
        }
        Type actualType = ((ParameterizedType) genericType).getActualTypeArguments()[0];
        if (actualType instanceof Class<?>) {
            return (Class<?>) actualType;
        }
        if (actualType instanceof ParameterizedType
                && ((ParameterizedType) actualType).getRawType() instanceof Class<?>) {
            return (Class<?>) ((ParameterizedType) actualType).getRawType();
        }
        return String.class;
    }

    /**
     * 将输入转换为字符串列表。
     *
     * @param object 目标对象
     * @return 匹配记录列表
     * @since 1.0.0
     */
    private static List<String> convertToStringList(Object object) {
        List<String> values = new ArrayList<>();
        if (object instanceof String) {
            String[] valueArray = ((String) object).split(DB_SEPARATOR);
            for (String value : valueArray) {
                addStringValue(values, value);
            }
            return values;
        }
        if (object instanceof Collection<?>) {
            for (Object item : (Collection<?>) object) {
                addStringValue(values, item);
            }
            return values;
        }
        if (object.getClass().isArray()) {
            int length = Array.getLength(object);
            for (int i = 0; i < length; i++) {
                addStringValue(values, Array.get(object, i));
            }
            return values;
        }
        addStringValue(values, object);
        return values;
    }

    /**
     * 添加字符串值。
     *
     * @param values 值集合
     * @param value 值
     * @since 1.0.0
     */
    private static void addStringValue(List<String> values, Object value) {
        if (value == null) {
            return;
        }
        // 编码可能来自旧库，首尾空白属于键的一部分。只在解析标签时去除空白。
        String str = String.valueOf(value);
        if (StrUtil.isBlank(str)) {
            return;
        }
        values.add(str);
    }
}
