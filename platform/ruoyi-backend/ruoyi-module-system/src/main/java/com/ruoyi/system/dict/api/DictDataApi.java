package com.ruoyi.system.dict.api;

import com.ruoyi.framework.dict.spi.DictDataCommonApi;
import com.ruoyi.framework.dict.spi.DictDataValidator;

/**
 * 字典数据跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DictDataApi extends DictDataCommonApi, DictDataValidator {

    /**
     * 校验字典类型是否存在。
     *
     * @param dictType 字典类型
     * @since 1.0.0
     */
    void validateDictTypeExists(String dictType);

}
