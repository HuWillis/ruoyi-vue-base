package com.ruoyi.framework.mybatis.core.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.func.Func1;
import cn.hutool.core.lang.func.LambdaUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.model.SortingField;
import com.ruoyi.framework.mybatis.core.enums.DbTypeEnum;
import com.ruoyi.framework.mybatis.core.query.MPJLambdaWrapperX;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.sf.jsqlparser.expression.Alias;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.schema.Table;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.baomidou.mybatisplus.core.toolkit.MybatisUtils.getMapperProxy;

/**
 * MyBatis 工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class MyBatisUtils {

    /**
     * MySQL模式匹配使用的转义字符。
     *
     * @since 1.0.0
     */
    private static final String MYSQL_ESCAPE_CHARACTER = "`";

    /**
     * 用于限制动态列名字符范围的正则表达式。
     *
     * @since 1.0.0
     */
    private static final Pattern SAFE_COLUMN_NAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]++(?:\\.[a-zA-Z0-9_]++)*+$");

    /**
     * 集合查找表达式的目标值占位符。
     *
     * @since 1.0.0
     */
    private static final String FIND_IN_SET_VALUE_PLACEHOLDER = "#{value}";

    /**
     * 集合查找表达式的列名占位符。
     *
     * @since 1.0.0
     */
    private static final String FIND_IN_SET_COLUMN_PLACEHOLDER = "#{column}";

    /**
     * 根据分页参数构建数据库查询分页对象。
     *
     * @param <T> 数据类型
     * @param pageParam 分页参数
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    public static <T> Page<T> buildPage(PageParam pageParam) {
        return buildPage(pageParam, null);
    }

    /**
     * 根据分页参数构建数据库查询分页对象。
     *
     * @param <T> 数据类型
     * @param pageParam 分页参数
     * @param sortingFields 参与处理的元素集合
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    public static <T> Page<T> buildPage(PageParam pageParam, Collection<SortingField> sortingFields) {
        // 页码 + 数量
        Page<T> page = new Page<>(pageParam.getPageNo(), pageParam.getPageSize());
        page.setOptimizeJoinOfCountSql(false); // 关联 issue：https://gitee.com/zhijiantianya/yudao-cloud/issues/ID2QLL
        // 排序字段
        if (CollUtil.isNotEmpty(sortingFields)) {
            for (SortingField sortingField : sortingFields) {
                String columnName = buildSafeOrderColumn(sortingField.getField());
                if (columnName == null) {
                    continue;
                }
                page.addOrder(new OrderItem().setAsc(isAscOrder(sortingField.getOrder())).setColumn(columnName));
            }
        }
        return page;
    }

    /**
     * 构建指定偏移量的分页对象。
     *
     * @param <T> 记录类型
     * @param offset 偏移量，负数按 0 处理，不要求是每页条数的整数倍
     * @param size 每页条数
     * @param searchCount 是否查询总数
     * @return 分页对象
     * @since 1.0.0
     */
    public static <T> Page<T> buildPage(long offset, long size, boolean searchCount) {
        return new Page<T>(1, size, searchCount) {

            /**
             * {@inheritDoc}
             *
             * @since 1.0.0
             */
            @Override
            public long offset() {
                return Math.max(offset, 0);
            }

        };
    }

    /**
     * 向查询中添加排序条件。
     *
     * @param <T> 数据类型
     * @param wrapper 查询条件
     * @param sortingFields 参与处理的元素集合
     * @since 1.0.0
     */
    public static <T> void addOrder(Wrapper<T> wrapper, Collection<SortingField> sortingFields) {
        if (CollUtil.isEmpty(sortingFields)) {
            return;
        }
        if (wrapper instanceof QueryWrapper<?>) {
            QueryWrapper<T> query = (QueryWrapper<T>) wrapper;
            for (SortingField sortingField : sortingFields) {
                String columnName = buildSafeOrderColumn(sortingField.getField());
                if (columnName == null) {
                    continue;
                }
                query.orderBy(true, isAscOrder(sortingField.getOrder()), columnName);
            }
        } else if (wrapper instanceof LambdaQueryWrapper<?>) {
            // LambdaQueryWrapper 不直接支持字符串字段排序，使用 last 方法拼接 ORDER BY
            LambdaQueryWrapper<T> lambdaQuery = (LambdaQueryWrapper<T>) wrapper;
            StringBuilder orderBy = new StringBuilder();
            for (SortingField sortingField : sortingFields) {
                String columnName = buildSafeOrderColumn(sortingField.getField());
                if (columnName == null) {
                    continue;
                }
                if (StrUtil.isNotEmpty(orderBy)) {
                    orderBy.append(", ");
                }
                orderBy.append(columnName).append(" ").append(getOrderDirection(sortingField.getOrder()));
            }
            if (StrUtil.isNotEmpty(orderBy)) {
                lambdaQuery.last("ORDER BY " + orderBy);
            }
            // 另外个思路：https://blog.csdn.net/m0_59084856/article/details/138450913
        } else {
            throw new IllegalArgumentException("Unsupported wrapper type: " + wrapper.getClass().getName());
        }

    }

    /**
     * 向查询中添加排序条件。
     *
     * @param <T> 数据类型
     * @param <S> 源对象类型
     * @param wrapper 查询条件
     * @param column 列名
     * @param sortingField 排序字段 DTO
     * @since 1.0.0
     */
    public static <T, S> void addOrder(MPJLambdaWrapperX<T> wrapper, SFunction<S, ?> column,
                                       SortingField sortingField) {
        wrapper.orderBy(true, isAscOrder(sortingField.getOrder()), column);
    }

    /**
     * 判断排序方向是否为升序。
     *
     * @param order 顺序
     * @return 排序方向为升序时为 true，否则为 false
     * @since 1.0.0
     */
    public static boolean isAscOrder(String order) {
        return SortingField.ORDER_ASC.equals(order);
    }

    /**
     * 读取排序方向。
     *
     * @param order 顺序
     * @return 排序方向
     * @since 1.0.0
     */
    public static String getOrderDirection(String order) {
        return isAscOrder(order) ? "ASC" : "DESC";
    }

    /**
     * 构建通过校验的排序列名。
     *
     * @param field 字段
     * @return 通过校验的排序列名，未匹配时为 null
     * @since 1.0.0
     */
    private static String buildSafeOrderColumn(String field) {
        String columnName = StrUtil.toUnderlineCase(field);
        if (StrUtil.isEmpty(columnName) || !SAFE_COLUMN_NAME_PATTERN.matcher(columnName).matches()) {
            return null;
        }
        return columnName;
    }

    /**
     * 将拦截器添加到链中。
     * <p>
     * 由于 MybatisPlusInterceptor 不支持添加拦截器，所以只能全量设置
     *
     * @param interceptor 链
     * @param inner 拦截器
     * @param index 位置
     * @since 1.0.0
     */
    public static void addInterceptor(MybatisPlusInterceptor interceptor, InnerInterceptor inner, int index) {
        List<InnerInterceptor> inners = new ArrayList<>(interceptor.getInterceptors());
        inners.add(index, inner);
        interceptor.setInterceptors(inners);
    }

    /**
     * 获取 Table 对应的表名。
     *
     * <p>
     * 兼容 MySQL 转义表名 `t_xxx`
     *
     * @param table 表
     * @return 去除转移字符后的表名
     * @since 1.0.0
     */
    public static String getTableName(Table table) {
        String tableName = table.getName();
        if (tableName.startsWith(MYSQL_ESCAPE_CHARACTER) && tableName.endsWith(MYSQL_ESCAPE_CHARACTER)) {
            tableName = tableName.substring(1, tableName.length() - 1);
        }
        return tableName;
    }

    /**
     * 构建 Column 对象。
     *
     * @param tableName 表名
     * @param tableAlias 别名
     * @param column 字段名
     * @return Column 对象
     * @since 1.0.0
     */
    public static Column buildColumn(String tableName, Alias tableAlias, String column) {
        if (tableAlias != null) {
            tableName = tableAlias.getName();
        }
        return new Column(tableName + StringPool.DOT + column);
    }

    /**
     * 跨数据库的 find_in_set 实现。
     *
     * @param columnName 字段名称
     * @return sql
     * @since 1.0.0
     */
    public static String findInSet(String columnName) {
        return findInSet(columnName, 0);
    }

    /**
     * 跨数据库的 find_in_set 实现，适用于同一个 apply 语句中有多个参数的场景。
     *
     * @param columnName 字段名称
     * @param paramIndex apply 参数序号
     * @return sql
     * @since 1.0.0
     */
    public static String findInSetWithParamIndex(String columnName, int paramIndex) {
        return findInSet(columnName, paramIndex);
    }

    /**
     * 跨数据库的 find_in_set 实现，适用于同一字段匹配多个参数的场景。
     * <p>
     * 每个参数生成一个 find_in_set 条件，并使用 OR 连接。
     *
     * @param columnName 字段名称
     * @param values 参数集合
     * @return sql
     * @since 1.0.0
     */
    public static String findInSet(String columnName, Collection<?> values) {
        return findInSet(JdbcUtils.getDbType(), columnName, values);
    }

    /**
     * 构造判断列值包含指定元素的查询条件。
     *
     * @param dbType 数据库类型
     * @param columnName 列名
     * @param values 值集合
     * @return 判断集合包含关系的SQL表达式
     * @since 1.0.0
     */
    static String findInSet(DbType dbType, String columnName, Collection<?> values) {
        if (CollUtil.isEmpty(values)) {
            throw new IllegalArgumentException("Values cannot be empty");
        }
        return IntStream.range(0, values.size())
                .mapToObj(index -> findInSet(dbType, columnName, index))
                .collect(Collectors.joining(" OR "));
    }

    /**
     * 构造判断列值包含指定元素的查询条件。
     *
     * @param columnName 列名
     * @param paramIndex 参数索引
     * @return 判断集合包含关系的SQL表达式
     * @since 1.0.0
     */
    private static String findInSet(String columnName, int paramIndex) {
        DbType dbType = JdbcUtils.getDbType();
        return findInSet(dbType, columnName, paramIndex);
    }

    /**
     * 构造判断列值包含指定元素的查询条件。
     *
     * @param dbType 数据库类型
     * @param columnName 列名
     * @param paramIndex 参数索引
     * @return 判断集合包含关系的SQL表达式
     * @since 1.0.0
     */
    static String findInSet(DbType dbType, String columnName, int paramIndex) {
        if (!isSafeColumnName(columnName)) {
            throw new IllegalArgumentException("Invalid column name: " + columnName);
        }
        if (paramIndex < 0) {
            throw new IllegalArgumentException("Invalid param index: " + paramIndex);
        }
        return DbTypeEnum.getFindInSetTemplate(dbType)
                .replace(FIND_IN_SET_COLUMN_PLACEHOLDER, columnName)
                .replace(FIND_IN_SET_VALUE_PLACEHOLDER, "{" + paramIndex + "}");
    }

    /**
     * 判断表名或列名是否只包含字母、数字、下划线及层级分隔点。
     *
     * @param columnName 表名或列名，可带表别名前缀
     * @return 是否满足安全标识符格式
     * @since 1.0.0
     */
    static boolean isSafeColumnName(String columnName) {
        return StrUtil.isNotEmpty(columnName) && SAFE_COLUMN_NAME_PATTERN.matcher(columnName).matches();
    }

    /**
     * 将驼峰命名转换为下划线命名。
     * <p>
     * 使用场景：
     * 1. <a href="https://gitee.com/zhijiantianya/ruoyi-vue-pro/pulls/1357/files">fix:修复"商品统计聚合函数的别名与排序字段不符"导致的 SQL 异常</a>
     *
     * @param <T> 数据类型
     * @param func 字段名函数(驼峰命名)
     * @return 字段名(下划线命名)
     * @since 1.0.0
     */
    public static <T> String toUnderlineCase(Func1<T, ?> func) {
        String fieldName = LambdaUtil.getFieldName(func);
        return StrUtil.toUnderlineCase(fieldName);
    }

    /**
     * MyBatis-Plus 批量写入使用独立执行器。清除调用方事务内的一级缓存，避免重复查询仍命中写入前的结果。
     * 未开启事务同步时，Spring 不会在两次 Mapper 调用间复用会话。
     *
     * @param mapper 发起批量写入的 Mapper
     * @since 1.0.0
     */
    public static void clearLocalCache(BaseMapper<?> mapper) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            getMapperProxy(mapper).getSqlSession().clearCache();
        }
    }

}
