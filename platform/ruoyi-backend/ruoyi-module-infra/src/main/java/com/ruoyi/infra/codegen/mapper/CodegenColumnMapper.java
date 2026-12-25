package com.ruoyi.infra.codegen.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 查询和维护代码生成列记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface CodegenColumnMapper extends BaseMapperX<CodegenColumnDO> {

    /**
     * 按表编号查询记录列表。
     *
     * @param tableId 表编号
     * @return 代码生成 column 字段定义列表
     * @since 1.0.0
     */
    default List<CodegenColumnDO> selectListByTableId(Long tableId) {
        return selectList(new LambdaQueryWrapperX<CodegenColumnDO>()
                .eq(CodegenColumnDO::getTableId, tableId)
                .orderByAsc(CodegenColumnDO::getOrdinalPosition));
    }

    /**
     * 按表编号删除记录列表。
     *
     * @param tableId 表编号
     * @since 1.0.0
     */
    default void deleteListByTableId(Long tableId) {
        delete(CodegenColumnDO::getTableId, tableId);
    }

    /**
     * 按表编号删除记录列表。
     *
     * @param tableIds 表格编号集合
     * @since 1.0.0
     */
    default void deleteListByTableId(Collection<Long> tableIds) {
        delete(new LambdaQueryWrapperX<CodegenColumnDO>()
               .in(CodegenColumnDO::getTableId, tableIds));
    }

    /**
     * 一次读取主表下所有子表的列，保证每张子表内的列序与单表查询一致。
     *
     * @param tableIds 子表编号
     * @return 按表编号和列位置排序的字段
     * @since 1.0.0
     */
    default List<CodegenColumnDO> selectListByTableIds(Collection<Long> tableIds) {
        if (tableIds.isEmpty()) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapperX<CodegenColumnDO>()
                .in(CodegenColumnDO::getTableId, tableIds)
                .orderByAsc(CodegenColumnDO::getTableId, CodegenColumnDO::getOrdinalPosition));
    }

}
