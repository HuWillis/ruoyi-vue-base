package com.ruoyi.framework.dict.spi;

import com.ruoyi.framework.dict.spi.dto.DictDataRespDTO;

import java.util.List;

/**
 * 字典数据跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DictDataCommonApi {

    /**
     * 获取指定字典类型的字典数据列表。
     *
     * @param dictType 字典类型
     * @return 字典数据列表
     * @since 1.0.0
     */
    List<DictDataRespDTO> getDictDataList(String dictType);

    /**
     * 标识当前字典所属租户。无确定身份时跳过进程缓存。
     *
     * @return 可用于缓存隔离的租户编号，未知时为 null
     * @since 1.0.0
     */
    default Long getDictTenantId() {
        return null;
    }

}
