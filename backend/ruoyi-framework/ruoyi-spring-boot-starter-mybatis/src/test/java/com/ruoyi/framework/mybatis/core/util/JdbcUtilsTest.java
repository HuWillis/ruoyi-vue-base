package com.ruoyi.framework.mybatis.core.util;

import cn.hutool.core.exceptions.UtilException;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.annotation.DbType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.jdbc.datasource.ConnectionHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.sql.DataSource;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link JdbcUtils} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class JdbcUtilsTest {

    /**
     * ConfigurableListable组件工厂。
     *
     * @since 1.0.0
     */
    private ConfigurableListableBeanFactory originBeanFactory;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        try {
            originBeanFactory = SpringUtil.getConfigurableBeanFactory();
        } catch (UtilException e) {
            originBeanFactory = null;
        }
    }

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        DynamicDataSourceContextHolder.clear();
        new SpringUtil().postProcessBeanFactory(originBeanFactory);
    }

    /**
     * 核对 getDbType 在 cachedPerDataSource 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_cachedPerDataSource() {
        FakeDataSource mysql = new FakeDataSource("MySQL", "jdbc:mysql://127.0.0.1:3306/a");
        FakeDataSource sqlServer = new FakeDataSource("Microsoft SQL Server", "jdbc:sqlserver://127.0.0.1:1433");

        for (int i = 0; i < 3; i++) {
            assertEquals(DbType.MYSQL, JdbcUtils.getDbType(mysql.getDataSource()));
            assertEquals(DbType.SQL_SERVER, JdbcUtils.getDbType(sqlServer.getDataSource()));
        }
        assertEquals(1, mysql.getConnectionCount());
        assertEquals(1, sqlServer.getConnectionCount());
    }

    /**
     * 核对 getDbType 在 followsDynamicRouting 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_followsDynamicRouting() {
        FakeDataSource postgresql = new FakeDataSource("PostgreSQL", "jdbc:postgresql://127.0.0.1:5432/a");
        FakeDataSource oracle = new FakeDataSource("Oracle", "jdbc:oracle:thin:@127.0.0.1:1521:xe");
        DynamicRoutingDataSource dynamicRoutingDataSource = new DynamicRoutingDataSource(Collections.emptyList());
        dynamicRoutingDataSource.setPrimary("master");
        dynamicRoutingDataSource.addDataSource("master", postgresql.getDataSource());
        dynamicRoutingDataSource.addDataSource("oracle", oracle.getDataSource());
        mockBeanFactory("dynamicRoutingDataSource", dynamicRoutingDataSource);

        for (int i = 0; i < 3; i++) {
            assertSame(postgresql.getDataSource(), JdbcUtils.getDataSource());
            assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType());
            DynamicDataSourceContextHolder.push("oracle");
            assertSame(oracle.getDataSource(), JdbcUtils.getDataSource());
            assertEquals(DbType.ORACLE, JdbcUtils.getDbType());
            DynamicDataSourceContextHolder.poll();
        }
        assertEquals(1, postgresql.getConnectionCount());
        assertEquals(1, oracle.getConnectionCount());
    }

    /**
     * 核对 getDbType 在 withoutDynamicRoutingDataSource 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_withoutDynamicRoutingDataSource() {
        FakeDataSource h2 = new FakeDataSource("H2", "jdbc:h2:mem:testdb;MODE=MYSQL");
        mockBeanFactory("dataSource", h2.getDataSource());

        assertSame(h2.getDataSource(), JdbcUtils.getDataSource());
        assertEquals(DbType.H2, JdbcUtils.getDbType());
    }

    /**
     * 核对 getDbType 在 transactionConnectionDoesNotBorrowOrClose 场景下的返回值。
     *
     * @throws SQLException 执行数据库操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_transactionConnectionDoesNotBorrowOrClose() throws SQLException {
        FakeDataSource h2 = new FakeDataSource("H2", "jdbc:h2:mem:single_connection");
        mockBeanFactory("dataSource", h2.getDataSource());
        Connection held = h2.getDataSource().getConnection();
        h2.setFailOnConnection(true);
        TransactionSynchronizationManager.bindResource(h2.getDataSource(), new ConnectionHolder(held));
        try {
            assertEquals(DbType.H2, JdbcUtils.getDbType());
            assertEquals(1, h2.getConnectionCount());
            assertEquals(0, h2.closeCount);
        } finally {
            TransactionSynchronizationManager.unbindResource(h2.getDataSource());
            held.close();
        }
    }

    /**
     * 核对 getDbType 在 transactionUsesBoundConnectionWithoutPoisoningRouteCache 场景下的返回值。
     *
     * @throws SQLException 执行数据库操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_transactionUsesBoundConnectionWithoutPoisoningRouteCache() throws SQLException {
        FakeDataSource postgresql = new FakeDataSource("PostgreSQL", "jdbc:postgresql://probe/transaction");
        FakeDataSource oracle = new FakeDataSource("Oracle", "jdbc:oracle:thin:@probe");
        DynamicRoutingDataSource routing = new DynamicRoutingDataSource(Collections.emptyList());
        routing.setPrimary("master");
        routing.addDataSource("master", postgresql.getDataSource());
        routing.addDataSource("oracle", oracle.getDataSource());
        mockBeanFactory("dynamicRoutingDataSource", routing);
        Connection held = postgresql.getDataSource().getConnection();
        TransactionSynchronizationManager.bindResource(routing, new ConnectionHolder(held));
        DynamicDataSourceContextHolder.push("oracle");
        try {
            assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType());
            assertEquals(1, postgresql.getConnectionCount());
            assertEquals(0, oracle.getConnectionCount());
            assertEquals(0, postgresql.closeCount);
        } finally {
            TransactionSynchronizationManager.unbindResource(routing);
            held.close();
        }
        assertEquals(DbType.ORACLE, JdbcUtils.getDbType());
        assertEquals(1, oracle.getConnectionCount());
    }

    /**
     * 验证 getDbType 在异常分支抛出 IllegalArgumentException。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_unregisteredProductName() {
        // 产品名未登记时，按明确的原生驱动 URL 识别，与 getDbType(url) 的归类一致
        assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType(
                new FakeDataSource("HighGo", "jdbc:highgo://127.0.0.1:5866/highgo").getDataSource()));

        // 完全未识别的产品：明确异常，而不是 NPE；异常信息不包含 URL
        FakeDataSource sqlite = new FakeDataSource("SQLite", "jdbc:sqlite:/tmp/test.db?user=root&password=secret");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> JdbcUtils.getDbType(sqlite.getDataSource()));
        assertTrue(ex.getMessage().contains("SQLite"));
        assertFalse(ex.getMessage().contains("secret"));
    }

    /**
     * 核对 getDbType 在 mariaDB 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_mariaDB() {
        // 产品名 MariaDB 已登记：原生驱动、p6spy 包装、MySQL 驱动 URL 均识别为 MARIADB
        assertEquals(DbType.MARIADB, JdbcUtils.getDbType(
                new FakeDataSource("MariaDB", "jdbc:mariadb://127.0.0.1:3306/a").getDataSource()));
        assertEquals(DbType.MARIADB, JdbcUtils.getDbType(
                new FakeDataSource("MariaDB", "jdbc:p6spy:mariadb://127.0.0.1:3306/a").getDataSource()));
        assertEquals(DbType.MARIADB, JdbcUtils.getDbType(
                new FakeDataSource("MariaDB", "jdbc:mysql://127.0.0.1:3306/a").getDataSource()));
    }

    /**
     * 验证 getDbType 在 blankProductName 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_blankProductName() {
        assertNull(JdbcUtils.getDbType(new FakeDataSource("", "jdbc:mysql://127.0.0.1:3306/a").getDataSource()));
    }

    /**
     * 验证 getDbType 在异常分支抛出 IllegalArgumentException。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_failureNotCached() {
        FakeDataSource broken = new FakeDataSource("MySQL", "jdbc:mysql://127.0.0.1:3306/a");
        broken.setFailOnConnection(true);
        assertThrows(IllegalArgumentException.class, () -> JdbcUtils.getDbType(broken.getDataSource()));
        assertThrows(IllegalArgumentException.class, () -> JdbcUtils.getDbType(broken.getDataSource()));
        assertEquals(2, broken.getConnectionCount());

        broken.setFailOnConnection(false);
        assertEquals(DbType.MYSQL, JdbcUtils.getDbType(broken.getDataSource()));
    }

    /**
     * 验证 throwIfDataAccessExceptionInTransaction 在异常分支抛出 QueryTimeoutException。
     *
     * @since 1.0.0
     */
    @Test
    public void testThrowIfDataAccessExceptionInTransaction() {
        QueryTimeoutException dataAccessException = new QueryTimeoutException("redis read timeout");
        IllegalStateException otherException = new IllegalStateException("other failed");

        // 调用：非事务内，不抛出
        assertDoesNotThrow(() -> JdbcUtils.throwIfDataAccessExceptionInTransaction(dataAccessException));
        // 调用：事务内，只抛出数据访问异常
        TransactionSynchronizationManager.setActualTransactionActive(true);
        try {
            assertSame(dataAccessException, assertThrows(QueryTimeoutException.class,
                    () -> JdbcUtils.throwIfDataAccessExceptionInTransaction(dataAccessException)));
            assertDoesNotThrow(() -> JdbcUtils.throwIfDataAccessExceptionInTransaction(otherException));
            assertDoesNotThrow(() -> JdbcUtils.throwIfDataAccessExceptionInTransaction(null));
        } finally {
            TransactionSynchronizationManager.setActualTransactionActive(false);
        }
    }

    /**
     * 模拟组件工厂。
     *
     * @param beanName 组件名称
     * @param bean 目标实例
     * @since 1.0.0
     */
    private static void mockBeanFactory(String beanName, Object bean) {
        DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
        beanFactory.registerSingleton(beanName, bean);
        new SpringUtil().postProcessBeanFactory(beanFactory);
    }

    /**
     * 基于 JDK 动态代理的数据源，只提供识别 DB 类型所需的元数据，并记录获取连接的次数。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    private static class FakeDataSource implements InvocationHandler {

        /**
         * 数据库产品名称。
         *
         * @since 1.0.0
         */
        private final String productName;
        /**
         * 访问地址。
         *
         * @since 1.0.0
         */
        private final String url;
        /**
         * 数据源。
         *
         * @since 1.0.0
         */
        private final DataSource dataSource;
        /**
         * 连接数量。
         *
         * @since 1.0.0
         */
        private int connectionCount;
        /**
         * 关闭数量。
         *
         * @since 1.0.0
         */
        private int closeCount;
        /**
         * 是否模拟获取连接失败。
         *
         * @since 1.0.0
         */
        private boolean failOnConnection;

        /**
         * 创建 FakeDataSource 实例并初始化数据库产品名称、访问地址。
         *
         * @param productName 数据库产品名称
         * @param url 访问地址
         * @since 1.0.0
         */
        FakeDataSource(String productName, String url) {
            this.productName = productName;
            this.url = url;
            this.dataSource = proxy(DataSource.class);
        }

        /**
         * 获取当前使用的数据源。
         *
         * @return 当前使用的数据源
         * @since 1.0.0
         */
        DataSource getDataSource() {
            return dataSource;
        }

        /**
         * 统计当前连接数。
         *
         * @return 当前连接数
         * @since 1.0.0
         */
        int getConnectionCount() {
            return connectionCount;
        }

        /**
         * 设置是否模拟获取连接失败。
         *
         * @param failOnConnection 是否模拟获取连接失败
         * @since 1.0.0
         */
        void setFailOnConnection(boolean failOnConnection) {
            this.failOnConnection = failOnConnection;
        }

        /**
         * 创建用于拦截方法调用的代理。
         *
         * @param <T> 数据类型
         * @param type 类型
         * @return 拦截方法调用的代理对象
         * @since 1.0.0
         */
        @SuppressWarnings("unchecked")
        private <T> T proxy(Class<T> type) {
            return (T) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{type}, this);
        }

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            switch (method.getName()) {
                case "hashCode":
                    return System.identityHashCode(proxy);
                case "equals":
                    return proxy == args[0];
                case "toString":
                    return "FakeDataSource(" + productName + ")";
                case "getConnection":
                    connectionCount++;
                    if (failOnConnection) {
                        throw new SQLException("connection refused");
                    }
                    return proxy(Connection.class);
                case "getMetaData":
                    return proxy(DatabaseMetaData.class);
                case "close":
                    closeCount++;
                    return null;
                case "getDatabaseProductName":
                    return productName;
                case "getURL":
                    return url;
                default:
                    throw new UnsupportedOperationException(method.getName());
            }
        }

    }

}
