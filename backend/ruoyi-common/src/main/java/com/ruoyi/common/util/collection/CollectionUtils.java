package com.ruoyi.common.util.collection;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.number.NumberUtils;
import com.google.common.collect.ImmutableMap;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static cn.hutool.core.convert.Convert.toCollection;
import static java.util.Arrays.asList;

/**
 * Collection 工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class CollectionUtils {

    /**
     * 仅在字符串包含有效字符时加入集合。
     *
     * @param target 目标对象
     * @param values 值集合
     * @since 1.0.0
     */
    public static void addIfNotBlank(Collection<String> target, String... values) {
        for (String value : values) {
            if (StrUtil.isNotBlank(value)) {
                target.add(value);
            }
        }
    }

    /**
     * 判断是否包含任一候选元素。
     *
     * @param source 源数据
     * @param targets 目标对象集合
     * @return 包含任一候选元素时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean containsAny(Object source, Object... targets) {
        return asList(targets).contains(source);
    }

    /**
     * 检查是否存在空值。
     *
     * @param collections 集合列表
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isAnyEmpty(Collection<?>... collections) {
        return Arrays.stream(collections).anyMatch(CollectionUtil::isEmpty);
    }

    /**
     * 判断是否有元素符合条件。
     *
     * @param <T> 数据类型
     * @param from 源数据
     * @param predicate 匹配条件
     * @return 有元素符合条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static <T> boolean anyMatch(Collection<T> from, Predicate<T> predicate) {
        return from.stream().anyMatch(predicate);
    }

    /**
     * 汇总元素的数值。
     *
     * @param <T> 数据类型
     * @param from 源数据
     * @param valueFunc 提取值的函数
     * @return 各项的合计值
     * @since 1.0.0
     */
    public static <T> long sum(Collection<T> from, ToLongFunction<T> valueFunc) {
        if (CollUtil.isEmpty(from)) {
            return 0L;
        }
        return from.stream().mapToLong(valueFunc).sum();
    }

    /**
     * 使用 BigDecimal 汇总数值。
     *
     * @param <T> 数据类型
     * @param from 源数据
     * @param valueFunc 提取值的函数
     * @return 按十进制精度汇总的结果
     * @since 1.0.0
     */
    public static <T> BigDecimal sumBigDecimal(Collection<T> from, Function<T, BigDecimal> valueFunc) {
        if (CollUtil.isEmpty(from)) {
            return BigDecimal.ZERO;
        }
        return from.stream().map(valueFunc).map(NumberUtils::zeroIfNull).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 统计满足条件的元素数量。
     *
     * @param <T> 数据类型
     * @param from 源数据
     * @param predicate 匹配条件
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    public static <T> long count(Collection<T> from, Predicate<T> predicate) {
        if (CollUtil.isEmpty(from)) {
            return 0L;
        }
        return from.stream().filter(predicate).count();
    }

    /**
     * 统计去重后的元素数量。
     *
     * @param <T> 数据类型
     * @param <R> 返回结果类型
     * @param from 源数据
     * @param keyMapper 键数据访问接口
     * @return 去重后的元素数量
     * @since 1.0.0
     */
    public static <T, R> long distinctCount(Collection<T> from, Function<T, R> keyMapper) {
        if (CollUtil.isEmpty(from)) {
            return 0L;
        }
        return from.stream().map(keyMapper).filter(Objects::nonNull).distinct().count();
    }

    /**
     * 筛选符合条件的列表元素。
     *
     * @param <T> 数据类型
     * @param from 源数据
     * @param predicate 匹配条件
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T> List<T> filterList(Collection<T> from, Predicate<T> predicate) {
        if (CollUtil.isEmpty(from)) {
            return new ArrayList<>();
        }
        return from.stream().filter(predicate).collect(Collectors.toList());
    }

    /**
     * 按指定规则去除重复元素。
     *
     * @param <T> 数据类型
     * @param <R> 返回结果类型
     * @param from 源数据
     * @param keyMapper 键数据访问接口
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T, R> List<T> distinct(Collection<T> from, Function<T, R> keyMapper) {
        if (CollUtil.isEmpty(from)) {
            return new ArrayList<>();
        }
        return distinct(from, keyMapper, (t1, t2) -> t1);
    }

    /**
     * 按指定规则去除重复元素。
     *
     * @param <T> 数据类型
     * @param <R> 返回结果类型
     * @param from 源数据
     * @param keyMapper 键数据访问接口
     * @param cover 是否覆盖已有内容
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T, R> List<T> distinct(Collection<T> from, Function<T, R> keyMapper, BinaryOperator<T> cover) {
        if (CollUtil.isEmpty(from)) {
            return new ArrayList<>();
        }
        return new ArrayList<>(convertMap(from, keyMapper, Function.identity(), cover).values());
    }

    /**
     * 将源数据逐项转换为列表。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T, U> List<U> convertList(T[] from, Function<T, U> func) {
        if (ArrayUtil.isEmpty(from)) {
            return new ArrayList<>();
        }
        return convertList(Arrays.asList(from), func);
    }

    /**
     * 将源数据逐项转换为列表。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T, U> List<U> convertList(Collection<T> from, Function<T, U> func) {
        if (CollUtil.isEmpty(from)) {
            return new ArrayList<>();
        }
        return from.stream().map(func).filter(Objects::nonNull).collect(Collectors.toList());
    }

    /**
     * 将源数据逐项转换为列表。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @param filter 过滤条件
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T, U> List<U> convertList(Collection<T> from, Function<T, U> func, Predicate<T> filter) {
        if (CollUtil.isEmpty(from)) {
            return new ArrayList<>();
        }
        return from.stream().filter(filter).map(func).filter(Objects::nonNull).collect(Collectors.toList());
    }

    /**
     * 转换当前页记录并保留分页总数。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    public static <T, U> PageResult<U> convertPage(PageResult<T> from, Function<T, U> func) {
        if (ArrayUtil.isEmpty(from)) {
            return new PageResult<>(from.getTotal());
        }
        return new PageResult<>(convertList(from.getList(), func), from.getTotal());
    }

    /**
     * 将每个元素转换为集合后合并为列表。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T, U> List<U> convertListByFlatMap(Collection<T> from,
                                                      Function<T, ? extends Stream<? extends U>> func) {
        if (CollUtil.isEmpty(from)) {
            return new ArrayList<>();
        }
        return from.stream().filter(Objects::nonNull).flatMap(func).filter(Objects::nonNull).collect(Collectors.toList());
    }

    /**
     * 将每个元素转换为集合后合并为列表。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param <R> 返回结果类型
     * @param from 源数据
     * @param mapper 数据访问接口
     * @param func 转换函数
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T, U, R> List<R> convertListByFlatMap(Collection<T> from,
                                                         Function<? super T, ? extends U> mapper,
                                                         Function<U, ? extends Stream<? extends R>> func) {
        if (CollUtil.isEmpty(from)) {
            return new ArrayList<>();
        }
        return from.stream().map(mapper).filter(Objects::nonNull).flatMap(func).filter(Objects::nonNull).collect(Collectors.toList());
    }

    /**
     * 合并映射表中的值。
     *
     * @param <K> 键的类型
     * @param <V> 值的类型
     * @param map 映射表
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <K, V> List<V> mergeValuesFromMap(Map<K, List<V>> map) {
        return map.values()
                .stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    /**
     * 转换集合元素并对结果去重。
     *
     * @param <T> 数据类型
     * @param from 源数据
     * @return 匹配记录集合
     * @since 1.0.0
     */
    public static <T> Set<T> convertSet(Collection<T> from) {
        return convertSet(from, v -> v);
    }

    /**
     * 转换集合元素并对结果去重。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @return 匹配记录集合
     * @since 1.0.0
     */
    public static <T, U> Set<U> convertSet(Collection<T> from, Function<T, U> func) {
        if (CollUtil.isEmpty(from)) {
            return new HashSet<>();
        }
        return from.stream().map(func).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /**
     * 转换集合元素并对结果去重。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @param filter 过滤条件
     * @return 匹配记录集合
     * @since 1.0.0
     */
    public static <T, U> Set<U> convertSet(Collection<T> from, Function<T, U> func, Predicate<T> filter) {
        if (CollUtil.isEmpty(from)) {
            return new HashSet<>();
        }
        return from.stream().filter(filter).map(func).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /**
     * 使用指定集合工厂收集转换后的元素。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param <S> 源对象类型
     * @param from 源数据
     * @param func 转换函数
     * @param supplier 值提供函数
     * @return 转换后的目标对象
     * @since 1.0.0
     */
    public static <T, U, S extends Set<U>> S convertSetBySupplier(
            Collection<T> from, Function<T, U> func, Supplier<S> supplier) {
        if (CollUtil.isEmpty(from)) {
            return supplier.get();
        }
        return from.stream().map(func).filter(Objects::nonNull)
                .collect(Collectors.toCollection(supplier));
    }

    /**
     * 按遍历顺序转换元素并去重。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @return 匹配记录集合
     * @since 1.0.0
     */
    public static <T, U> Set<U> convertLinkedSet(Collection<T> from, Function<T, U> func) {
        if (CollUtil.isEmpty(from)) {
            return new LinkedHashSet<>();
        }
        return from.stream().map(func).filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * 按遍历顺序转换元素并去重。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @param filter 过滤条件
     * @return 匹配记录集合
     * @since 1.0.0
     */
    public static <T, U> Set<U> convertLinkedSet(Collection<T> from, Function<T, U> func, Predicate<T> filter) {
        if (CollUtil.isEmpty(from)) {
            return new LinkedHashSet<>();
        }
        return from.stream().filter(filter).map(func).filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * 筛选符合条件的元素并建立键值映射。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param from 源数据
     * @param filter 过滤条件
     * @param keyFunc 提取键的函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K> Map<K, T> convertMapByFilter(Collection<T> from, Predicate<T> filter, Function<T, K> keyFunc) {
        if (CollUtil.isEmpty(from)) {
            return new HashMap<>();
        }
        return from.stream().filter(filter).collect(Collectors.toMap(keyFunc, v -> v));
    }

    /**
     * 合并转换后的集合并去重。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param func 转换函数
     * @return 匹配记录集合
     * @since 1.0.0
     */
    public static <T, U> Set<U> convertSetByFlatMap(Collection<T> from,
                                                    Function<T, ? extends Stream<? extends U>> func) {
        if (CollUtil.isEmpty(from)) {
            return new HashSet<>();
        }
        return from.stream().filter(Objects::nonNull).flatMap(func).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /**
     * 合并转换后的集合并去重。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param <R> 返回结果类型
     * @param from 源数据
     * @param mapper 数据访问接口
     * @param func 转换函数
     * @return 匹配记录集合
     * @since 1.0.0
     */
    public static <T, U, R> Set<R> convertSetByFlatMap(Collection<T> from,
                                                       Function<? super T, ? extends U> mapper,
                                                       Function<U, ? extends Stream<? extends R>> func) {
        if (CollUtil.isEmpty(from)) {
            return new HashSet<>();
        }
        return from.stream().map(mapper).filter(Objects::nonNull).flatMap(func).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    /**
     * 根据键提取规则建立对象索引。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K> Map<K, T> convertMap(Collection<T> from, Function<T, K> keyFunc) {
        if (CollUtil.isEmpty(from)) {
            return new HashMap<>();
        }
        return convertMap(from, keyFunc, Function.identity());
    }

    /**
     * 根据键提取规则建立对象索引。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @param supplier 值提供函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K> Map<K, T> convertMap(Collection<T> from, Function<T, K> keyFunc, Supplier<? extends Map<K, T>> supplier) {
        if (CollUtil.isEmpty(from)) {
            return supplier.get();
        }
        return convertMap(from, keyFunc, Function.identity(), supplier);
    }

    /**
     * 根据键提取规则建立对象索引。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @param valueFunc 提取值的函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K, V> Map<K, V> convertMap(Collection<T> from, Function<T, K> keyFunc, Function<T, V> valueFunc) {
        if (CollUtil.isEmpty(from)) {
            return new HashMap<>();
        }
        return convertMap(from, keyFunc, valueFunc, (v1, v2) -> v1);
    }

    /**
     * 根据键提取规则建立对象索引。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @param valueFunc 提取值的函数
     * @param mergeFunction 键冲突时的值合并函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K, V> Map<K, V> convertMap(Collection<T> from, Function<T, K> keyFunc, Function<T, V> valueFunc, BinaryOperator<V> mergeFunction) {
        if (CollUtil.isEmpty(from)) {
            return new HashMap<>();
        }
        return convertMap(from, keyFunc, valueFunc, mergeFunction, HashMap::new);
    }

    /**
     * 根据键提取规则建立对象索引。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @param valueFunc 提取值的函数
     * @param supplier 值提供函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K, V> Map<K, V> convertMap(Collection<T> from, Function<T, K> keyFunc, Function<T, V> valueFunc, Supplier<? extends Map<K, V>> supplier) {
        if (CollUtil.isEmpty(from)) {
            return supplier.get();
        }
        return convertMap(from, keyFunc, valueFunc, (v1, v2) -> v1, supplier);
    }

    /**
     * 根据键提取规则建立对象索引。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @param valueFunc 提取值的函数
     * @param mergeFunction 键冲突时的值合并函数
     * @param supplier 值提供函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K, V> Map<K, V> convertMap(Collection<T> from, Function<T, K> keyFunc, Function<T, V> valueFunc, BinaryOperator<V> mergeFunction, Supplier<? extends Map<K, V>> supplier) {
        if (CollUtil.isEmpty(from)) {
            return new HashMap<>();
        }
        return from.stream().collect(Collectors.toMap(keyFunc, valueFunc, mergeFunction, supplier));
    }

    /**
     * 按键分组，保留同一个键对应的多个值。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K> Map<K, List<T>> convertMultiMap(Collection<T> from, Function<T, K> keyFunc) {
        if (CollUtil.isEmpty(from)) {
            return new HashMap<>();
        }
        return from.stream().collect(Collectors.groupingBy(keyFunc, Collectors.mapping(t -> t, Collectors.toList())));
    }

    /**
     * 按键分组，保留同一个键对应的多个值。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @param valueFunc 提取值的函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K, V> Map<K, List<V>> convertMultiMap(Collection<T> from, Function<T, K> keyFunc, Function<T, V> valueFunc) {
        return convertMultiMap(from, keyFunc, valueFunc, HashMap::new);
    }

    /**
     * 按键分组，保留同一个键对应的多个值。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @param valueFunc 提取值的函数
     * @param supplier 值提供函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K, V> Map<K, List<V>> convertMultiMap(Collection<T> from, Function<T, K> keyFunc,
                                                         Function<T, V> valueFunc,
                                                         Supplier<? extends Map<K, List<V>>> supplier) {
        if (CollUtil.isEmpty(from)) {
            return supplier.get();
        }
        return from.stream().collect(Collectors.groupingBy(keyFunc, supplier,
                Collectors.mapping(valueFunc, Collectors.toList())));
    }

    // 暂时没想好名字，先以 2 结尾噶
    /**
     * 转换多级映射表2。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @param valueFunc 提取值的函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K, V> Map<K, Set<V>> convertMultiMap2(Collection<T> from, Function<T, K> keyFunc, Function<T, V> valueFunc) {
        if (CollUtil.isEmpty(from)) {
            return new HashMap<>();
        }
        return from.stream().collect(Collectors.groupingBy(keyFunc, Collectors.mapping(valueFunc, Collectors.toSet())));
    }

    /**
     * 构建不可变的键值映射。
     *
     * @param <T> 数据类型
     * @param <K> 键的类型
     * @param from 源数据
     * @param keyFunc 提取键的函数
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    public static <T, K> Map<K, T> convertImmutableMap(Collection<T> from, Function<T, K> keyFunc) {
        if (CollUtil.isEmpty(from)) {
            return Collections.emptyMap();
        }
        ImmutableMap.Builder<K, T> builder = ImmutableMap.builder();
        from.forEach(item -> builder.put(keyFunc.apply(item), item));
        return builder.build();
    }

    /**
     * 对比老、新两个列表，找出新增、修改、删除的数据。
     *
     * @param <T> 数据类型
     * @param oldList 老列表
     * @param newList 新列表
     * @param sameFunc 对比函数，返回 true 表示相同，返回 false 表示不同 注意，same 是通过每个元素的“标识”，判断它们是不是同一个数据
     * @return [新增列表、修改列表、删除列表]
     * @since 1.0.0
     */
    public static <T> List<List<T>> diffList(Collection<T> oldList, Collection<T> newList,
                                             BiFunction<T, T, Boolean> sameFunc) {
        List<T> createList = new LinkedList<>(newList); // 默认都认为是新增的，后续会进行移除
        List<T> updateList = new ArrayList<>();
        List<T> deleteList = new ArrayList<>();

        // 通过以 oldList 为主遍历，找出 updateList 和 deleteList
        for (T oldObj : oldList) {
            // 1. 寻找是否有匹配的
            T foundObj = null;
            for (Iterator<T> iterator = createList.iterator(); iterator.hasNext(); ) {
                T newObj = iterator.next();
                // 1.1 不匹配，则直接跳过
                if (!sameFunc.apply(oldObj, newObj)) {
                    continue;
                }
                // 1.2 匹配，则移除，并结束寻找
                iterator.remove();
                foundObj = newObj;
                break;
            }
            // 2. 匹配添加到 updateList；不匹配则添加到 deleteList 中
            if (foundObj != null) {
                updateList.add(foundObj);
            } else {
                deleteList.add(oldObj);
            }
        }
        return asList(createList, updateList, deleteList);
    }

    /**
     * 判断是否包含任一候选元素。
     *
     * @param source 源数据
     * @param candidates 候选人
     * @return 包含任一候选元素时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean containsAny(Collection<?> source, Collection<?> candidates) {
        return org.springframework.util.CollectionUtils.containsAny(source, candidates);
    }

    /**
     * 获取首个。
     *
     * @param <T> 数据类型
     * @param from 源数据
     * @return 首个
     * @since 1.0.0
     */
    public static <T> T getFirst(List<T> from) {
        return !CollectionUtil.isEmpty(from) ? from.get(0) : null;
    }

    /**
     * 查找首个满足条件的元素。
     *
     * @param <T> 数据类型
     * @param from 源数据
     * @param predicate 匹配条件
     * @return 首个满足条件的元素
     * @since 1.0.0
     */
    public static <T> T findFirst(Collection<T> from, Predicate<T> predicate) {
        return findFirst(from, predicate, Function.identity());
    }

    /**
     * 查找首个满足条件的元素。
     *
     * @param <T> 数据类型
     * @param <U> 目标类型
     * @param from 源数据
     * @param predicate 匹配条件
     * @param func 转换函数
     * @return 首个满足条件的元素，未匹配时为 null
     * @since 1.0.0
     */
    public static <T, U> U findFirst(Collection<T> from, Predicate<T> predicate, Function<T, U> func) {
        if (CollUtil.isEmpty(from)) {
            return null;
        }
        return from.stream().filter(predicate).findFirst().map(func).orElse(null);
    }

    /**
     * 获取最大值。
     *
     * @param <T> 数据类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param valueFunc 提取值的函数
     * @return 最大值，未匹配时为 null
     * @since 1.0.0
     */
    public static <T, V extends Comparable<? super V>> V getMaxValue(Collection<T> from, Function<T, V> valueFunc) {
        if (CollUtil.isEmpty(from)) {
            return null;
        }
        assert !from.isEmpty(); // 断言，避免告警
        T t = from.stream().max(Comparator.comparing(valueFunc)).get();
        return valueFunc.apply(t);
    }

    /**
     * 获取最小值。
     *
     * @param <T> 数据类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param valueFunc 提取值的函数
     * @return 最小值，未匹配时为 null
     * @since 1.0.0
     */
    public static <T, V extends Comparable<? super V>> V getMinValue(List<T> from, Function<T, V> valueFunc) {
        if (CollUtil.isEmpty(from)) {
            return null;
        }
        assert from.size() > 0; // 断言，避免告警
        T t = from.stream().min(Comparator.comparing(valueFunc)).get();
        return valueFunc.apply(t);
    }

    /**
     * 获取最小对象。
     *
     * @param <T> 数据类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param valueFunc 提取值的函数
     * @return 最小对象，未匹配时为 null
     * @since 1.0.0
     */
    public static <T, V extends Comparable<? super V>> T getMinObject(List<T> from, Function<T, V> valueFunc) {
        if (CollUtil.isEmpty(from)) {
            return null;
        }
        assert from.size() > 0; // 断言，避免告警
        return from.stream().min(Comparator.comparing(valueFunc)).get();
    }

    /**
     * 汇总各项提取出的数值。
     *
     * @param <T> 数据类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param valueFunc 提取值的函数
     * @param accumulator 累加器
     * @return 各元素对应数值的总和
     * @since 1.0.0
     */
    public static <T, V extends Comparable<? super V>> V getSumValue(Collection<T> from, Function<T, V> valueFunc,
                                                                     BinaryOperator<V> accumulator) {
        return getSumValue(from, valueFunc, accumulator, null);
    }

    /**
     * 汇总各项提取出的数值。
     *
     * @param <T> 数据类型
     * @param <V> 值的类型
     * @param from 源数据
     * @param valueFunc 提取值的函数
     * @param accumulator 累加器
     * @param defaultValue 默认值
     * @return 各元素对应数值的总和
     * @since 1.0.0
     */
    public static <T, V extends Comparable<? super V>> V getSumValue(Collection<T> from, Function<T, V> valueFunc,
                                                                     BinaryOperator<V> accumulator, V defaultValue) {
        if (CollUtil.isEmpty(from)) {
            return defaultValue;
        }
        assert !from.isEmpty(); // 断言，避免告警
        return from.stream().map(valueFunc).filter(Objects::nonNull).reduce(accumulator).orElse(defaultValue);
    }

    /**
     * 仅在元素非空时加入集合。
     *
     * @param <T> 数据类型
     * @param coll 参与处理的元素集合
     * @param item 当前元素
     * @since 1.0.0
     */
    public static <T> void addIfNotNull(Collection<T> coll, T item) {
        if (item == null) {
            return;
        }
        coll.add(item);
    }

    /**
     * 构建只包含单个元素的集合。
     *
     * @param <T> 数据类型
     * @param obj 待处理对象
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T> Collection<T> singleton(T obj) {
        return obj == null ? Collections.emptyList() : Collections.singleton(obj);
    }

    /**
     * 创建数组列表。
     *
     * @param <T> 数据类型
     * @param list 数据列表
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T> List<T> newArrayList(List<List<T>> list) {
        return list.stream().filter(Objects::nonNull).flatMap(Collection::stream).collect(Collectors.toList());
    }

    /**
     * 转换为 LinkedHashSet。
     *
     * @param <T> 元素类型
     * @param elementType 集合中元素类型
     * @param value 被转换的值
     * @return {@link LinkedHashSet}
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    public static <T> LinkedHashSet<T> toLinkedHashSet(Class<T> elementType, Object value) {
        return (LinkedHashSet<T>) toCollection(LinkedHashSet.class, elementType, value);
    }

    /**
     * 按深度优先顺序遍历节点。
     *
     * @param node 流程节点
     * @param graph 按键组织的映射数据
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean dfs(Long node, Map<Long, Set<Long>> graph) {
        return dfs(node, graph, new HashSet<>(), new HashSet<>());
    }

    /**
     * 按深度优先顺序遍历节点。
     *
     * @param node 流程节点
     * @param graph 按键组织的映射数据
     * @param visited 参与处理的元素集合
     * @param inStack 参与处理的元素集合
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    private static boolean dfs(Long node, Map<Long, Set<Long>> graph, Set<Long> visited, Set<Long> inStack) {
        if (inStack.contains(node)) {
            return true;
        }
        if (visited.contains(node)) {
            return false;
        }
        visited.add(node);
        inStack.add(node);
        Set<Long> neighbors = graph.getOrDefault(node, Collections.emptySet());
        for (Long neighbor : neighbors) {
            if (dfs(neighbor, graph, visited, inStack)) {
                return true;
            }
        }
        inStack.remove(node);
        return false;
    }

    /**
     * 把单元素 head 与集合 tail 合并成新 List（head 在前，tail 顺序保留）
     *
     * @param <T> 数据类型
     * @param head 表头信息
     * @param tail 参与处理的元素集合
     * @return 匹配记录列表
     * @since 1.0.0
     */
    public static <T> List<T> of(T head, Collection<T> tail) {
        List<T> list = new ArrayList<>();
        list.add(head);
        CollUtil.addAll(list, tail);
        return list;
    }

}
