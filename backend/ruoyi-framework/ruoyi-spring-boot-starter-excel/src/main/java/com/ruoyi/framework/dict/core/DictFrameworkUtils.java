package com.ruoyi.framework.dict.core;

import cn.hutool.core.collection.CollUtil;
import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.common.util.cache.CacheUtils;
import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import org.springframework.lang.NonNull;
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
     * 针对 dictType 的字段数据缓存。
     *
     * @since 1.0.0
     */
    private static final LoadingCache<String, List<DictDataRespDTO>> GET_DICT_DATA_CACHE = CacheUtils.buildAsyncReloadingCache(
            Duration.ofMinutes(1L), // 过期时间 1 分钟
            new CacheLoader<>() {

                /**
                 * {@inheritDoc}
                 *
                 * @since 1.0.0
                 */
                @Override
                @NonNull
                public List<DictDataRespDTO> load(@NonNull String dictType) {
                    return dictDataApi.getDictDataList(dictType);
                }

            });

    /**
     * 初始化组件所需的运行状态。
     *
     * @param dictDataApi 字典数据跨模块接口
     * @since 1.0.0
     */
    public static void init(DictDataCommonApi dictDataApi) {
        DictFrameworkUtils.dictDataApi = dictDataApi;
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
        List<DictDataRespDTO> dictDatas = GET_DICT_DATA_CACHE.get(dictType);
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
        List<DictDataRespDTO> dictDatas = GET_DICT_DATA_CACHE.get(dictType);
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
        List<DictDataRespDTO> dictDatas = GET_DICT_DATA_CACHE.get(dictType);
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
        List<DictDataRespDTO> dictDatas = GET_DICT_DATA_CACHE.get(dictType);
        return convertList(dictDatas, DictDataRespDTO::getValue);
    }
}
