package com.ruoyi.framework.mybatis.core.mapper;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.segments.MergeSegments;
import com.baomidou.mybatisplus.core.metadata.MapperProxyMetadata;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.core.toolkit.MybatisUtils;
import com.ruoyi.framework.mybatis.core.injector.SelectForUpdateMethod;
import com.ruoyi.framework.mybatis.core.util.MyBatisUtils;
import org.apache.ibatis.binding.MapperMethod;

import java.util.List;

/**
 * 在 Mapper 包内执行锁定读，避免将内部查询公开为 Mapper 接口方法。
 *
 * @author HuWillis
 * @since 1.0.0
 */
final class ForUpdateQuery {

    /**
     * 仅提供静态查询方法。
     *
     * @since 1.0.0
     */
    private ForUpdateQuery() {
    }

    /**
     * 执行锁定读的内置查询，见 {@link SelectForUpdateMethod}。
     *
     * @param <T> 实体类型
     * @param <E> 元素类型
     * @param mapper 发起查询的 Mapper 代理
     * @param kind 内置查询的类型
     * @param queryWrapper 查询条件
     * @param id 主键；仅 {@link SelectForUpdateMethod.Kind#LOCK} 使用，为 null 时不限制
     * @return 实体或主键列表
     * @since 1.0.0
     */
    static <T, E> List<E> selectList(BaseMapperX<T> mapper, SelectForUpdateMethod.Kind kind,
                                     LambdaQueryWrapper<T> queryWrapper, Object id) {
        // 1. 校验查询条件
        checkForUpdateWrapper(queryWrapper);
        // 2. 构建参数：查询条件、主键；首行主键查询由分页插件限制为 1 条，不查询总数
        MapperMethod.ParamMap<Object> param = new MapperMethod.ParamMap<>();
        param.put(Constants.WRAPPER, queryWrapper);
        param.put(SelectForUpdateMethod.PARAM_ID, id);
        if (kind == SelectForUpdateMethod.Kind.FIRST_IDS) {
            param.put("page", MyBatisUtils.buildPage(0, 1, false));
        }
        // 3. 通过 SqlSession 执行内置查询：未在 Mapper 接口声明，MappedStatement 编号为 Mapper 接口名 + 方法名
        MapperProxyMetadata mapperProxyMetadata = MybatisUtils.getMapperProxy(mapper);
        return mapperProxyMetadata.getSqlSession().selectList(
                mapperProxyMetadata.getMapperInterface().getName() + Constants.DOT + kind.getMethod(), param);
    }

    /**
     * 校验锁定读的查询条件：内置查询只使用实体条件、普通条件与排序。
     *
     * @param queryWrapper 查询条件
     * @since 1.0.0
     */
    private static void checkForUpdateWrapper(LambdaQueryWrapper<?> queryWrapper) {
        if (queryWrapper == null) {
            throw new IllegalArgumentException("锁定读的查询条件不能为空");
        }
        // 校验 last：设置 last 时，Wrapper 的 SQL 片段比条件表达式多出 last 部分
        MergeSegments expression = queryWrapper.getExpression();
        if (ObjectUtil.notEqual(queryWrapper.getSqlSegment(), expression.getSqlSegment())) {
            throw new IllegalArgumentException("锁定读的查询条件不能使用 last");
        }
        // 校验 groupBy、having：内置查询不生成这两部分
        if (CollUtil.isNotEmpty(expression.getGroupBy()) || CollUtil.isNotEmpty(expression.getHaving())) {
            throw new IllegalArgumentException("锁定读的查询条件不能使用 groupBy、having");
        }
        // 校验参数别名：内置查询的模板固定使用 ew 作为参数名
        if (ObjectUtil.notEqual(Constants.WRAPPER, queryWrapper.getParamAlias())) {
            throw new IllegalArgumentException("锁定读的查询条件不能设置参数别名");
        }
    }
}
