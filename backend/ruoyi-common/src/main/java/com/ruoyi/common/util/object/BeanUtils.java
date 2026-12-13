package com.ruoyi.common.util.object;

import cn.hutool.core.bean.BeanUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.CollectionUtils;

import java.util.List;
import java.util.function.Consumer;

/**
 * Bean 工具类。
 * <p>
 * 1. 默认使用 {@link cn.hutool.core.bean.BeanUtil} 执行默认的属性复制。
 * 2. 针对复杂的对象转换，可以搜参考 AuthConvert 实现，通过 mapstruct + default 配合实现
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BeanUtils {

    /**
     * 将源数据映射为目标类型的对象。
     *
     * @param <T> 数据类型
     * @param source 源数据
     * @param targetClass 目标类型
     * @return 映射后的目标类型实例
     * @since 1.0.0
     */
    public static <T> T toBean(Object source, Class<T> targetClass) {
        return BeanUtil.toBean(source, targetClass);
    }

    /**
     * 将源数据映射为目标类型的对象。
     *
     * @param <T> 数据类型
     * @param source 源数据
     * @param targetClass 目标类型
     * @param peek 读取时是否保留原值
     * @return 映射后的目标类型实例
     * @since 1.0.0
     */
    public static <T> T toBean(Object source, Class<T> targetClass, Consumer<T> peek) {
        T target = toBean(source, targetClass);
        if (target != null) {
            peek.accept(target);
        }
        return target;
    }

    /**
     * 将源数据映射为目标类型的对象。
     *
     * @param <S> 源对象类型
     * @param <T> 数据类型
     * @param source 源数据
     * @param targetType 目标类型
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <S, T> List<T> toBean(List<S> source, Class<T> targetType) {
        if (source == null) {
            return null;
        }
        return CollectionUtils.convertList(source, s -> toBean(s, targetType));
    }

    /**
     * 将源数据映射为目标类型的对象。
     *
     * @param <S> 源对象类型
     * @param <T> 数据类型
     * @param source 源数据
     * @param targetType 目标类型
     * @param peek 读取时是否保留原值
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <S, T> List<T> toBean(List<S> source, Class<T> targetType, Consumer<T> peek) {
        List<T> list = toBean(source, targetType);
        if (list != null) {
            list.forEach(peek);
        }
        return list;
    }

    /**
     * 将源数据映射为目标类型的对象。
     *
     * @param <S> 源对象类型
     * @param <T> 数据类型
     * @param source 源数据
     * @param targetType 目标类型
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    public static <S, T> PageResult<T> toBean(PageResult<S> source, Class<T> targetType) {
        return toBean(source, targetType, null);
    }

    /**
     * 将源数据映射为目标类型的对象。
     *
     * @param <S> 源对象类型
     * @param <T> 数据类型
     * @param source 源数据
     * @param targetType 目标类型
     * @param peek 读取时是否保留原值
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    public static <S, T> PageResult<T> toBean(PageResult<S> source, Class<T> targetType, Consumer<T> peek) {
        if (source == null) {
            return null;
        }
        List<T> list = toBean(source.getList(), targetType);
        if (peek != null) {
            list.forEach(peek);
        }
        return new PageResult<>(list, source.getTotal());
    }

    /**
     * 复制配置属性。
     *
     * @param source 源数据
     * @param target 目标对象
     * @since 1.0.0
     */
    public static void copyProperties(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        BeanUtil.copyProperties(source, target, false);
    }

}