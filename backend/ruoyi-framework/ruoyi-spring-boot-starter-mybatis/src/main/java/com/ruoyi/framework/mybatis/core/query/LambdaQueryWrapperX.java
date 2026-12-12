package com.ruoyi.framework.mybatis.core.query;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.util.collection.ArrayUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.function.Consumer;

/**
 * 拓展 MyBatis Plus QueryWrapper 类，主要增加如下功能：
 *
 * <p>
 * 1. 拼接条件的方法，增加 xxxIfPresent 方法，用于判断值不存在的时候，不要拼接到条件中。
 *
 * @param <T> 数据类型
 * @author HuWillis
 * @since 1.0.0
 */
public class LambdaQueryWrapperX<T> extends LambdaQueryWrapper<T> {

    /**
     * 参数有效时追加模糊匹配条件。
     *
     * @param column 列名
     * @param val 比较值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> likeIfPresent(SFunction<T, ?> column, String val) {
        if (StringUtils.hasText(val)) {
            return (LambdaQueryWrapperX<T>) super.like(column, val);
        }
        return this;
    }

    /**
     * 参数有效时追加前缀匹配条件。
     *
     * @param column 列名
     * @param val 比较值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> likeRightIfPresent(SFunction<T, ?> column, String val) {
        if (StringUtils.hasText(val)) {
            return (LambdaQueryWrapperX<T>) super.likeRight(column, val);
        }
        return this;
    }

    /**
     * 参数有效时追加集合包含条件。
     *
     * @param column 列名
     * @param values 值集合
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> inIfPresent(SFunction<T, ?> column, Collection<?> values) {
        if (ObjectUtil.isAllNotEmpty(values) && !ArrayUtil.isEmpty(values)) {
            return (LambdaQueryWrapperX<T>) super.in(column, values);
        }
        return this;
    }

    /**
     * 参数有效时追加集合包含条件。
     *
     * @param column 列名
     * @param values 值集合
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> inIfPresent(SFunction<T, ?> column, Object... values) {
        if (ObjectUtil.isAllNotEmpty(values) && !ArrayUtil.isEmpty(values)) {
            return (LambdaQueryWrapperX<T>) super.in(column, values);
        }
        return this;
    }

    /**
     * 参数有效时追加相等条件。
     *
     * @param column 列名
     * @param val 比较值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> eqIfPresent(SFunction<T, ?> column, Object val) {
        if (ObjectUtil.isNotEmpty(val)) {
            return (LambdaQueryWrapperX<T>) super.eq(column, val);
        }
        return this;
    }

    /**
     * 参数有效时追加不等条件。
     *
     * @param column 列名
     * @param val 比较值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> neIfPresent(SFunction<T, ?> column, Object val) {
        if (ObjectUtil.isNotEmpty(val)) {
            return (LambdaQueryWrapperX<T>) super.ne(column, val);
        }
        return this;
    }

    /**
     * 参数有效时追加大于条件。
     *
     * @param column 列名
     * @param val 比较值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> gtIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.gt(column, val);
        }
        return this;
    }

    /**
     * 参数有效时追加大于等于条件。
     *
     * @param column 列名
     * @param val 比较值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> geIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.ge(column, val);
        }
        return this;
    }

    /**
     * 参数有效时追加小于条件。
     *
     * @param column 列名
     * @param val 比较值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> ltIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.lt(column, val);
        }
        return this;
    }

    /**
     * 参数有效时追加小于等于条件。
     *
     * @param column 列名
     * @param val 比较值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> leIfPresent(SFunction<T, ?> column, Object val) {
        if (val != null) {
            return (LambdaQueryWrapperX<T>) super.le(column, val);
        }
        return this;
    }

    /**
     * 参数有效时追加范围筛选条件。
     *
     * @param column 列名
     * @param val1 第一个边界值
     * @param val2 第二个边界值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> betweenIfPresent(SFunction<T, ?> column, Object val1, Object val2) {
        if (val1 != null && val2 != null) {
            return (LambdaQueryWrapperX<T>) super.between(column, val1, val2);
        }
        if (val1 != null) {
            return (LambdaQueryWrapperX<T>) ge(column, val1);
        }
        if (val2 != null) {
            return (LambdaQueryWrapperX<T>) le(column, val2);
        }
        return this;
    }

    /**
     * 参数有效时追加范围筛选条件。
     *
     * @param column 列名
     * @param values 值集合
     * @return 追加区间条件后的查询构造器
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> betweenIfPresent(SFunction<T, ?> column, Object[] values) {
        Object val1 = ArrayUtils.get(values, 0);
        Object val2 = ArrayUtils.get(values, 1);
        return betweenIfPresent(column, val1, val2);
    }

    /**
     * 拼接两个闭区间的重叠条件。
     *
     * <p>记录区间与查询区间重叠的条件为：记录开始值小于等于查询结束值，
     * 且记录结束值大于等于查询开始值。不能使用单字段 {@code BETWEEN} 代替，
     * 否则会漏掉完整覆盖查询区间的记录。</p>
     *
     * @param beginColumn 记录开始值字段
     * @param endColumn 记录结束值字段
     * @param times 查询闭区间
     * @return 查询条件
     * @since 1.0.0
     */
    public LambdaQueryWrapperX<T> betweenIfPresent(
            SFunction<T, ?> beginColumn, SFunction<T, ?> endColumn, LocalDateTime[] times) {
        return leIfPresent(beginColumn, ArrayUtils.get(times, 1))
                .geIfPresent(endColumn, ArrayUtils.get(times, 0));
    }

    // ========== 重写父类方法，方便链式调用 ==========

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> eq(boolean condition, SFunction<T, ?> column, Object val) {
        super.eq(condition, column, val);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> eq(SFunction<T, ?> column, Object val) {
        super.eq(column, val);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> orderByDesc(SFunction<T, ?> column) {
        super.orderByDesc(true, column);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> last(String lastSql) {
        super.last(lastSql);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> in(SFunction<T, ?> column, Collection<?> coll) {
        super.in(column, coll);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> exists(boolean condition, String existsSql, Object... values) {
        super.exists(condition, existsSql, values);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> notExists(boolean condition, String existsSql, Object... values) {
        super.notExists(condition, existsSql, values);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> and(boolean condition, Consumer<LambdaQueryWrapper<T>> consumer) {
        super.and(condition, consumer);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> or(boolean condition, Consumer<LambdaQueryWrapper<T>> consumer) {
        super.or(condition, consumer);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> nested(boolean condition, Consumer<LambdaQueryWrapper<T>> consumer) {
        super.nested(condition, consumer);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public LambdaQueryWrapperX<T> not(boolean condition, Consumer<LambdaQueryWrapper<T>> consumer) {
        super.not(condition, consumer);
        return this;
    }

}
