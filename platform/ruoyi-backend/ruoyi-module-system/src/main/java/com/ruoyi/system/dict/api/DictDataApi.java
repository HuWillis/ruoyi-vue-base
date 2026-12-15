package com.ruoyi.system.dict.api;

import com.ruoyi.framework.dict.spi.DictDataCommonApi;

import java.util.Collection;

/**
 * 字典数据跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DictDataApi extends DictDataCommonApi {

    /**
     * 校验字典数据们是否有效。如下情况，视为无效：
     * <p>
     * 1. 字典数据不存在
     * 2. 字典数据被禁用
     *
     * @param dictType 字典类型
     * @param values 字典数据值的数组
     * @since 1.0.0
     */
    void validateDictDataList(String dictType, Collection<String> values);

    /**
     * 校验字典类型是否存在。
     *
     * @param dictType 字典类型
     * @since 1.0.0
     */
    void validateDictTypeExists(String dictType);

}
