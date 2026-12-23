package com.ruoyi.system.dict.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.system.dict.model.entity.DictDataDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_DATA_NOT_ENABLE;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_DATA_NOT_EXISTS;

/**
 * 单一类型的写入校验索引，普通保存和批量导入使用同样的启用规则与错误提示。
 *
 * @author HuWillis
 * @since 1.0.0
 */
final class DictValueIndex {

    /** 包含停用项，便于区分不存在和不可选的编码。 */
    private final Map<String, DictDataDO> items;

    /**
     * 按编码索引已合并的字典项。
     *
     * @param rows 当前租户同一类型的全部选项，类型无数据时传空列表
     * @since 1.0.0
     */
    DictValueIndex(List<DictDataDO> rows) {
        items = CollectionUtils.convertMap(rows, DictDataDO::getValue);
    }

    /** 按提交顺序报告首个无效编码。 */
    void validate(Collection<String> values) {
        values.forEach(value -> {
            DictDataDO dictData = items.get(value);
            if (dictData == null) {
                throw exception(DICT_DATA_NOT_EXISTS);
            }
            if (!CommonStatusEnum.ENABLE.getStatus().equals(dictData.getStatus())) {
                throw exception(DICT_DATA_NOT_ENABLE, dictData.getLabel());
            }
        });
    }
}
