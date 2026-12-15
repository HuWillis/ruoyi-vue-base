package com.ruoyi.common.core;

/**
 * 可生成 T 数组的接口。
 *
 * @param <T> 数据类型
 * @author HuWillis
 * @since 1.0.0
 */
public interface ArrayValuable<T> {

    /**
     * 列出校验时允许使用的枚举值。
     *
     * @return 数组
     * @since 1.0.0
     */
    T[] array();

} 