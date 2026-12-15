package com.ruoyi.common.util.object;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ReflectUtil;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * Object 工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class ObjectUtils {

    /**
     * 复制对象，并忽略 Id 编号。
     *
     * @param <T> 数据类型
     * @param object 被复制对象
     * @param consumer 消费者，可以二次编辑被复制对象
     * @return 复制后的对象
     * @since 1.0.0
     */
    public static <T> T cloneIgnoreId(T object, Consumer<T> consumer) {
        T result = ObjectUtil.clone(object);
        // 忽略 id 编号
        Field field = ReflectUtil.getField(object.getClass(), "id");
        if (field != null) {
            ReflectUtil.setFieldValue(result, field, null);
        }
        // 二次编辑
        if (result != null) {
            consumer.accept(result);
        }
        return result;
    }

    /**
     * 取候选值中的最大值。
     *
     * @param <T> 数据类型
     * @param obj1 第一个比较对象
     * @param obj2 第二个比较对象
     * @return 候选项中的最大值
     * @since 1.0.0
     */
    public static <T extends Comparable<T>> T max(T obj1, T obj2) {
        if (obj1 == null) {
            return obj2;
        }
        if (obj2 == null) {
            return obj1;
        }
        return obj1.compareTo(obj2) > 0 ? obj1 : obj2;
    }

    /**
     * 当输入为空时使用默认值。
     *
     * @param <T> 数据类型
     * @param array 数组
     * @return 原值为空时返回默认值，否则返回原值，无结果时为 null
     * @since 1.0.0
     */
    @SafeVarargs
    public static <T> T defaultIfNull(T... array) {
        for (T item : array) {
            if (item != null) {
                return item;
            }
        }
        return null;
    }

    /**
     * 判断输入是否与任一候选值相等。
     *
     * @param <T> 数据类型
     * @param obj 待处理对象
     * @param array 数组
     * @return 输入与任一候选值相等时为 true，否则为 false
     * @since 1.0.0
     */
    @SafeVarargs
    public static <T> boolean equalsAny(T obj, T... array) {
        return Arrays.asList(array).contains(obj);
    }

    /**
     * 判断输入是否与所有候选值均不同。
     *
     * @param <T> 数据类型
     * @param obj 待处理对象
     * @param array 数组
     * @return 输入与所有候选值均不同时为 true，否则为 false
     * @since 1.0.0
     */
    @SafeVarargs
    public static <T> boolean notEqualsAny(T obj, T... array) {
        return !Arrays.asList(array).contains(obj);
    }

    /**
     * 判断是否至少有一个值非空。
     *
     * @param objs 待处理对象集合
     * @return 符合“不All空值”条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isNotAllEmpty(Object... objs) {
        return !ObjectUtil.isAllEmpty(objs);
    }

}
