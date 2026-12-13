package com.ruoyi.framework.mybatis.core.query;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ArrayUtils;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;

/**
 * 拓展 MyBatis Plus QueryWrapper 类，主要增加如下功能：
 * <p>
 * 1. 拼接条件的方法，增加 xxxIfPresent 方法，用于判断值不存在的时候，不要拼接到条件中。
 *
 * @param <T> 数据类型
 * @author HuWillis
 * @since 1.0.0
 */
public class QueryWrapperX<T> extends QueryWrapper<T> {

    /**
     * 参数有效时追加模糊匹配条件。
     *
     * @param column 列名
     * @param val 比较值
     * @return 当前实例，可继续链式调用
     * @since 1.0.0
     */
    public QueryWrapperX<T> likeIfPresent(String column, String val) {
        if (StringUtils.hasText(val)) {
            return (QueryWrapperX<T>) super.like(column, val);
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
    public QueryWrapperX<T> likeRightIfPresent(String column, String val) {
        if (StringUtils.hasText(val)) {
            return (QueryWrapperX<T>) super.likeRight(column, val);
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
    public QueryWrapperX<T> inIfPresent(String column, Collection<?> values) {
        if (!CollectionUtils.isEmpty(values)) {
            return (QueryWrapperX<T>) super.in(column, values);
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
    public QueryWrapperX<T> inIfPresent(String column, Object... values) {
        if (!ArrayUtils.isEmpty(values)) {
            return (QueryWrapperX<T>) super.in(column, values);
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
    public QueryWrapperX<T> eqIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.eq(column, val);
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
    public QueryWrapperX<T> neIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.ne(column, val);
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
    public QueryWrapperX<T> gtIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.gt(column, val);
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
    public QueryWrapperX<T> geIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.ge(column, val);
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
    public QueryWrapperX<T> ltIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.lt(column, val);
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
    public QueryWrapperX<T> leIfPresent(String column, Object val) {
        if (val != null) {
            return (QueryWrapperX<T>) super.le(column, val);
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
    public QueryWrapperX<T> betweenIfPresent(String column, Object val1, Object val2) {
        if (val1 != null && val2 != null) {
            return (QueryWrapperX<T>) super.between(column, val1, val2);
        }
        if (val1 != null) {
            return (QueryWrapperX<T>) ge(column, val1);
        }
        if (val2 != null) {
            return (QueryWrapperX<T>) le(column, val2);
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
    public QueryWrapperX<T> betweenIfPresent(String column, Object[] values) {
        Object val1 = values != null && values.length > 0 ? values[0] : null;
        Object val2 = values != null && values.length > 1 ? values[1] : null;
        return betweenIfPresent(column, val1, val2);
    }

    // ========== 重写父类方法，方便链式调用 ==========

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public QueryWrapperX<T> eq(boolean condition, String column, Object val) {
        super.eq(condition, column, val);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public QueryWrapperX<T> eq(String column, Object val) {
        super.eq(column, val);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public QueryWrapperX<T> orderByDesc(String column) {
        super.orderByDesc(true, column);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public QueryWrapperX<T> last(String lastSql) {
        super.last(lastSql);
        return this;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public QueryWrapperX<T> in(String column, Collection<?> coll) {
        super.in(column, coll);
        return this;
    }

}
