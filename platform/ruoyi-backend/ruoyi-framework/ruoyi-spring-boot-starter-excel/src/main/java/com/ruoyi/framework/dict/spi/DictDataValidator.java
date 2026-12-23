package com.ruoyi.framework.dict.spi;

import java.util.Collection;

/**
 * 供表单、代码生成器和生成的服务按当前租户检查字典绑定及写入值。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DictDataValidator {

    /**
     * 为一次同步导入创建校验器，使用方不得跨批次保存。未提供批量优化的实现沿用逐行校验。
     *
     * @return 仅供当前导入使用的校验器
     * @since 1.0.0
     */
    default DictDataValidator forImport() {
        return this;
    }

    /**
     * 校验新绑定的字典类型存在且启用。旧绑定未变时由调用方保留。
     *
     * @param dictType 字典类型
     * @since 1.0.0
     */
    void validateDictTypeEnabled(String dictType);

    /**
     * 校验新增编码，类型或编码不存在、停用时抛出业务异常。
     *
     * @param dictType 字典类型
     * @param values 同一类型下待写入的编码
     * @since 1.0.0
     */
    void validateDictDataList(String dictType, Collection<String> values);
}
