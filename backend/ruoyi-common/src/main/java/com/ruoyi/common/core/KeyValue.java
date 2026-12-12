package com.ruoyi.common.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Key Value 的键值对。
 *
 * @param <K> 键的类型
 * @param <V> 值的类型
 * @author HuWillis
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KeyValue<K, V> implements Serializable {

    /**
     * 键。
     *
     * @since 1.0.0
     */
    private K key;
    /**
     * 值。
     *
     * @since 1.0.0
     */
    private V value;

}
