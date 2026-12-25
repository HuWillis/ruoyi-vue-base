package com.ruoyi.infra.codegen.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.dict.spi.DictDataValidator;
import com.ruoyi.framework.mybatis.core.util.JdbcUtils;
import com.ruoyi.infra.codegen.model.vo.CodegenCreateListReqVO;
import com.ruoyi.infra.codegen.model.vo.CodegenUpdateReqVO;
import com.ruoyi.infra.codegen.model.vo.column.CodegenColumnSaveReqVO;
import com.ruoyi.infra.codegen.model.vo.table.CodegenTablePageReqVO;
import com.ruoyi.infra.codegen.model.vo.table.DatabaseTableRespVO;
import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import com.ruoyi.infra.codegen.model.entity.CodegenTableDO;
import com.ruoyi.infra.db.model.entity.DataSourceConfigDO;
import com.ruoyi.infra.codegen.mapper.CodegenColumnMapper;
import com.ruoyi.infra.codegen.mapper.CodegenTableMapper;
import com.ruoyi.infra.codegen.model.enums.CodegenSceneEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenTemplateTypeEnum;
import com.ruoyi.infra.codegen.config.CodegenProperties;
import com.ruoyi.infra.codegen.service.inner.CodegenBuilder;
import com.ruoyi.infra.codegen.service.inner.CodegenEngine;
import com.ruoyi.infra.db.service.DataSourceConfigService;
import com.ruoyi.infra.db.service.DatabaseTableService;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.google.common.annotations.VisibleForTesting;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.invalidParamException;
import static com.ruoyi.common.util.collection.CollectionUtils.convertMap;
import static com.ruoyi.common.util.collection.CollectionUtils.convertMultiMap;
import static com.ruoyi.common.util.collection.CollectionUtils.convertSet;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.*;

