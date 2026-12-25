package com.ruoyi.infra.codegen.service;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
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
import com.ruoyi.infra.codegen.model.enums.CodegenFrontTypeEnum;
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
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import com.ruoyi.framework.dict.spi.DictDataValidator;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link CodegenServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(CodegenServiceImpl.class)
public class CodegenServiceImplTest extends BaseDbUnitTest {

    /** 隔离系统模块字典服务。 */
    @MockitoBean
    private DictDataValidator dictDataValidator;

    /**
     * 代码生成服务。
     *
     * @since 1.0.0
     */
    @Resource
    private CodegenServiceImpl codegenService;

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
    @MockitoSpyBean
    private CodegenColumnMapper codegenColumnMapper;

    /**
     * 模拟数据库表服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private DatabaseTableService databaseTableService;
    /**
     * 模拟数据源配置服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private DataSourceConfigService dataSourceConfigService;

    /**
     * 代码生成构建器。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private CodegenBuilder codegenBuilder;
    /**
     * 代码生成引擎。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private CodegenEngine codegenEngine;

    /**
     * 模拟代码生成配置属性的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private CodegenProperties codegenProperties;

    /**
     * 验证 createCodegenList 的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateCodegenList() {
        String author = randomString();
        CodegenCreateListReqVO reqVO = randomPojo(CodegenCreateListReqVO.class,
                o -> o.setDataSourceConfigId(1L).setTableNames(Collections.singletonList("t_yunai")));
        // mock 方法（TableInfo）
        TableInfo tableInfo = mock(TableInfo.class);
        when(databaseTableService.getTable(eq(1L), eq("t_yunai")))
                .thenReturn(tableInfo);
        when(tableInfo.getComment()).thenReturn("芋艿");
        // mock 方法（TableInfo fields）
        TableField field01 = mock(TableField.class);
        when(field01.getComment()).thenReturn("主键");
        TableField field02 = mock(TableField.class);
        when(field02.getComment()).thenReturn("名字");
        List<TableField> fields = Arrays.asList(field01, field02);
        when(tableInfo.getFields()).thenReturn(fields);
        // mock 方法（CodegenTableDO）
        CodegenTableDO table = randomPojo(CodegenTableDO.class);
        when(codegenBuilder.buildTable(same(tableInfo))).thenReturn(table);
        // mock 方法（CodegenColumnDO）
        List<CodegenColumnDO> columns = randomPojoList(CodegenColumnDO.class);
        when(codegenBuilder.buildColumns(eq(table.getCodegenTableId()), same(fields)))
                .thenReturn(columns);
        // mock 方法（CodegenProperties）
        when(codegenProperties.getFrontType()).thenReturn(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType());

        List<Long> result = codegenService.createCodegenList(author, reqVO);
        assertEquals(1, result.size());
        // 断言（CodegenTableDO）
        CodegenTableDO dbTable = codegenTableMapper.selectList().get(0);
        assertPojoEquals(table, dbTable);
        assertEquals(1L, dbTable.getDataSourceConfigId());
        assertEquals(CodegenSceneEnum.ADMIN.getScene(), dbTable.getScene());
        assertEquals(CodegenFrontTypeEnum.VUE3_ELEMENT_PLUS.getType(), dbTable.getFrontType());
        assertEquals(author, dbTable.getAuthor());
        // 断言（CodegenColumnDO）
        List<CodegenColumnDO> dbColumns = codegenColumnMapper.selectList();
        assertEquals(columns.size(), dbColumns.size());
        assertTrue(dbColumns.get(0).getPrimaryKey());
        for (int i = 0; i < dbColumns.size(); i++) {
            assertPojoEquals(columns.get(i), dbColumns.get(i));
        }
    }

    /**
     * 验证 validateTableInfo 的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateTableInfo() {
        // 情况一
        assertServiceException(() -> codegenService.validateTableInfo(null),
                CODEGEN_IMPORT_TABLE_NULL);
        // 情况二
        TableInfo tableInfo = mock(TableInfo.class);
        assertServiceException(() -> codegenService.validateTableInfo(tableInfo),
                CODEGEN_TABLE_INFO_TABLE_COMMENT_IS_NULL);
        // 情况三
        when(tableInfo.getComment()).thenReturn("芋艿");
        assertServiceException(() -> codegenService.validateTableInfo(tableInfo),
                CODEGEN_IMPORT_COLUMNS_NULL);
        // 情况四
        TableField field = mock(TableField.class);
        when(field.getName()).thenReturn("name");
        when(tableInfo.getFields()).thenReturn(Collections.singletonList(field));
        assertServiceException(() -> codegenService.validateTableInfo(tableInfo),
                CODEGEN_TABLE_INFO_COLUMN_COMMENT_IS_NULL, field.getName());
    }

    /**
     * 验证 updateCodegen 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateCodegen_notExists() {
        CodegenUpdateReqVO updateReqVO = randomPojo(CodegenUpdateReqVO.class);

        assertServiceException(() -> codegenService.updateCodegen(updateReqVO),
                CODEGEN_TABLE_NOT_EXISTS);
    }

    /**
     * 验证 updateCodegen 在 sub_masterNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateCodegen_sub_masterNotExists() {
        CodegenTableDO table = randomPojo(CodegenTableDO.class,
                o -> o.setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                        .setScene(CodegenSceneEnum.ADMIN.getScene()));
        codegenTableMapper.insert(table);
        CodegenUpdateReqVO updateReqVO = randomPojo(CodegenUpdateReqVO.class,
                o -> o.getTable().setId(table.getCodegenTableId())
                        .setTemplateType(CodegenTemplateTypeEnum.SUB.getType()));

        assertServiceException(() -> codegenService.updateCodegen(updateReqVO),
                CODEGEN_MASTER_TABLE_NOT_EXISTS, updateReqVO.getTable().getMasterTableId());
    }

    /**
     * 验证 updateCodegen 在 sub_columnNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateCodegen_sub_columnNotExists() {
        CodegenTableDO subTable = randomPojo(CodegenTableDO.class,
                o -> o.setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                        .setScene(CodegenSceneEnum.ADMIN.getScene()));
        codegenTableMapper.insert(subTable);
        // mock 数据（master）
        CodegenTableDO masterTable = randomPojo(CodegenTableDO.class,
                o -> o.setTemplateType(CodegenTemplateTypeEnum.MASTER_ERP.getType())
                        .setScene(CodegenSceneEnum.ADMIN.getScene()));
        codegenTableMapper.insert(masterTable);
        CodegenUpdateReqVO updateReqVO = randomPojo(CodegenUpdateReqVO.class,
                o -> o.getTable().setId(subTable.getCodegenTableId())
                        .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                        .setMasterTableId(masterTable.getCodegenTableId()));

        assertServiceException(() -> codegenService.updateCodegen(updateReqVO),
                CODEGEN_SUB_COLUMN_NOT_EXISTS, updateReqVO.getTable().getSubJoinColumnId());
    }

    /**
     * 验证 updateCodegen 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateCodegen_success() {
        CodegenTableDO table = randomPojo(CodegenTableDO.class,
                o -> o.setTemplateType(CodegenTemplateTypeEnum.ONE.getType())
                        .setScene(CodegenSceneEnum.ADMIN.getScene()));
        codegenTableMapper.insert(table);
        CodegenColumnDO column01 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId()));
        codegenColumnMapper.insert(column01);
        CodegenColumnDO column02 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId()));
        codegenColumnMapper.insert(column02);
        CodegenUpdateReqVO updateReqVO = randomPojo(CodegenUpdateReqVO.class,
                o -> o.getTable().setId(table.getCodegenTableId())
                        .setTemplateType(CodegenTemplateTypeEnum.ONE.getType())
                        .setScene(CodegenSceneEnum.ADMIN.getScene())
                        .setModuleName("infra").setBusinessName("codegen").setClassName("CodegenTable"));
        CodegenColumnSaveReqVO columnVO01 = randomPojo(CodegenColumnSaveReqVO.class,
                o -> o.setId(column01.getCodegenColumnId()).setTableId(table.getCodegenTableId()));
        CodegenColumnSaveReqVO columnVO02 = randomPojo(CodegenColumnSaveReqVO.class,
                o -> o.setId(column02.getCodegenColumnId()).setTableId(table.getCodegenTableId()));
        updateReqVO.getTable().setTableName(table.getTableName());
        columnVO01.setColumnName(column01.getColumnName()).setDictType(column01.getDictType());
        columnVO02.setColumnName(column02.getColumnName()).setDictType("new_type");
        updateReqVO.setColumns(Arrays.asList(columnVO01, columnVO02));

        codegenService.updateCodegen(updateReqVO);
        org.mockito.Mockito.verify(dictDataValidator).validateDictTypeEnabled("new_type");
        org.mockito.Mockito.verifyNoMoreInteractions(dictDataValidator);
        CodegenTableDO dbTable = codegenTableMapper.selectById(table.getCodegenTableId());
        assertPojoEquals(updateReqVO.getTable(), dbTable);
        List<CodegenColumnDO> dbColumns = codegenColumnMapper.selectList();
        assertEquals(2, dbColumns.size());
        assertPojoEquals(columnVO01, dbColumns.get(0));
        assertPojoEquals(columnVO02, dbColumns.get(1));
    }

    /** 仅原表原列能沿用旧绑定，拒绝换表、混入外表列、改物理列名或重复提交。 */
    @Test
    void rejectMismatchedColumnIdentityBeforeWriting() {
        CodegenTableDO table = randomPojo(CodegenTableDO.class, t -> t.setTableName("demo_source")
                .setScene(CodegenSceneEnum.ADMIN.getScene()).setTemplateType(CodegenTemplateTypeEnum.ONE.getType()));
        CodegenTableDO other = randomPojo(CodegenTableDO.class, t -> t.setTableName("demo_target")
                .setScene(CodegenSceneEnum.ADMIN.getScene()).setTemplateType(CodegenTemplateTypeEnum.ONE.getType()));
        codegenTableMapper.insert(table);
        codegenTableMapper.insert(other);
        CodegenColumnDO original = randomPojo(CodegenColumnDO.class, c -> c.setTableId(table.getCodegenTableId())
                .setColumnName("priority").setDictType("retired"));
        CodegenColumnDO foreign = randomPojo(CodegenColumnDO.class, c -> c.setTableId(other.getCodegenTableId())
                .setColumnName("priority").setDictType("retired"));
        codegenColumnMapper.insert(original);
        codegenColumnMapper.insert(foreign);
        CodegenUpdateReqVO request = randomPojo(CodegenUpdateReqVO.class, r -> r.getTable()
                .setId(table.getCodegenTableId()).setTableName(table.getTableName())
                .setTemplateType(CodegenTemplateTypeEnum.ONE.getType()).setTableComment("不应写入")
                .setScene(CodegenSceneEnum.ADMIN.getScene()).setModuleName("infra").setBusinessName("demo")
                .setClassName("Demo"));
        CodegenColumnSaveReqVO column = BeanUtils.toBean(original, CodegenColumnSaveReqVO.class)
                .setId(original.getCodegenColumnId());
        request.setColumns(Collections.singletonList(column));
        column.setTableId(other.getCodegenTableId());
        assertThrows(ServiceException.class, () -> codegenService.updateCodegen(request));
        column.setTableId(table.getCodegenTableId()).setId(foreign.getCodegenColumnId());
        assertThrows(ServiceException.class, () -> codegenService.updateCodegen(request));
        column.setId(original.getCodegenColumnId()).setColumnName("moved");
        assertThrows(ServiceException.class, () -> codegenService.updateCodegen(request));
        column.setColumnName(original.getColumnName());
        request.setColumns(Arrays.asList(column, column));
        assertThrows(ServiceException.class, () -> codegenService.updateCodegen(request));
        org.mockito.Mockito.verifyNoInteractions(dictDataValidator);
        request.getTable().setTableName("new_table");
        request.setColumns(Collections.emptyList());
        org.mockito.Mockito.doThrow(new ServiceException(400, "字典已停用"))
                .when(dictDataValidator).validateDictTypeEnabled("retired");
        assertThrows(ServiceException.class, () -> codegenService.updateCodegen(request));
        org.mockito.Mockito.verify(dictDataValidator).validateDictTypeEnabled("retired");
        assertEquals(table.getTableComment(), codegenTableMapper.selectById(table.getCodegenTableId()).getTableComment());
        assertEquals(table.getCodegenTableId(), codegenColumnMapper.selectById(column.getId()).getTableId());
        assertEquals(other.getCodegenTableId(), codegenColumnMapper.selectById(foreign.getCodegenColumnId()).getTableId());
    }

