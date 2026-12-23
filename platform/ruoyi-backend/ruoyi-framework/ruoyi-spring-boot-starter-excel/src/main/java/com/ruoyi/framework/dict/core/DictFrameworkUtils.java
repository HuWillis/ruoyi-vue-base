package com.ruoyi.framework.dict.core;

import cn.hutool.core.util.CharUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.base.Suppliers;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import lombok.SneakyThrows;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 字典工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class DictFrameworkUtils {

    /**
     * 字典数据跨模块接口。
     *
     * @since 1.0.0
     */
    private static DictDataCommonApi dictDataApi;

    /**
     * Excel 字典缓存以租户和字典类型共同定位，避免跨租户导入或导出错误的标签。
     *
     * @since 1.0.0
     */
    @Value
    private static class DictKey {

        /**
         * 当前租户编号，缺少租户上下文时不使用缓存。
         *
         * @since 1.0.0
         */
        Long tenantId;

        /**
         * 当前租户内的字典类型编码。
         *
         * @since 1.0.0
         */
        String type;
    }

    /**
     * 在请求线程同步加载，避免异步刷新时丢失租户上下文。
     *
     * @since 1.0.0
     */
    private static final Cache<DictKey, Supplier<DictIndex>> GET_DICT_DATA_CACHE = CacheBuilder.newBuilder()
            .maximumSize(2048).expireAfterWrite(Duration.ofMinutes(1)).build();

    /** Fesod 在读取线程同步转换单元格，每个文件独立建立索引。 */
    private static final ThreadLocal<Map<DictKey, DictIndex>> IMPORT_INDEXES = new ThreadLocal<>();

    /**
     * 在文件解析期间按租户和类型读取一次最新字典。解析结束或抛错时恢复外层读取上下文。
     *
     * @param reader 当前文件的同步解析操作
     * @param <T> 解析结果类型
     * @return 文件解析结果
     * @since 1.0.0
     */
    public static <T> T withImportSnapshot(Supplier<T> reader) {
        Map<DictKey, DictIndex> previous = IMPORT_INDEXES.get();
        IMPORT_INDEXES.set(new LinkedHashMap<>());
        try {
            return reader.get();
        } finally {
            if (previous == null) {
                IMPORT_INDEXES.remove();
            } else {
                IMPORT_INDEXES.set(previous);
            }
        }
    }

    /**
     * 在当前租户范围内读取字典项。
     *
     * @param type 字典类型
     * @return 该类型下的字典项
     * @since 1.0.0
     */
    @SneakyThrows
    private static DictIndex getDictData(String type) {
        Long tenantId = dictDataApi.getDictTenantId();
        Map<DictKey, DictIndex> indexes = IMPORT_INDEXES.get();
        if (indexes != null && tenantId != null) {
            return indexes.computeIfAbsent(new DictKey(tenantId, type),
                    key -> new DictIndex(dictDataApi.getDictDataList(type)));
        }
        // 旧动态编码可能包含空格或大小写差异，按原值查询，不与规范键共享索引。
        if (tenantId == null || type == null || !type.equals(type.trim().toLowerCase(Locale.ROOT))) {
            return new DictIndex(dictDataApi.getDictDataList(type));
        }
        DictKey key = new DictKey(tenantId, type);
        // 先缓存每个键独立的加载器，再同步读库。失效会移除整个加载器，旧请求只能填充自己的实例。
        Supplier<DictIndex> loader = GET_DICT_DATA_CACHE.get(key,
                () -> Suppliers.memoize(() -> new DictIndex(dictDataApi.getDictDataList(type))));
        return loader.get();
    }

    /**
     * 初始化组件所需的运行状态。
     *
     * @param dictDataApi 字典数据跨模块接口
     * @since 1.0.0
     */
    public static void init(DictDataCommonApi dictDataApi) {
        DictFrameworkUtils.dictDataApi = dictDataApi;
        clearCache();
        log.info("[init][初始化 DictFrameworkUtils 成功]");
    }

    /**
     * 清理缓存实例。
     *
     * @since 1.0.0
     */
    public static void clearCache() {
        GET_DICT_DATA_CACHE.invalidateAll();
    }

    /**
     * 仅失效当前租户对应的字典。无租户上下文时查询不使用进程缓存。
     *
     * @param type 变更的字典类型
     * @since 1.0.0
     */
    public static void invalidate(String type) {
        Long tenantId = dictDataApi == null ? null : dictDataApi.getDictTenantId();
        if (tenantId != null) {
            GET_DICT_DATA_CACHE.invalidate(new DictKey(tenantId, type.trim().toLowerCase(Locale.ROOT)));
        }
    }

    /**
     * 解析字典数据标签。
     *
     * @param dictType 字典类型
     * @param value 值
     * @return 字典数据标签，未匹配时为 null
     * @since 1.0.0
     */
    @SneakyThrows
    public static String parseDictDataLabel(String dictType, Integer value) {
        if (value == null) {
            return null;
        }
        return parseDictDataLabel(dictType, String.valueOf(value));
    }

    /**
     * 解析字典数据标签。
     *
     * @param dictType 字典类型
     * @param value 值
     * @return 字典数据标签
     * @since 1.0.0
     */
    @SneakyThrows
    public static String parseDictDataLabel(String dictType, String value) {
        return getDictData(dictType).labels.get(value);
    }

    /**
     * 获取可供导入选择的唯一启用标签。
     *
     * @param dictType 字典类型
     * @return 匹配记录列表
     * @since 1.0.0
     */
    @SneakyThrows
    public static List<String> getDictDataLabelList(String dictType) {
        return getDictData(dictType).values.entrySet().stream()
                .filter(entry -> entry.getValue() != null)
                .map(Map.Entry::getKey).collect(Collectors.toList());
    }

    /**
     * 解析字典数据值。
     *
     * @param dictType 字典类型
     * @param label 显示名称
     * @return 唯一的启用编码，未匹配或重名返回 null
     * @since 1.0.0
     */
    @SneakyThrows
    public static String parseDictDataValue(String dictType, String label) {
        return StrUtil.isBlank(label) ? null : getDictData(dictType).values.get(StrUtil.trim(label));
    }

    /**
     * 判断文本是否已被标签占用，包括停用和重名项，供导入时识别旧格式歧义。
     *
     * @param dictType 字典类型
     * @param label 原始文本
     * @return 是否已登记
     * @since 1.0.0
     */
    public static boolean hasLabel(String dictType, String label) {
        return getDictData(dictType).values.containsKey(StrUtil.trim(label));
    }

    /**
     * 识别旧表格中可能被误拆的组合标签，包含历史值以避免把停用项解释成其他可选值。
     *
     * @param type 字典类型
     * @param text 尚未拆分和反转义的多选文本
     * @return 是否存在与标签边界重合的组合标签
     * @since 1.0.0
     */
    public static boolean containsCompoundLabel(String type, String text) {
        List<String> candidates = getDictData(type).compoundLabels;
        if (candidates.isEmpty()) {
            return false;
        }
        // 只允许完整选项作为歧义片段的起止边界。成对转义的引号连续切换两次，状态不变。
        BitSet separators = new BitSet(text.length());
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '"') {
                quoted = !quoted;
            } else if (!quoted && isSeparator(ch)) {
                separators.set(i);
            }
        }
        for (String label : candidates) {
            for (int i = text.indexOf(label); i >= 0; i = text.indexOf(label, i + 1)) {
                int end = i + label.length();
                // 与逐项去空白的规则一致，避免“华北、 华东、华南”被当作三个独立选项。
                int left = i - 1;
                while (left >= 0 && CharUtil.isBlankChar(text.charAt(left))) {
                    left--;
                }
                while (end < text.length() && CharUtil.isBlankChar(text.charAt(end))) {
                    end++;
                }
                if ((left < 0 || separators.get(left))
                        && (end == text.length() || separators.get(end))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 检查逗号拼接的多选值是否也能解释为一个旧编码，包含停用项。
     *
     * @param type 字典类型
     * @param codes 以英文逗号分隔的编码
     * @return 至少一个旧编码与一段连续的多选值相同
     * @since 1.0.0
     */
    public static boolean containsCompoundCode(String type, String codes) {
        if (!codes.contains(",")) {
            return false;
        }
        for (String code : getDictData(type).compoundCodes) {
            if (("," + codes + ",").contains("," + code + ",")) {
                return true;
            }
        }
        return false;
    }

    /** 多值表格兼容中文顿号及中英文逗号。 */
    private static boolean isSeparator(char ch) {
        return ch == '、' || ch == ',' || ch == '，';
    }

    /**
     * 获取字典数据值列表。
     *
     * @param dictType 字典类型
     * @return 匹配记录列表
     * @since 1.0.0
     */
    @SneakyThrows
    public static List<String> getDictDataValueList(String dictType) {
        return new ArrayList<>(getDictData(dictType).enabled);
    }

    /**
     * 每个租户、每类字典构建一次索引，导出按值查找，导入只接收唯一的启用标签。
     *
     * @since 1.0.0
     */
    private static final class DictIndex {

        /** 包括停用项，避免历史数据丢失标签。 */
        private final Map<String, String> labels = new LinkedHashMap<>();
        /** 标签重复时存入 null，禁止按排序碰巧选中第一项。 */
        private final Map<String, String> values = new LinkedHashMap<>();
        /** 仅索引含分隔符的标签，普通字典无需逐项检查。 */
        private final List<String> compoundLabels = new ArrayList<>();
        /** 旧库允许逗号充当键值的一部分，不能按普通字符串多选拆分。 */
        private final List<String> compoundCodes = new ArrayList<>();
        /** 校验使用编码，重名不影响编码有效性。 */
        private final List<String> enabled = new ArrayList<>();

        /** 保留服务端已经排好的选项顺序。 */
        private DictIndex(List<DictDataRespDTO> rows) {
            for (DictDataRespDTO row : rows) {
                if (row.getValue().contains(",")) {
                    compoundCodes.add(row.getValue());
                }
                // 旧 SPI 仅返回可选项，未提供 status 时沿用原有语义。
                boolean selectable = !CommonStatusEnum.isDisable(row.getStatus());
                if (selectable) {
                    enabled.add(row.getValue());
                }
                if (StrUtil.isBlank(row.getLabel())) {
                    continue;
                }
                labels.put(row.getValue(), row.getLabel());
                String label = StrUtil.trim(row.getLabel());
                if (label.chars().anyMatch(ch -> isSeparator((char) ch))) {
                    compoundLabels.add(label);
                }
                // 停用标签也占用反查键，避免导出后原样导入却变成另一个编码。
                values.put(label, selectable && !values.containsKey(label) ? row.getValue() : null);
            }
        }
    }

}
