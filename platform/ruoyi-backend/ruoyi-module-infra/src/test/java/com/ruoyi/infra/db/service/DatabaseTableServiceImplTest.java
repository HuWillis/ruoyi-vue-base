package com.ruoyi.infra.db.service;

import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.infra.db.model.entity.DataSourceConfigDO;
import com.baomidou.mybatisplus.generator.config.GlobalConfig;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;
import com.baomidou.mybatisplus.generator.type.TypeRegistry;
import jakarta.annotation.Resource;
import org.apache.ibatis.type.JdbcType;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.NoSuchElementException;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomLongId;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * 验证 DatabaseTableServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(DatabaseTableServiceImpl.class)
public class DatabaseTableServiceImplTest extends BaseDbUnitTest {

    /**
     * 数据库表格服务。
     *
     * @since 1.0.0
     */
    @Resource
    private DatabaseTableServiceImpl databaseTableService;

    /**
     * 模拟数据源配置服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private DataSourceConfigService dataSourceConfigService;

    /**
     * 核对 getTableList 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTableList() {
        Long dataSourceConfigId = randomLongId();
        DataSourceConfigDO dataSourceConfig = new DataSourceConfigDO().setUsername("sa").setPassword("")
                .setUrl("jdbc:h2:mem:testdb");
        when(dataSourceConfigService.getDataSourceConfig(eq(dataSourceConfigId)))
                .thenReturn(dataSourceConfig);

        List<TableInfo> tables = databaseTableService.getTableList(dataSourceConfigId,
                "config", "参数");
        assertEquals(1, tables.size());
        assertTableInfo(tables.get(0));
    }

    /**
     * 验证 getTable 的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetTable() {
        Long dataSourceConfigId = randomLongId();
        DataSourceConfigDO dataSourceConfig = new DataSourceConfigDO().setUsername("sa").setPassword("")
                .setUrl("jdbc:h2:mem:testdb");
        when(dataSourceConfigService.getDataSourceConfig(eq(dataSourceConfigId)))
                .thenReturn(dataSourceConfig);

        TableInfo tableInfo = databaseTableService.getTable(dataSourceConfigId, "infra_config");
        assertTableInfo(tableInfo);
    }

    /**
     * 核对 oscarTypeConvertHandler 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testOscarTypeConvertHandler() {
        TypeRegistry typeRegistry = new TypeRegistry(new GlobalConfig.Builder().build());
        // 神通的 TEXT 类型，JDBC 类型为 OTHER，按 String 处理
        assertEquals(DbColumnType.STRING, DatabaseTableServiceImpl.OSCAR_TYPE_CONVERT_HANDLER
                .convert(null, typeRegistry, buildMetaInfo(JdbcType.OTHER, "TEXT")));
        // 其它 OTHER 类型，保持 MyBatis Plus Generator 默认的转换
        assertEquals(DbColumnType.OBJECT, DatabaseTableServiceImpl.OSCAR_TYPE_CONVERT_HANDLER
                .convert(null, typeRegistry, buildMetaInfo(JdbcType.OTHER, "JSON")));
        assertEquals(DbColumnType.LONG, DatabaseTableServiceImpl.OSCAR_TYPE_CONVERT_HANDLER
                .convert(null, typeRegistry, buildMetaInfo(JdbcType.BIGINT, "BIGINT")));
    }

    /**
     * 构造流程模型元数据。
     *
     * @param jdbcType 数据库字段类型
     * @param typeName 类型名称
     * @return 模型元数据
     * @since 1.0.0
     */
    private static TableField.MetaInfo buildMetaInfo(JdbcType jdbcType, String typeName) {
        TableField.MetaInfo metaInfo = new TableField.MetaInfo(null, null);
        metaInfo.setJdbcType(jdbcType);
        metaInfo.setTypeName(typeName);
        return metaInfo;
    }

    /**
     * 核对表格信息。
     *
     * @param tableInfo 表格信息
     * @since 1.0.0
     */
    private void assertTableInfo(TableInfo tableInfo) {
        assertEquals("infra_config", tableInfo.getName());
        assertEquals("参数配置表", tableInfo.getComment());
        assertEquals(14, tableInfo.getFields().size());
        TableField tenant = tableInfo.getFields().stream()
                .filter(field -> "tenant_id".equals(field.getName())).findFirst().orElseThrow(NoSuchElementException::new);
        assertEquals(JdbcType.BIGINT, tenant.getMetaInfo().getJdbcType());
        assertFalse(tenant.getMetaInfo().isNullable());
        // id 字段
        TableField idField = tableInfo.getFields().get(0);
        assertEquals("config_id", idField.getName());
        assertEquals(JdbcType.BIGINT, idField.getMetaInfo().getJdbcType());
        assertEquals("编号", idField.getComment());
        assertFalse(idField.getMetaInfo().isNullable());
        assertTrue(idField.isKeyFlag());
        assertFalse(idField.isKeyIdentityFlag());
        assertEquals(DbColumnType.LONG, idField.getColumnType());
        assertEquals("configId", idField.getPropertyName());
        // name 字段
        TableField nameField = tableInfo.getFields().get(3);
        assertEquals("name", nameField.getName());
        assertEquals(JdbcType.VARCHAR, nameField.getMetaInfo().getJdbcType());
        assertEquals("名字", nameField.getComment());
        assertFalse(nameField.getMetaInfo().isNullable());
        assertFalse(nameField.isKeyFlag());
        assertFalse(nameField.isKeyIdentityFlag());
        assertEquals(DbColumnType.STRING, nameField.getColumnType());
        assertEquals("name", nameField.getPropertyName());
    }
}
