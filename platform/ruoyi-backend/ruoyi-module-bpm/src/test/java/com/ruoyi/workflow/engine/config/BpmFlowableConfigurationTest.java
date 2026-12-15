package com.ruoyi.workflow.engine.config;

import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.engine.behavior.BpmActivityBehaviorFactory;
import org.flowable.common.engine.api.delegate.FlowableFunctionDelegate;
import org.flowable.common.engine.api.delegate.event.FlowableEventListener;
import org.flowable.common.engine.impl.AbstractEngineConfiguration;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.ObjectProvider;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Collections;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link BpmFlowableConfiguration} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmFlowableConfigurationTest extends BaseMockitoUnitTest {

    /**
     * 事件监听器列表。
     *
     * @since 1.0.0
     */
    @Mock
    private ObjectProvider<FlowableEventListener> listeners;
    /**
     * 自定义流程函数集合。
     *
     * @since 1.0.0
     */
    @Mock
    private ObjectProvider<FlowableFunctionDelegate> customFlowableFunctionDelegates;

    /**
     * 数据源。
     *
     * @since 1.0.0
     */
    @Mock
    private DataSource dataSource;
    /**
     * 连接实例。
     *
     * @since 1.0.0
     */
    @Mock
    private Connection connection;
    /**
     * 元数据。
     *
     * @since 1.0.0
     */
    @Mock
    private DatabaseMetaData metaData;

    /**
     * 核对 bpmProcessEngineConfigurationConfigurer 在 gaussDB 场景下的调用参数与执行次数。
     *
     * @throws SQLException 执行数据库操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testBpmProcessEngineConfigurationConfigurer_gaussDB() throws SQLException {
        // mock 方法：GaussDB 原生驱动返回的 ProductName
        mockDatabaseProductName("GaussDB");
        SpringProcessEngineConfiguration configuration = buildConfiguration(null);

        configure(configuration);

        // 断言：按 PostgreSQL 处理，并关闭连接
        assertEquals(AbstractEngineConfiguration.DATABASE_TYPE_POSTGRES, configuration.getDatabaseType());
        verify(connection).close();
    }

    /**
     * 核对 bpmProcessEngineConfigurationConfigurer 在 openGauss 场景下的调用参数与执行次数。
     *
     * @throws SQLException 执行数据库操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testBpmProcessEngineConfigurationConfigurer_openGauss() throws SQLException {
        // mock 方法：org.opengauss 的 openGauss JDBC 驱动（jdbc:opengauss:）连接 MogDB 时返回的 ProductName
        mockDatabaseProductName("openGauss");
        SpringProcessEngineConfiguration configuration = buildConfiguration(null);

        configure(configuration);

        // 断言：按 PostgreSQL 处理，并关闭连接
        assertEquals(AbstractEngineConfiguration.DATABASE_TYPE_POSTGRES, configuration.getDatabaseType());
        verify(connection).close();
    }

    /**
     * 核对 bpmProcessEngineConfigurationConfigurer 在 oscar 场景下的调用参数与执行次数。
     *
     * @throws SQLException 执行数据库操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testBpmProcessEngineConfigurationConfigurer_oscar() throws SQLException {
        // mock 方法：神通 JDBC 驱动（jdbc:oscar:）返回的 ProductName
        mockDatabaseProductName("OSCAR");
        SpringProcessEngineConfiguration configuration = buildConfiguration(null);

        configure(configuration);

        // 断言：按 Oracle 处理，并关闭连接
        assertEquals(AbstractEngineConfiguration.DATABASE_TYPE_ORACLE, configuration.getDatabaseType());
        verify(connection).close();
    }

    /**
     * 验证 bpmProcessEngineConfigurationConfigurer 在 postgreSQL 场景下的空值结果。
     *
     * @throws SQLException 执行数据库操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testBpmProcessEngineConfigurationConfigurer_postgreSQL() throws SQLException {
        // mock 方法：PostgreSQL，以及 io.mogdb 的 openGauss JDBC 驱动连接 MogDB 时返回的 ProductName
        mockDatabaseProductName("PostgreSQL");
        SpringProcessEngineConfiguration configuration = buildConfiguration(null);

        configure(configuration);

        // 断言：不处理，仍由 Flowable 自动识别
        assertNull(configuration.getDatabaseType());
        verify(connection).close();
    }

    /**
     * 核对 bpmProcessEngineConfigurationConfigurer 在 explicitDatabaseType 场景下的调用参数与执行次数。
     *
     * @throws SQLException 执行数据库操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testBpmProcessEngineConfigurationConfigurer_explicitDatabaseType() throws SQLException {
        // 准备参数：用户显式设置 databaseType
        SpringProcessEngineConfiguration configuration = buildConfiguration(AbstractEngineConfiguration.DATABASE_TYPE_MYSQL);

        configure(configuration);

        // 断言：不覆盖，且不获取连接
        assertEquals(AbstractEngineConfiguration.DATABASE_TYPE_MYSQL, configuration.getDatabaseType());
        verify(dataSource, never()).getConnection();
    }

    /**
     * 验证 bpmProcessEngineConfigurationConfigurer 在 connectionError 场景下的空值结果。
     *
     * @throws SQLException 执行数据库操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testBpmProcessEngineConfigurationConfigurer_connectionError() throws SQLException {
        // mock 方法：获取连接失败
        when(dataSource.getConnection()).thenThrow(new SQLException("connection refused"));
        SpringProcessEngineConfiguration configuration = buildConfiguration(null);

        configure(configuration);

        // 断言：不处理，由 Flowable 自动识别时报错
        assertNull(configuration.getDatabaseType());
    }

    /**
     * 模拟数据库元数据返回的产品名称。
     *
     * @param productName 数据库产品名称
     * @throws SQLException 执行数据库操作失败时抛出
     * @since 1.0.0
     */
    private void mockDatabaseProductName(String productName) throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.getMetaData()).thenReturn(metaData);
        when(metaData.getDatabaseProductName()).thenReturn(productName);
    }

    /**
     * 构建配置对象。
     *
     * @param databaseType 数据库类型
     * @return 配置对象
     * @since 1.0.0
     */
    private SpringProcessEngineConfiguration buildConfiguration(String databaseType) {
        SpringProcessEngineConfiguration configuration = new SpringProcessEngineConfiguration();
        configuration.setDataSource(dataSource);
        configuration.setDatabaseType(databaseType);
        return configuration;
    }

    /**
     * 配置测试所需的组件参数。
     *
     * @param configuration 配置对象
     * @since 1.0.0
     */
    private void configure(SpringProcessEngineConfiguration configuration) {
        when(listeners.iterator()).thenReturn(Collections.emptyIterator());
        when(customFlowableFunctionDelegates.stream()).thenReturn(Stream.empty());
        new BpmFlowableConfiguration().bpmProcessEngineConfigurationConfigurer(listeners,
                customFlowableFunctionDelegates, new BpmActivityBehaviorFactory()).configure(configuration);
    }

}
