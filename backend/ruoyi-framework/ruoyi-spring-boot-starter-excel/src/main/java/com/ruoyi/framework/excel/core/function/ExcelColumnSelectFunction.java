package com.ruoyi.framework.excel.core.function;

import java.util.List;

/**
 * Excel 列下拉数据源获取接口。
 * <p>
 * 为什么不直接解析字典还搞个接口？考虑到有的下拉数据不是从字典中获取的所有需要做一个兼容
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface ExcelColumnSelectFunction {

    /**
     * 获取方法名称。
     *
     * @return 方法名称
     * @since 1.0.0
     */
    String getName();

    /**
     * 获取列下拉数据源。
     *
     * @return 下拉数据源
     * @since 1.0.0
     */
    List<String> getOptions();

}
