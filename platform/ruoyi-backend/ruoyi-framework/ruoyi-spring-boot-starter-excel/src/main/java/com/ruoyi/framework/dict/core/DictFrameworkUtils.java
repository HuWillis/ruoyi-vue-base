package com.ruoyi.framework.dict.core;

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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
    private static final Cache<DictKey, DictIndex> GET_DICT_DATA_CACHE = CacheBuilder.newBuilder()
            .maximumSize(2048).expireAfterWrite(Duration.ofMinutes(1)).build();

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
        if (tenantId == null) {
            return new DictIndex(dictDataApi.getDictDataList(type));
        }
        return GET_DICT_DATA_CACHE.get(new DictKey(tenantId, type), () -> new DictIndex(dictDataApi.getDictDataList(type)));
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
        return new ArrayList<>(getDictData(dictType).values.keySet());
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
        return label == null ? null : getDictData(dictType).values.get(label.trim());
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
        /** 校验使用编码，重名不影响编码有效性。 */
        private final List<String> enabled = new ArrayList<>();

        /** 保留服务端已经排好的选项顺序。 */
        private DictIndex(List<DictDataRespDTO> rows) {
            for (DictDataRespDTO row : rows) {
                labels.put(row.getValue(), row.getLabel());
                if (!CommonStatusEnum.isDisable(row.getStatus())) {
                    enabled.add(row.getValue());
                    String label = row.getLabel().trim();
                    values.put(label, values.containsKey(label) ? null : row.getValue());
                }
            }
            values.values().removeIf(java.util.Objects::isNull);
        }
    }

}
