package com.ruoyi.framework.mybatis.config;

import com.ruoyi.framework.mybatis.core.util.JdbcUtils;
import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.incrementer.PostgreKeyGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * {@link IdTypeEnvironmentPostProcessor} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class IdTypeEnvironmentPostProcessorTest {

    /**
     * 编号类型对应的键名。
     *
     * @since 1.0.0
     */
    private static final String ID_TYPE_KEY = "mybatis-plus.global-config.db-config.id-type";
    /**
     * Quartz委派对应的键名。
     *
     * @since 1.0.0
     */
    private static final String QUARTZ_DELEGATE_KEY = "spring.quartz.properties.org.quartz.jobStore.driverDelegateClass";
    /**
     * POSTGRESQL委派。
     *
     * @since 1.0.0
     */
    private static final String POSTGRESQL_DELEGATE = "org.quartz.impl.jdbcjobstore.PostgreSQLDelegate";

    /**
     * 处理器。
     *
     * @since 1.0.0
     */
    private final IdTypeEnvironmentPostProcessor processor = new IdTypeEnvironmentPostProcessor();

    /**
     * 清理定时任务代理的测试状态。
     *
     * @since 1.0.0
     */
    @BeforeEach
    @AfterEach
    public void clearQuartzDelegate() {
        // Quartz Delegate 写入的是 JVM 系统属性，需要清理，避免影响其它用例
        System.clearProperty(QUARTZ_DELEGATE_KEY);
    }

    /**
     * 核对 postProcessEnvironment 在 highGoNativeUrl 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostProcessEnvironment_highGoNativeUrl() {
        StandardEnvironment environment = buildEnvironment("jdbc:highgo://127.0.0.1:5866/ruoyi-vue-pro", null);

        processor.postProcessEnvironment(environment, null);

        // 断言：与 PostgreSQL 一致，使用序列主键及 PostgreSQLDelegate
        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertEquals(POSTGRESQL_DELEGATE, environment.getProperty(QUARTZ_DELEGATE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new RuoyiMybatisAutoConfiguration().keyGenerator(environment));
    }

    /**
     * 核对 postProcessEnvironment 在 gaussDBNativeUrl 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostProcessEnvironment_gaussDBNativeUrl() {
        StandardEnvironment environment = buildEnvironment("jdbc:gaussdb://127.0.0.1:8000/ruoyi-vue-pro", null);

        processor.postProcessEnvironment(environment, null);

        // 断言：GaussDB（PG 兼容模式）与 PostgreSQL 一致，使用序列主键及 PostgreSQLDelegate
        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertEquals(POSTGRESQL_DELEGATE, environment.getProperty(QUARTZ_DELEGATE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new RuoyiMybatisAutoConfiguration().keyGenerator(environment));
    }

    /**
     * 核对 postProcessEnvironment 在 openGaussNativeUrl 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostProcessEnvironment_openGaussNativeUrl() {
        // 准备参数：openGauss、MogDB 使用 openGauss JDBC 驱动
        StandardEnvironment environment = buildEnvironment("jdbc:opengauss://127.0.0.1:15432/ruoyi-vue-pro", null);

        processor.postProcessEnvironment(environment, null);

        // 断言：与 PostgreSQL 一致，使用序列主键及 PostgreSQLDelegate
        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertEquals(POSTGRESQL_DELEGATE, environment.getProperty(QUARTZ_DELEGATE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new RuoyiMybatisAutoConfiguration().keyGenerator(environment));
    }

    /**
     * 验证 postProcessEnvironment 在 oscarUrl 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostProcessEnvironment_oscarUrl() {
        StandardEnvironment environment = buildEnvironment("jdbc:oscar://127.0.0.1:2003/OSRDB", null);

        processor.postProcessEnvironment(environment, null);

        // 断言：神通不按 PostgreSQL 处理，使用序列主键（复用 PostgreKeyGenerator），但不设置 Quartz Delegate
        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertNull(environment.getProperty(QUARTZ_DELEGATE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new RuoyiMybatisAutoConfiguration().keyGenerator(environment));
    }

    /**
     * 验证 postProcessEnvironment 在 notNormalizedNativeUrls 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostProcessEnvironment_notNormalizedNativeUrls() {
        // 海量 Vastbase 原生驱动、PolarDB（兼容 Oracle）未按 PostgreSQL 处理：保持自增主键，且不设置 Quartz Delegate
        for (String url : Arrays.asList("jdbc:vastbase://127.0.0.1:5432/ruoyi-vue-pro",
                "jdbc:polardb://127.0.0.1:1521/ruoyi-vue-pro")) {
            StandardEnvironment environment = buildEnvironment(url, null);

            processor.postProcessEnvironment(environment, null);

            assertEquals("AUTO", environment.getProperty(ID_TYPE_KEY), url);
            assertNull(environment.getProperty(QUARTZ_DELEGATE_KEY), url);
        }
    }

    /**
     * 核对 postProcessEnvironment 在 postgresqlUrl 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostProcessEnvironment_postgresqlUrl() {
        StandardEnvironment environment = buildEnvironment("jdbc:postgresql://127.0.0.1:5866/ruoyi-vue-pro", null);

        processor.postProcessEnvironment(environment, null);

        assertEquals("INPUT", environment.getProperty(ID_TYPE_KEY));
        assertEquals(POSTGRESQL_DELEGATE, environment.getProperty(QUARTZ_DELEGATE_KEY));
        assertInstanceOf(PostgreKeyGenerator.class, new RuoyiMybatisAutoConfiguration().keyGenerator(environment));
    }

    /**
     * 验证 postProcessEnvironment 在 mysqlUrl 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostProcessEnvironment_mysqlUrl() {
        StandardEnvironment environment = buildEnvironment("jdbc:mysql://127.0.0.1:3306/ruoyi-vue-pro", null);

        processor.postProcessEnvironment(environment, null);

        // 断言：MySQL 保持自增主键，且不设置 Quartz Delegate
        assertEquals("AUTO", environment.getProperty(ID_TYPE_KEY));
        assertNull(environment.getProperty(QUARTZ_DELEGATE_KEY));
    }

    /**
     * 验证 postProcessEnvironment 在 highGoNativeUrlWithExplicitConfig 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testPostProcessEnvironment_highGoNativeUrlWithExplicitConfig() {
        // 准备参数：用户显式配置主键策略及 Quartz Delegate
        Map<String, Object> explicit = new HashMap<>();
        explicit.put(ID_TYPE_KEY, "ASSIGN_ID");
        explicit.put(QUARTZ_DELEGATE_KEY, "org.quartz.impl.jdbcjobstore.StdJDBCDelegate");
        StandardEnvironment environment = buildEnvironment("jdbc:highgo://127.0.0.1:5866/ruoyi-vue-pro", explicit);

        processor.postProcessEnvironment(environment, null);

        // 断言：不覆盖用户配置
        assertEquals("ASSIGN_ID", environment.getProperty(ID_TYPE_KEY));
        assertEquals("org.quartz.impl.jdbcjobstore.StdJDBCDelegate", environment.getProperty(QUARTZ_DELEGATE_KEY));
        assertNull(System.getProperty(QUARTZ_DELEGATE_KEY));
    }

    /**
     * 核对 getDbType 在 normalizePostgreSQLCompatible 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDbType_normalizePostgreSQLCompatible() {
        // 按 PostgreSQL 处理：瀚高、openGauss（MogDB）、GaussDB 的原生驱动
        assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType("jdbc:highgo://127.0.0.1:5866/ruoyi-vue-pro"));
        assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType("jdbc:opengauss://127.0.0.1:15432/ruoyi-vue-pro"));
        assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType("jdbc:gaussdb://127.0.0.1:8000/ruoyi-vue-pro"));
        assertEquals(DbType.POSTGRE_SQL, JdbcUtils.getDbType("jdbc:postgresql://127.0.0.1:5432/ruoyi-vue-pro"));
        // 保持 MyBatis Plus 的识别结果
        assertEquals(DbType.MYSQL, JdbcUtils.getDbType("jdbc:mysql://127.0.0.1:3306/ruoyi-vue-pro"));
        assertEquals(DbType.KINGBASE_ES, JdbcUtils.getDbType("jdbc:kingbase8://127.0.0.1:54321/test"));
        assertEquals(DbType.DM, JdbcUtils.getDbType("jdbc:dm://127.0.0.1:5236?schema=RUOYI_VUE_PRO"));
        assertEquals(DbType.VASTBASE, JdbcUtils.getDbType("jdbc:vastbase://127.0.0.1:5432/ruoyi-vue-pro"));
        assertEquals(DbType.OSCAR, JdbcUtils.getDbType("jdbc:oscar://127.0.0.1:2003/OSRDB"));
        // PolarDB：MyBatis Plus 识别为 POLARDB，不按 PostgreSQL 处理
        assertEquals(DbType.POLARDB, JdbcUtils.getDbType("jdbc:polardb://127.0.0.1:1521/ruoyi-vue-pro"));
    }

    /**
     * 构造测试用的Spring环境。
     *
     * @param url 访问地址
     * @param extra 拓展字段
     * @return 测试环境及其配置
     * @since 1.0.0
     */
    private static StandardEnvironment buildEnvironment(String url, Map<String, Object> extra) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("spring.datasource.dynamic.primary", "master");
        properties.put("spring.datasource.dynamic.datasource.master.url", url);
        properties.put(ID_TYPE_KEY, "NONE");
        if (extra != null) {
            properties.putAll(extra);
        }
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addLast(new MapPropertySource("test", properties));
        return environment;
    }

}
