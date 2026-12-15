package com.ruoyi.workflow.engine;

import com.ruoyi.workflow.definition.service.BpmProcessDefinitionServiceImpl;
import jakarta.annotation.Resource;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.ProcessDefinition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link BpmProcessDefinitionServiceImpl} 依赖 Flowable 引擎的集成测试
 *
 * <p>基类将 BpmProcessDefinitionService 声明为 Mock，这里直接构造真实实现，并注入真实的 {@link RepositoryService}。</p>
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmProcessDefinitionServiceFlowableTest extends BaseFlowableUnitTest {

    /**
     * 管理流程模型、流程定义与部署记录。
     *
     * @since 1.0.0
     */
    @Resource
    private RepositoryService repositoryService;

    /**
     * 流程定义服务实现。
     *
     * @since 1.0.0
     */
    private final BpmProcessDefinitionServiceImpl processDefinitionServiceImpl = new BpmProcessDefinitionServiceImpl();

    /**
     * 部署编号。
     *
     * @since 1.0.0
     */
    private String deploymentId;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        ReflectionTestUtils.setField(processDefinitionServiceImpl, "repositoryService", repositoryService);
        deploymentId = repositoryService.createDeployment()
                .addClasspathResource("bpmn/simple-approve.bpmn20.xml")
                .deploy().getId();
    }

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        repositoryService.deleteDeployment(deploymentId, true);
    }

    /**
     * 验证 getProcessDefinition 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetProcessDefinition_success() {
        String id = repositoryService.createProcessDefinitionQuery().deploymentId(deploymentId).singleResult().getId();

        ProcessDefinition processDefinition = processDefinitionServiceImpl.getProcessDefinition(id);
        assertEquals("simpleApprove", processDefinition.getKey());
    }

    /**
     * 验证 getProcessDefinition 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetProcessDefinition_notExists() {
        // 调用，并断言：不存在时返回 null，而不是抛出 Flowable 异常，调用方据此提示“流程定义不存在”
        assertNull(processDefinitionServiceImpl.getProcessDefinition("not-exists"));
        assertNull(processDefinitionServiceImpl.getProcessDefinition(null));
    }

}
