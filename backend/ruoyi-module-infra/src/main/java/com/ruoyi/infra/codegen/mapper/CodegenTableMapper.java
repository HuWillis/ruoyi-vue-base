package com.ruoyi.infra.codegen.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.infra.codegen.model.vo.table.CodegenTablePageReqVO;
import com.ruoyi.infra.codegen.model.entity.CodegenTableDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护代码生成表格记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface CodegenTableMapper extends BaseMapperX<CodegenTableDO> {

    /**
     * 按表名和数据源配置编号查询记录。
     *
     * @param tableName 表名
     * @param dataSourceConfigId 数据源配置编号
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default CodegenTableDO selectByTableNameAndDataSourceConfigId(String tableName, Long dataSourceConfigId) {
        return selectOne(CodegenTableDO::getTableName, tableName,
                CodegenTableDO::getDataSourceConfigId, dataSourceConfigId);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param pageReqVO 管理端表定义分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<CodegenTableDO> selectPage(CodegenTablePageReqVO pageReqVO) {
        return selectPage(pageReqVO, new LambdaQueryWrapperX<CodegenTableDO>()
                .likeIfPresent(CodegenTableDO::getTableName, pageReqVO.getTableName())
                .likeIfPresent(CodegenTableDO::getTableComment, pageReqVO.getTableComment())
                .likeIfPresent(CodegenTableDO::getClassName, pageReqVO.getClassName())
                .betweenIfPresent(CodegenTableDO::getCreateTime, pageReqVO.getCreateTime())
                .orderByDesc(CodegenTableDO::getUpdateTime));
    }

    /**
     * 按数据源配置编号查询记录列表。
     *
     * @param dataSourceConfigId 数据源配置编号
     * @return 代码生成 table 表定义列表
     * @since 1.0.0
     */
    default List<CodegenTableDO> selectListByDataSourceConfigId(Long dataSourceConfigId) {
        return selectList(CodegenTableDO::getDataSourceConfigId, dataSourceConfigId);
    }

    /**
     * 按模板类型和主表表格编号查询记录列表。
     *
     * @param templateType 模版类型
     * @param masterTableId 主表的编号
     * @return 代码生成 table 表定义列表
     * @since 1.0.0
     */
    default List<CodegenTableDO> selectListByTemplateTypeAndMasterTableId(Integer templateType, Long masterTableId) {
        return selectList(CodegenTableDO::getTemplateType, templateType,
                CodegenTableDO::getMasterTableId, masterTableId);
    }

}
