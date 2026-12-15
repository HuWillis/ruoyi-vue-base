package com.ruoyi.workflow.engine;

import com.ruoyi.workflow.engine.behavior.BpmUserTaskActivityBehavior;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import jakarta.annotation.Resource;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * {@link BpmUserTaskActivityBehavior} 的 Flowable 集成测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmUserTaskActivityBehaviorFlowableTest extends BaseFlowableUnitTest {

    /**
     * 管理流程模型、流程定义与部署记录。
     *
     * @since 1.0.0
     */
    @Resource
    private RepositoryService repositoryService;
    /**
     * 查询和操作运行中的流程实例。
     *
     * @since 1.0.0
     */
    @Resource
    private RuntimeService runtimeService;
    /**
     * 任务服务。
     *
     * @since 1.0.0
     */
    @Resource
    private TaskService taskService;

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
        // 简单审批流程：BPMN 中的 assignee 表达式为 ${startUserId}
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
     * 验证 calculateUsersByTask 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testHandleAssignments_success() {
        // 准备参数：发起人为用户 1，审批人计算结果为用户 2
        when(taskCandidateInvoker.calculateUsersByTask(any())).thenReturn(Collections.singleton(2L));

        String processInstanceId = startProcessInstance();
        // 断言：审批人以 BpmTaskCandidateInvoker 的计算结果为准，而不是 BPMN 中的 assignee 表达式
        Task task = taskService.createTaskQuery().processInstanceId(processInstanceId).singleResult();
        assertEquals("审批", task.getName());
        assertEquals("2", task.getAssignee());
    }

    /**
     * 验证 calculateUsersByTask 在 candidateEmpty 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testHandleAssignments_candidateEmpty() {
        // 准备参数：计算不到审批人
        when(taskCandidateInvoker.calculateUsersByTask(any())).thenReturn(Collections.emptySet());

        String processInstanceId = startProcessInstance();
        // 断言：任务仍然创建，但没有审批人（后续由审批人为空的策略处理）
        Task task = taskService.createTaskQuery().processInstanceId(processInstanceId).singleResult();
        assertNotNull(task);
        assertNull(task.getAssignee());
    }

    /**
     * 启动流程实例。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private String startProcessInstance() {
        // 模拟 FlowableWebFilter 设置发起人，与生产发起流程的上下文一致
        ProcessInstance processInstance = FlowableUtils.executeAuthenticatedUserId(1L,
                () -> runtimeService.startProcessInstanceByKey("simpleApprove", "business-1",
                        Collections.singletonMap("startUserId", 1L)));
        return processInstance.getId();
    }

}
