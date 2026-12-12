package com.ruoyi.common.util.collection;

import cn.hutool.core.collection.CollUtil;

import java.util.Set;

/**
 * Set 工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class SetUtils {

    /**
     * 将输入元素收集为集合。
     *
     * @param <T> 数据类型
     * @param objs 待处理对象集合
     * @return 匹配记录集合
     * @since 1.0.0
     */
    @SafeVarargs
    public static <T> Set<T> asSet(T... objs) {
        return CollUtil.newHashSet(objs);
    }

}
