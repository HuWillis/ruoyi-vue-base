package com.ruoyi.framework.datapermission.core.rule;

import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.framework.datapermission.core.aop.DataPermissionContextHolder;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import net.sf.jsqlparser.expression.Alias;
import net.sf.jsqlparser.expression.Expression;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.springframework.core.annotation.AnnotationUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomString;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link DataPermissionRuleFactoryImpl} 单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
class DataPermissionRuleFactoryImplTest extends BaseMockitoUnitTest {

    /**
     * 数据权限规则工厂。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private DataPermissionRuleFactoryImpl dataPermissionRuleFactory;

    /**
     * 规则。
     *
     * @since 1.0.0
     */
    @Spy
    private List<DataPermissionRule> rules = Arrays.asList(new DataPermissionRule01(),
            new DataPermissionRule02());

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        DataPermissionContextHolder.clear();
    }

    /**
     * 验证 getDataPermissionRule 在 02 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDataPermissionRule_02() {
        String mappedStatementId = randomString();

        List<DataPermissionRule> result = dataPermissionRuleFactory.getDataPermissionRule(mappedStatementId);
        assertSame(rules, result);
    }

    /**
     * 验证 getDataPermissionRule 在 03 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDataPermissionRule_03() {
        String mappedStatementId = randomString();
        DataPermissionContextHolder.add(AnnotationUtils.findAnnotation(TestClass03.class, DataPermission.class));

        List<DataPermissionRule> result = dataPermissionRuleFactory.getDataPermissionRule(mappedStatementId);
        assertTrue(result.isEmpty());
    }

    /**
     * 核对 getDataPermissionRule 在 04 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDataPermissionRule_04() {
        String mappedStatementId = randomString();
        DataPermissionContextHolder.add(AnnotationUtils.findAnnotation(TestClass04.class, DataPermission.class));

        List<DataPermissionRule> result = dataPermissionRuleFactory.getDataPermissionRule(mappedStatementId);
        assertEquals(1, result.size());
        assertEquals(DataPermissionRule01.class, result.get(0).getClass());
    }

    /**
     * 核对 getDataPermissionRule 在 05 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDataPermissionRule_05() {
        String mappedStatementId = randomString();
        DataPermissionContextHolder.add(AnnotationUtils.findAnnotation(TestClass05.class, DataPermission.class));

        List<DataPermissionRule> result = dataPermissionRuleFactory.getDataPermissionRule(mappedStatementId);
        assertEquals(1, result.size());
        assertEquals(DataPermissionRule02.class, result.get(0).getClass());
    }

    /**
     * 验证 getDataPermissionRule 在 06 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDataPermissionRule_06() {
        String mappedStatementId = randomString();
        DataPermissionContextHolder.add(AnnotationUtils.findAnnotation(TestClass06.class, DataPermission.class));

        List<DataPermissionRule> result = dataPermissionRuleFactory.getDataPermissionRule(mappedStatementId);
        assertSame(rules, result);
    }

    /**
     * 供 DataPermissionRuleFactoryImplTest 验证类03行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @DataPermission(enable = false)
    static class TestClass03 {}

    /**
     * 供 DataPermissionRuleFactoryImplTest 验证类04行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @DataPermission(includeRules = DataPermissionRule01.class)
    static class TestClass04 {}

    /**
     * 供 DataPermissionRuleFactoryImplTest 验证类05行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @DataPermission(excludeRules = DataPermissionRule01.class)
    static class TestClass05 {}

    /**
     * 供 DataPermissionRuleFactoryImplTest 验证类06行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @DataPermission
    static class TestClass06 {}

    /**
     * 供 DataPermissionRuleFactoryImplTest 验证数据权限规则01行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    static class DataPermissionRule01 implements DataPermissionRule {

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        public Set<String> getTableNames() {
            return null;
        }

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        public Expression getExpression(String tableName, Alias tableAlias) {
            return null;
        }

    }

    /**
     * 供 DataPermissionRuleFactoryImplTest 验证数据权限规则02行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    static class DataPermissionRule02 implements DataPermissionRule {

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        public Set<String> getTableNames() {
            return null;
        }

        /**
         * {@inheritDoc}
         *
         * @since 1.0.0
         */
        @Override
        public Expression getExpression(String tableName, Alias tableAlias) {
            return null;
        }

    }

}