    /**
     * 逐项核对 syncCodegenFromDB 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testSyncCodegenFromDB() {
        // mock 数据（CodegenTableDO）
        CodegenTableDO table = randomPojo(CodegenTableDO.class, o -> o.setTableName("t_yunai")
                .setDataSourceConfigId(1L).setScene(CodegenSceneEnum.ADMIN.getScene()));
        codegenTableMapper.insert(table);
        CodegenColumnDO column01 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId())
                .setColumnName("id").setPrimaryKey(true).setOrdinalPosition(0));
        codegenColumnMapper.insert(column01);
        CodegenColumnDO column02 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId())
                .setColumnName("name").setOrdinalPosition(1));
        codegenColumnMapper.insert(column02);
        Long tableId = table.getCodegenTableId();
        // mock 方法（TableInfo）
        TableInfo tableInfo = mock(TableInfo.class);
        when(databaseTableService.getTable(eq(1L), eq("t_yunai")))
                .thenReturn(tableInfo);
        when(tableInfo.getComment()).thenReturn("芋艿");
        // mock 方法（TableInfo fields）
        TableField field01 = mock(TableField.class);
        when(field01.getComment()).thenReturn("主键");
        TableField field03 = mock(TableField.class);
        when(field03.getComment()).thenReturn("分类");
        List<TableField> fields = Arrays.asList(field01, field03);
        when(tableInfo.getFields()).thenReturn(fields);
        when(databaseTableService.getTable(eq(1L), eq("t_yunai")))
                .thenReturn(tableInfo);
        // mock 方法（CodegenTableDO）
        List<CodegenColumnDO> newColumns = randomPojoList(CodegenColumnDO.class, 2);
        when(codegenBuilder.buildColumns(eq(table.getCodegenTableId()), argThat(tableFields -> {
            assertEquals(2, tableFields.size());
            assertSame(tableInfo.getFields(), tableFields);
            return true;
        }))).thenReturn(newColumns);

        codegenService.syncCodegenFromDB(tableId);
        List<CodegenColumnDO> dbColumns = codegenColumnMapper.selectList();
        assertEquals(newColumns.size(), dbColumns.size());
        assertPojoEquals(newColumns.get(0), dbColumns.get(0));
        assertPojoEquals(newColumns.get(1), dbColumns.get(1));
    }

    /**
     * 验证 deleteCodegen 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteCodegen_notExists() {
        assertServiceException(() -> codegenService.deleteCodegen(randomLongId()),
                CODEGEN_TABLE_NOT_EXISTS);
    }

    /**
     * 验证 deleteCodegen 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteCodegen_success() {
        CodegenTableDO table = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene()));
        codegenTableMapper.insert(table);
        CodegenColumnDO column = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId()));
        codegenColumnMapper.insert(column);
        Long tableId = table.getCodegenTableId();

        codegenService.deleteCodegen(tableId);
        assertNull(codegenTableMapper.selectById(tableId));
        assertEquals(0, codegenColumnMapper.selectList().size());
    }

    /**
     * 逐项核对 getCodegenTableList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetCodegenTableList() {
        CodegenTableDO table01 = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene()));
        codegenTableMapper.insert(table01);
        CodegenTableDO table02 = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene()));
        codegenTableMapper.insert(table02);
        Long dataSourceConfigId = table01.getDataSourceConfigId();

        List<CodegenTableDO> result = codegenService.getCodegenTableList(dataSourceConfigId);
        assertEquals(1, result.size());
        assertPojoEquals(table01, result.get(0));
    }

    /**
     * 逐项核对 getCodegenTablePage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetCodegenTablePage() {
        CodegenTableDO tableDO = randomPojo(CodegenTableDO.class, o -> {
            o.setTableName("t_yunai");
            o.setTableComment("芋艿");
            o.setClassName("SystemYunai");
            o.setCreateTime(buildTime(2021, 3, 10));
        }).setScene(CodegenSceneEnum.ADMIN.getScene());
        codegenTableMapper.insert(tableDO);
        // 测试 tableName 不匹配
        codegenTableMapper.insert(cloneIgnoreId(tableDO, o -> o.setTableName(randomString())));
        // 测试 tableComment 不匹配
        codegenTableMapper.insert(cloneIgnoreId(tableDO, o -> o.setTableComment(randomString())));
        // 测试 className 不匹配
        codegenTableMapper.insert(cloneIgnoreId(tableDO, o -> o.setClassName(randomString())));
        // 测试 createTime 不匹配
        codegenTableMapper.insert(cloneIgnoreId(tableDO, logDO -> logDO.setCreateTime(buildTime(2021, 4, 10))));
        CodegenTablePageReqVO reqVO = new CodegenTablePageReqVO();
        reqVO.setTableName("yunai");
        reqVO.setTableComment("芋");
        reqVO.setClassName("Yunai");
        reqVO.setCreateTime(buildBetweenTime(2021, 3, 1, 2021, 3, 31));

        PageResult<CodegenTableDO> pageResult = codegenService.getCodegenTablePage(reqVO);
        // 断言，只查到了一条符合条件的
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(tableDO, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getCodegenTable 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetCodegenTable() {
        CodegenTableDO tableDO = randomPojo(CodegenTableDO.class, o -> o.setScene(CodegenSceneEnum.ADMIN.getScene()));
        codegenTableMapper.insert(tableDO);
        Long id = tableDO.getCodegenTableId();

        CodegenTableDO result = codegenService.getCodegenTable(id);
        assertPojoEquals(tableDO, result);
    }

    /**
     * 逐项核对 getCodegenColumnListByTableId 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetCodegenColumnListByTableId() {
        CodegenColumnDO column01 = randomPojo(CodegenColumnDO.class);
        codegenColumnMapper.insert(column01);
        CodegenColumnDO column02 = randomPojo(CodegenColumnDO.class);
        codegenColumnMapper.insert(column02);
        Long tableId = column01.getTableId();

        List<CodegenColumnDO> result = codegenService.getCodegenColumnListByTableId(tableId);
        assertEquals(1, result.size());
        assertPojoEquals(column01, result.get(0));
    }

    /**
     * 验证 generationCodes 在 tableNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerationCodes_tableNotExists() {
        assertServiceException(() -> codegenService.generationCodes(randomLongId()),
                CODEGEN_TABLE_NOT_EXISTS);
    }

    /**
     * 验证 generationCodes 在 columnNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerationCodes_columnNotExists() {
        // mock 数据（CodegenTableDO）
        CodegenTableDO table = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene())
                        .setTemplateType(CodegenTemplateTypeEnum.MASTER_NORMAL.getType()));
        codegenTableMapper.insert(table);
        Long tableId = table.getCodegenTableId();

        assertServiceException(() -> codegenService.generationCodes(tableId),
                CODEGEN_COLUMN_NOT_EXISTS);
    }

    /**
     * 验证 generationCodes 在 sub_tableNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerationCodes_sub_tableNotExists() {
        // mock 数据（CodegenTableDO）
        CodegenTableDO table = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene())
                        .setTemplateType(CodegenTemplateTypeEnum.MASTER_NORMAL.getType()));
        codegenTableMapper.insert(table);
        // mock 数据（CodegenColumnDO）
        CodegenColumnDO column01 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId()));
        codegenColumnMapper.insert(column01);
        Long tableId = table.getCodegenTableId();

        assertServiceException(() -> codegenService.generationCodes(tableId),
                CODEGEN_MASTER_GENERATION_FAIL_NO_SUB_TABLE);
    }

    /**
     * 验证 generationCodes 在 sub_columnNotExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerationCodes_sub_columnNotExists() {
        // mock 数据（CodegenTableDO）
        CodegenTableDO table = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene())
                        .setTemplateType(CodegenTemplateTypeEnum.MASTER_NORMAL.getType()));
        codegenTableMapper.insert(table);
        // mock 数据（CodegenColumnDO）
        CodegenColumnDO column01 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId()));
        codegenColumnMapper.insert(column01);
        // mock 数据（sub CodegenTableDO）
        CodegenTableDO subTable = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene())
                        .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                        .setMasterTableId(table.getCodegenTableId()));
        codegenTableMapper.insert(subTable);
        Long tableId = table.getCodegenTableId();

        assertServiceException(() -> codegenService.generationCodes(tableId),
                CODEGEN_SUB_COLUMN_NOT_EXISTS, subTable.getCodegenTableId());
    }

    /**
     * 核对 generationCodes 在 one_success 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerationCodes_one_success() {
        // mock 数据（CodegenTableDO）
        CodegenTableDO table = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene())
                        .setTemplateType(CodegenTemplateTypeEnum.ONE.getType()));
        codegenTableMapper.insert(table);
        // mock 数据（CodegenColumnDO）
        CodegenColumnDO column01 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId())
                .setOrdinalPosition(1));
        codegenColumnMapper.insert(column01);
        CodegenColumnDO column02 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId())
                .setOrdinalPosition(2));
        codegenColumnMapper.insert(column02);
        // mock 数据（DataSourceConfigDO）
        when(dataSourceConfigService.getDataSourceConfig(eq(table.getDataSourceConfigId())))
                .thenReturn(randomPojo(DataSourceConfigDO.class, o -> o.setUrl("jdbc:mysql://")));
        // mock 执行生成
        Map<String, String> codes = MapUtil.of(randomString(), randomString());
        when(codegenEngine.execute(eq(DbType.MYSQL), eq(table), argThat(columns -> {
            assertEquals(2, columns.size());
            assertEquals(column01, columns.get(0));
            assertEquals(column02, columns.get(1));
            return true;
        }), isNull(), isNull())).thenReturn(codes);
        Long tableId = table.getCodegenTableId();

        Map<String, String> result = codegenService.generationCodes(tableId);
        assertSame(codes, result);
    }

    /**
     * 逐项核对 generationCodes 在 master_success 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGenerationCodes_master_success() {
        // mock 数据（CodegenTableDO）
        CodegenTableDO table = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene())
                        .setTemplateType(CodegenTemplateTypeEnum.MASTER_NORMAL.getType()));
        codegenTableMapper.insert(table);
        // mock 数据（CodegenColumnDO）
        CodegenColumnDO column01 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId())
                .setOrdinalPosition(1));
        codegenColumnMapper.insert(column01);
        CodegenColumnDO column02 = randomPojo(CodegenColumnDO.class, o -> o.setTableId(table.getCodegenTableId())
                .setOrdinalPosition(2));
        codegenColumnMapper.insert(column02);
        // mock 数据（sub CodegenTableDO）
        CodegenTableDO subTable = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene())
                        .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                        .setMasterTableId(table.getCodegenTableId())
                        .setSubJoinColumnId(1024L));
        codegenTableMapper.insert(subTable);
        // mock 数据（sub CodegenColumnDO）
        CodegenColumnDO subColumn01 = randomPojo(CodegenColumnDO.class, o -> o.setCodegenColumnId(1024L).setTableId(subTable.getCodegenTableId()));
        codegenColumnMapper.insert(subColumn01);
        CodegenTableDO secondTable = randomPojo(CodegenTableDO.class, row -> row
                .setScene(CodegenSceneEnum.ADMIN.getScene())
                .setTemplateType(CodegenTemplateTypeEnum.SUB.getType())
                .setMasterTableId(table.getCodegenTableId()).setSubJoinColumnId(1025L));
        codegenTableMapper.insert(secondTable);
        CodegenColumnDO secondJoin = randomPojo(CodegenColumnDO.class, row -> row.setTableId(secondTable.getCodegenTableId())
                .setCodegenColumnId(1025L).setOrdinalPosition(2));
        CodegenColumnDO secondKey = randomPojo(CodegenColumnDO.class, row -> row.setTableId(secondTable.getCodegenTableId())
                .setCodegenColumnId(1026L).setOrdinalPosition(1));
        codegenColumnMapper.insert(secondJoin);
        codegenColumnMapper.insert(secondKey);
        // mock 数据（DataSourceConfigDO）
        when(dataSourceConfigService.getDataSourceConfig(eq(table.getDataSourceConfigId())))
                .thenReturn(randomPojo(DataSourceConfigDO.class, o -> o.setUrl("jdbc:mysql://")));
        // mock 执行生成
        Map<String, String> codes = MapUtil.of(randomString(), randomString());
        when(codegenEngine.execute(eq(DbType.MYSQL), eq(table), argThat(columns -> {
            assertEquals(2, columns.size());
            assertEquals(column01, columns.get(0));
            assertEquals(column02, columns.get(1));
            return true;
        }), anyList(), anyList())).thenAnswer(invocation -> {
            List<CodegenTableDO> tables = invocation.getArgument(3);
            List<List<CodegenColumnDO>> columns = invocation.getArgument(4);
            assertEquals(2, tables.size());
            assertEquals(2, columns.size());
            for (int index = 0; index < tables.size(); index++) {
                Long id = tables.get(index).getCodegenTableId();
                if (id.equals(subTable.getCodegenTableId())) {
                    assertEquals(Collections.singletonList(subColumn01), columns.get(index));
                } else {
                    assertEquals(secondTable.getCodegenTableId(), id);
                    assertEquals(Arrays.asList(secondKey, secondJoin), columns.get(index));
                }
            }
            return codes;
        });
        Long tableId = table.getCodegenTableId();

        Map<String, String> result = codegenService.generationCodes(tableId);
        assertSame(codes, result);
        verify(codegenColumnMapper).selectListByTableIds(anySet());
        verify(codegenColumnMapper).selectListByTableId(anyLong());
    }

    /**
     * 核对 getDatabaseTableList 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDatabaseTableList() {
        Long dataSourceConfigId = randomLongId();
        String name = randomString();
        String comment = randomString();
        TableInfo tableInfo01 = mock(TableInfo.class);
        when(tableInfo01.getName()).thenReturn("t_yunai");
        when(tableInfo01.getComment()).thenReturn("芋艿");
        TableInfo tableInfo02 = mock(TableInfo.class);
        when(tableInfo02.getName()).thenReturn("t_yunai_02");
        when(tableInfo02.getComment()).thenReturn("芋艿_02");
        when(databaseTableService.getTableList(eq(dataSourceConfigId), eq(name), eq(comment)))
                .thenReturn(ListUtil.toList(tableInfo01, tableInfo02));
        CodegenTableDO tableDO = randomPojo(CodegenTableDO.class,
                o -> o.setScene(CodegenSceneEnum.ADMIN.getScene())
                        .setTableName("t_yunai_02")
                        .setDataSourceConfigId(dataSourceConfigId));
        codegenTableMapper.insert(tableDO);

        List<DatabaseTableRespVO> result = codegenService.getDatabaseTableList(dataSourceConfigId, name, comment);
        assertEquals(1, result.size());
        assertEquals("t_yunai", result.get(0).getName());
        assertEquals("芋艿", result.get(0).getComment());
    }

}