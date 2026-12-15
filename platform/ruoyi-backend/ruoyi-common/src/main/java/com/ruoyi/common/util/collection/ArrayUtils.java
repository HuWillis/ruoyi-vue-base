package com.ruoyi.common.util.collection;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.IterUtil;
import cn.hutool.core.util.ArrayUtil;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;

/**
 * Array 工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class ArrayUtils {

    /**
     * 将 object 和 newElements 合并成一个数组。
     *
     * @param <T> 泛型
     * @param object 对象
     * @param newElements 数组
     * @return 结果数组
     * @since 1.0.0
     */
    @SafeVarargs
    public static <T> Consumer<T>[] append(Consumer<T> object, Consumer<T>... newElements) {
        if (object == null) {
            return newElements;
        }
        Consumer<T>[] result = ArrayUtil.newArray(Consumer.class, 1 + newElements.length);
        result[0] = object;
        System.arraycopy(newElements, 0, result, 1, newElements.length);
        return result;
    }

    /**
     * 将集合内容转换为数组。
     *
     * @param <T> 数据类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param mapper 数据访问接口
     * @return 由集合元素构成的数组
     * @since 1.0.0
     */
    public static <T, V> V[] toArray(Collection<T> from, Function<T, V> mapper) {
        return toArray(convertList(from, mapper));
    }

    /**
     * 将集合内容转换为数组。
     *
     * @param <T> 数据类型
     * @param from 源数据
     * @return 由集合元素构成的数组
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    public static <T> T[] toArray(Collection<T> from) {
        if (CollectionUtil.isEmpty(from)) {
            return (T[]) (new Object[0]);
        }
        return ArrayUtil.toArray(from, (Class<T>) IterUtil.getElementType(from.iterator()));
    }

    /**
     * 读取指定值。
     *
     * @param <T> 数据类型
     * @param array 数组
     * @param index 索引
     * @return 指定值，未匹配时为 null
     * @since 1.0.0
     */
    public static <T> T get(T[] array, int index) {
        if (null == array || index >= array.length) {
            return null;
        }
        return array[index];
    }

}
