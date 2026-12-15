package com.ruoyi.framework.dict.core;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import cn.hutool.core.collection.CollUtil;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import lombok.SneakyThrows;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;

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
    private static final Cache<DictKey, List<DictDataRespDTO>> GET_DICT_DATA_CACHE = CacheBuilder.newBuilder()
            .maximumSize(2048).expireAfterWrite(Duration.ofMinutes(1)).build();

    /**
     * 在当前租户范围内读取字典项。
     *
     * @param type 字典类型
     * @return 该类型下的字典项
     * @since 1.0.0
     */
    @SneakyThrows
    private static List<DictDataRespDTO> getDictData(String type) {
        Long tenantId = dictDataApi.getDictTenantId();
        if (tenantId == null) {
            return dictDataApi.getDictDataList(type);
        }
        return GET_DICT_DATA_CACHE.get(new DictKey(tenantId, type), () -> dictDataApi.getDictDataList(type));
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
        List<DictDataRespDTO> dictDatas = getDictData(dictType);
        DictDataRespDTO dictData = CollUtil.findOne(dictDatas, data -> Objects.equals(data.getValue(), value));
        return dictData != null ? dictData.getLabel(): null;
    }

    /**
     * 获取字典数据标签列表。
     *
     * @param dictType 字典类型
     * @return 匹配记录列表
     * @since 1.0.0
     */
    @SneakyThrows
    public static List<String> getDictDataLabelList(String dictType) {
        List<DictDataRespDTO> dictDatas = getDictData(dictType);
        return convertList(dictDatas, DictDataRespDTO::getLabel);
    }

    /**
     * 解析字典数据值。
     *
     * @param dictType 字典类型
     * @param label 显示名称
     * @return 字典数据值
     * @since 1.0.0
     */
    @SneakyThrows
    public static String parseDictDataValue(String dictType, String label) {
        List<DictDataRespDTO> dictDatas = getDictData(dictType);
        DictDataRespDTO dictData = CollUtil.findOne(dictDatas, data -> Objects.equals(data.getLabel(), label));
        return dictData!= null ? dictData.getValue(): null;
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
        List<DictDataRespDTO> dictDatas = getDictData(dictType);
        return convertList(dictDatas, DictDataRespDTO::getValue);
    }
}