/**
 * 代码生成服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class CodegenServiceImpl implements CodegenService {

    /** 新增或变更绑定时按当前租户校验，保留已有的历史绑定。 */
    @Resource
    private DictDataValidator dictDataValidator;

    /**
     * 数据库表服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DatabaseTableService databaseTableService;
    /**
     * 数据源配置服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DataSourceConfigService dataSourceConfigService;

    /**
     * 代码生成表格数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private CodegenTableMapper codegenTableMapper;
    /**
     * 代码生成列数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private CodegenColumnMapper codegenColumnMapper;

    /**
     * 代码生成构建器。
     *
     * @since 1.0.0
     */
    @Resource
    private CodegenBuilder codegenBuilder;
    /**
     * 代码生成引擎。
     *
     * @since 1.0.0
     */
    @Resource
    private CodegenEngine codegenEngine;

    /**
     * 代码生成配置属性。
     *
     * @since 1.0.0
     */
    @Resource
    private CodegenProperties codegenProperties;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> createCodegenList(String author, CodegenCreateListReqVO reqVO) {
        List<Long> ids = new ArrayList<>(reqVO.getTableNames().size());
        // 遍历添加。虽然效率会低一点，但是没必要做成完全批量，因为不会这么大量
        reqVO.getTableNames().forEach(tableName -> ids.add(createCodegen(author, reqVO.getDataSourceConfigId(), tableName)));
        return ids;
    }

    /**
     * 创建代码生成。
     *
     * @param author 作者
     * @param dataSourceConfigId 数据源配置编号
     * @param tableName 表名
     * @return 新建的代码生成配置编号
     * @since 1.0.0
     */
    private Long createCodegen(String author, Long dataSourceConfigId, String tableName) {
        // 从数据库中，获得数据库表结构
        TableInfo tableInfo = databaseTableService.getTable(dataSourceConfigId, tableName);
        // 导入
        return createCodegen0(author, dataSourceConfigId, tableInfo);
    }

    /**
     * 创建代码生成0。
     *
     * @param author 作者
     * @param dataSourceConfigId 数据源配置编号
     * @param tableInfo 表格信息
     * @return 新建的代码生成配置编号
     * @since 1.0.0
     */
    private Long createCodegen0(String author, Long dataSourceConfigId, TableInfo tableInfo) {
        // 校验导入的表和字段非空
        validateTableInfo(tableInfo);
        // 校验是否已经存在
        if (codegenTableMapper.selectByTableNameAndDataSourceConfigId(tableInfo.getName(),
                dataSourceConfigId) != null) {
            throw exception(CODEGEN_TABLE_EXISTS);
        }

        // 构建 CodegenTableDO 对象，插入到 DB 中
        CodegenTableDO table = codegenBuilder.buildTable(tableInfo);
        table.setDataSourceConfigId(dataSourceConfigId);
        table.setScene(CodegenSceneEnum.ADMIN.getScene()); // 默认配置下，使用管理后台的模板
        table.setFrontType(codegenProperties.getFrontType());
        table.setAuthor(author);
        codegenTableMapper.insert(table);

        // 构建 CodegenColumnDO 数组，插入到 DB 中
        List<CodegenColumnDO> columns = codegenBuilder.buildColumns(table.getCodegenTableId(), tableInfo.getFields());
        // 如果没有主键，则使用第一个字段作为主键
        if (!tableInfo.isHavePrimaryKey()) {
            columns.get(0).setPrimaryKey(true);
        }
        codegenColumnMapper.insertBatch(columns);
        return table.getCodegenTableId();
    }

    /**
     * 校验表格信息。
     *
     * @param tableInfo 表格信息
     * @since 1.0.0
     */
    @VisibleForTesting
    void validateTableInfo(TableInfo tableInfo) {
        if (tableInfo == null) {
            throw exception(CODEGEN_IMPORT_TABLE_NULL);
        }
        if (StrUtil.isEmpty(tableInfo.getComment())) {
            throw exception(CODEGEN_TABLE_INFO_TABLE_COMMENT_IS_NULL);
        }
        if (CollUtil.isEmpty(tableInfo.getFields())) {
            throw exception(CODEGEN_IMPORT_COLUMNS_NULL);
        }
        tableInfo.getFields().forEach(field -> {
            if (StrUtil.isEmpty(field.getComment())) {
                throw exception(CODEGEN_TABLE_INFO_COLUMN_COMMENT_IS_NULL, field.getName());
            }
        });
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCodegen(CodegenUpdateReqVO updateReqVO) {
        // 校验是否已经存在
        CodegenTableDO table = codegenTableMapper.selectById(updateReqVO.getTable().getId());
        if (table == null) {
            throw exception(CODEGEN_TABLE_NOT_EXISTS);
        }
        // 校验主表字段存在
        if (Objects.equals(updateReqVO.getTable().getTemplateType(), CodegenTemplateTypeEnum.SUB.getType())) {
            if (codegenTableMapper.selectById(updateReqVO.getTable().getMasterTableId()) == null) {
                throw exception(CODEGEN_MASTER_TABLE_NOT_EXISTS, updateReqVO.getTable().getMasterTableId());
            }
            if (CollUtil.findOne(updateReqVO.getColumns(),  // 关联主表的字段不存在
                    column -> column != null && Objects.equals(column.getId(), updateReqVO.getTable().getSubJoinColumnId())) == null) {
                throw exception(CODEGEN_SUB_COLUMN_NOT_EXISTS, updateReqVO.getTable().getSubJoinColumnId());
            }
        }

        validateColumnBindings(table, updateReqVO);

        // 更新 table 表定义
        CodegenTableDO updateTableObj = BeanUtils.toBean(updateReqVO.getTable(), CodegenTableDO.class);
        codegenTableMapper.updateById(updateTableObj);
        // 更新 column 字段定义
        List<CodegenColumnDO> updateColumnObjs = BeanUtils.toBean(updateReqVO.getColumns(), CodegenColumnDO.class);
        updateColumnObjs.forEach(updateColumnObj -> codegenColumnMapper.updateById(updateColumnObj));
    }

    /** 表单仅可修改本表已有列的生成配置。字段结构变更走同步，避免历史绑定随列迁移。 */
    private void validateColumnBindings(CodegenTableDO table, CodegenUpdateReqVO request) {
        Long tableId = table.getCodegenTableId();
        Map<Long, CodegenColumnDO> remaining = convertMap(
                codegenColumnMapper.selectListByTableId(tableId), CodegenColumnDO::getCodegenColumnId);
        boolean renamed = !Objects.equals(table.getTableName(), request.getTable().getTableName());
        Set<String> types = new LinkedHashSet<>();
        for (CodegenColumnSaveReqVO column : request.getColumns()) {
            // 每条旧记录只能匹配一次，重复编号同样拒绝。
            CodegenColumnDO old = column == null ? null : remaining.remove(column.getId());
            if (old == null || !tableId.equals(column.getTableId())
                    || !Objects.equals(old.getColumnName(), column.getColumnName())) {
                throw invalidParamException("字段与当前表结构不匹配或重复，请刷新生成配置");
            }
            String type = column.getDictType() == null ? old.getDictType() : column.getDictType();
            if (renamed || !Objects.equals(type, old.getDictType())) {
                types.add(type);
            }
        }
        // 表名可编辑。指向新表时，未出现在本次请求里的列也不能沿用已停用的绑定。
        if (renamed) {
            remaining.values().forEach(column -> types.add(column.getDictType()));
        }
        types.stream().filter(StrUtil::isNotBlank).forEach(dictDataValidator::validateDictTypeEnabled);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncCodegenFromDB(Long tableId) {
        // 校验是否已经存在
        CodegenTableDO table = codegenTableMapper.selectById(tableId);
        if (table == null) {
            throw exception(CODEGEN_TABLE_NOT_EXISTS);
        }
        // 从数据库中，获得数据库表结构
        TableInfo tableInfo = databaseTableService.getTable(table.getDataSourceConfigId(), table.getTableName());
        // 执行同步
        syncCodegen0(tableId, tableInfo);
    }

    /**
     * 将数据库结构变更同步到生成配置。
     *
     * @param tableId 表编号
     * @param tableInfo 表格信息
     * @since 1.0.0
     */
    private void syncCodegen0(Long tableId, TableInfo tableInfo) {
        // 1. 校验导入的表和字段非空
        validateTableInfo(tableInfo);
        List<TableField> tableFields = tableInfo.getFields();

        // 2. 构建 CodegenColumnDO 数组，只同步新增的字段
        List<CodegenColumnDO> codegenColumns = codegenColumnMapper.selectListByTableId(tableId);
        Set<String> codegenColumnNames = convertSet(codegenColumns, CodegenColumnDO::getColumnName);

        // 3.1 计算需要【修改】的字段，插入时重新插入，删除时将原来的删除
        Map<String, CodegenColumnDO> codegenColumnDOMap = convertMap(codegenColumns, CodegenColumnDO::getColumnName);
        BiPredicate<TableField, CodegenColumnDO> primaryKeyPredicate =
                (tableField, codegenColumn) -> tableField.getMetaInfo().getJdbcType().name().equals(codegenColumn.getDataType())
                        && tableField.getMetaInfo().isNullable() == codegenColumn.getNullable()
                        && tableField.isKeyFlag() == codegenColumn.getPrimaryKey()
                        && tableField.getComment().equals(codegenColumn.getColumnComment());
        Set<String> modifyFieldNames = IntStream.range(0, tableFields.size()).mapToObj(index -> {
            TableField tableField = tableFields.get(index);
            String columnName = tableField.getColumnName();
            CodegenColumnDO codegenColumn = codegenColumnDOMap.get(columnName);
            if (codegenColumn == null) {
                return null;
            }
            if (!primaryKeyPredicate.test(tableField, codegenColumn) || codegenColumn.getOrdinalPosition() != index) {
                return columnName;
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toSet());
        // 3.2 计算需要【删除】的字段
        Set<String> tableFieldNames = convertSet(tableFields, TableField::getName);
        Set<Long> deleteColumnIds = codegenColumns.stream()
                .filter(column -> (!tableFieldNames.contains(column.getColumnName())) || modifyFieldNames.contains(column.getColumnName()))
                .map(CodegenColumnDO::getCodegenColumnId).collect(Collectors.toSet());
        // 移除已经存在的字段
        tableFields.removeIf(column -> codegenColumnNames.contains(column.getColumnName()) && (!modifyFieldNames.contains(column.getColumnName())));
        if (CollUtil.isEmpty(tableFields) && CollUtil.isEmpty(deleteColumnIds)) {
            throw exception(CODEGEN_SYNC_NONE_CHANGE);
        }

        // 4.1 插入新增的字段
        List<CodegenColumnDO> columns = codegenBuilder.buildColumns(tableId, tableFields);
        codegenColumnMapper.insertBatch(columns);
        // 4.2 删除不存在的字段
        if (CollUtil.isNotEmpty(deleteColumnIds)) {
            codegenColumnMapper.deleteByIds(deleteColumnIds);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCodegen(Long tableId) {
        // 校验是否已经存在
        if (codegenTableMapper.selectById(tableId) == null) {
            throw exception(CODEGEN_TABLE_NOT_EXISTS);
        }

        // 删除 table 表定义
        codegenTableMapper.deleteById(tableId);
        // 删除 column 字段定义
        codegenColumnMapper.deleteListByTableId(tableId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCodegenList(List<Long> tableIds) {
        // 批量删除 table 表定义
        codegenTableMapper.deleteByIds(tableIds);
        // 批量删除 column 字段定义
        codegenColumnMapper.deleteListByTableId(tableIds);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<CodegenTableDO> getCodegenTableList(Long dataSourceConfigId) {
        return codegenTableMapper.selectListByDataSourceConfigId(dataSourceConfigId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<CodegenTableDO> getCodegenTablePage(CodegenTablePageReqVO pageReqVO) {
        return codegenTableMapper.selectPage(pageReqVO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public CodegenTableDO getCodegenTable(Long id) {
        return codegenTableMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<CodegenColumnDO> getCodegenColumnListByTableId(Long tableId) {
        return codegenColumnMapper.selectListByTableId(tableId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Map<String, String> generationCodes(Long tableId) {
        // 校验是否已经存在
        CodegenTableDO table = codegenTableMapper.selectById(tableId);
        if (table == null) {
            throw exception(CODEGEN_TABLE_NOT_EXISTS);
        }
        List<CodegenColumnDO> columns = codegenColumnMapper.selectListByTableId(tableId);
        if (CollUtil.isEmpty(columns)) {
            throw exception(CODEGEN_COLUMN_NOT_EXISTS);
        }

        // 如果是主子表，则加载对应的子表信息
        List<CodegenTableDO> subTables = null;
        List<List<CodegenColumnDO>> subColumnsList = null;
        if (CodegenTemplateTypeEnum.isMaster(table.getTemplateType())) {
            // 校验子表存在
            subTables = codegenTableMapper.selectListByTemplateTypeAndMasterTableId(
                    CodegenTemplateTypeEnum.SUB.getType(), tableId);
            if (CollUtil.isEmpty(subTables)) {
                throw exception(CODEGEN_MASTER_GENERATION_FAIL_NO_SUB_TABLE);
            }
            // 模板按下标配对子表和字段，不能依赖批量查询的返回顺序。
            Set<Long> subTableIds = convertSet(subTables, CodegenTableDO::getCodegenTableId);
            Map<Long, List<CodegenColumnDO>> columnsByTable = convertMultiMap(
                    codegenColumnMapper.selectListByTableIds(subTableIds), CodegenColumnDO::getTableId);
            subColumnsList = new ArrayList<>(subTables.size());
            for (CodegenTableDO subTable : subTables) {
                Long id = subTable.getCodegenTableId();
                List<CodegenColumnDO> subColumns = columnsByTable.getOrDefault(id, Collections.emptyList());
                if (subColumns.stream().noneMatch(column -> column.getCodegenColumnId().equals(subTable.getSubJoinColumnId()))) {
                    throw exception(CODEGEN_SUB_COLUMN_NOT_EXISTS, id);
                }
                subColumnsList.add(subColumns);
            }
        }

        // 获取数据源对应的数据库类型
        DataSourceConfigDO dataSourceConfig = dataSourceConfigService.getDataSourceConfig(table.getDataSourceConfigId());
        DbType dbType = JdbcUtils.getDbType(dataSourceConfig.getUrl());
        // 执行生成
        return codegenEngine.execute(dbType, table, columns, subTables, subColumnsList);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<DatabaseTableRespVO> getDatabaseTableList(Long dataSourceConfigId, String name, String comment) {
        List<TableInfo> tables = databaseTableService.getTableList(dataSourceConfigId, name, comment);
        // 移除在 Codegen 中，已经存在的
        Set<String> existsTables = convertSet(
                codegenTableMapper.selectListByDataSourceConfigId(dataSourceConfigId), CodegenTableDO::getTableName);
        tables.removeIf(table -> existsTables.contains(table.getName()));
        return BeanUtils.toBean(tables, DatabaseTableRespVO.class);
    }

}
