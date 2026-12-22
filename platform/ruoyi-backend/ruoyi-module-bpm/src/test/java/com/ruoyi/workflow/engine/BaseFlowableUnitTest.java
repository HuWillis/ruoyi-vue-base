package com.ruoyi.workflow.engine;

import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.instance.cache.BpmProcessIdRedisDAO;
import com.ruoyi.workflow.model.enums.BpmModelTypeEnum;
import com.ruoyi.workflow.engine.config.BpmFlowableConfiguration;
import com.ruoyi.workflow.engine.candidate.BpmTaskCandidateInvoker;
import com.ruoyi.workflow.engine.listener.BpmCallActivityListener;
import com.ruoyi.workflow.engine.listener.BpmProcessInstanceEventListener;
import com.ruoyi.workflow.engine.listener.BpmTaskEventListener;
import com.ruoyi.workflow.comment.service.BpmCommentService;
import com.ruoyi.workflow.form.service.BpmFormService;
import com.ruoyi.workflow.model.service.BpmModelService;
import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;
import com.ruoyi.workflow.message.service.BpmMessageService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceCopyService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryServiceImpl;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateServiceImpl;
import com.ruoyi.workflow.task.service.BpmTaskQueryServiceImpl;
import com.ruoyi.workflow.task.service.BpmTaskUpdateServiceImpl;
import com.ruoyi.system.dept.api.DeptApi;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import jakarta.annotation.Resource;
import org.flowable.engine.RepositoryService;
import org.flowable.spring.boot.ProcessEngineAutoConfiguration;
import org.flowable.spring.boot.ProcessEngineServicesAutoConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Collection;
import java.util.Collections;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.mockito.Mockito.*;

/**
 * 依赖 Flowable 引擎的单元测试。
 *
 * <p>使用 H2 数据源，Flowable 表由测试环境的 Flowable 自动配置创建；需要业务表的测试自行导入对应 SQL。</p>
 * <p>加载真实的 {@link BpmTaskQueryServiceImpl}、{@link BpmTaskUpdateServiceImpl}、{@link BpmProcessInstanceQueryServiceImpl}、{@link BpmProcessInstanceUpdateServiceImpl} 及 Flowable 事件监听器，
 * 保证事务代理、getSelf() 自调用、任务/流程实例状态回调与生产一致；其它模块、DB 相关的 Service 统一 Mock。</p>
 * <p>注意：Mock 统一声明在基类，保证子类共享同一个 Spring 上下文（同一个 Flowable 引擎），子类不要再额外声明 {@link MockitoBean}。</p>
 *
 * @author HuWillis
 * @since 1.0.0
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE,
        classes = BaseFlowableUnitTest.Application.class)
@ActiveProfiles("unit-test")
@TestPropertySource(properties = {
        // Flowable 8 的 H2 脚本使用旧式 identity 语法，LEGACY 模式兼容该语法；业务表脚本在需要时由测试显式导入。
        "spring.datasource.url=jdbc:h2:mem:bpm-flowable-testdb;MODE=LEGACY;DATABASE_TO_UPPER=false;NON_KEYWORDS=value",
        "spring.sql.init.mode=never",
        // 关闭异步执行器，定时器由测试显式触发，避免后台线程与测试交错执行
        "flowable.async-executor-activate=false"
})
public abstract class BaseFlowableUnitTest {

    /** 字典校验经 system 模块 API 执行，流程测试只隔离这一跨模块调用。 */
    @MockitoBean
    protected DictDataApi dictDataApi;

    /**
     * 模拟流程定义接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    protected BpmProcessDefinitionService processDefinitionService;
    /**
     * 模拟流程模型接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    protected BpmModelService modelService;
    /**
     * 模拟流程评论服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    protected BpmCommentService commentService;
    /**
     * 模拟BPM 消息服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    protected BpmMessageService messageService;
    /**
     * 模拟动态表单服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    protected BpmFormService formService;
    /**
     * 模拟流程抄送服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    protected BpmProcessInstanceCopyService processInstanceCopyService;
    /**
     * 流程编号的Redis读写操作。
     *
     * @since 1.0.0
     */
    @MockitoBean
    protected BpmProcessIdRedisDAO processIdRedisDAO;
    /**
     * 模拟后台用户跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    protected AdminUserApi adminUserApi;
    /**
     * 模拟部门跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    protected DeptApi deptApi;

    /**
     * 供 BaseFlowableUnitTest 验证Application行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Import({BaseDbUnitTest.Application.class, BpmFlowableConfiguration.class,
            BpmTaskQueryServiceImpl.class, BpmTaskUpdateServiceImpl.class, BpmProcessInstanceQueryServiceImpl.class, BpmProcessInstanceUpdateServiceImpl.class,
            BpmTaskEventListener.class, BpmProcessInstanceEventListener.class})
    @ImportAutoConfiguration({ProcessEngineAutoConfiguration.class, ProcessEngineServicesAutoConfiguration.class,
            TransactionAutoConfiguration.class})
    public static class Application {

        /**
         * 按节点的候选人策略计算可办理用户。
         *
         * @return 交由 Spring 管理的 BpmTaskCandidateInvoker 实例
         * @since 1.0.0
         */
        @Bean("testBpmTaskCandidateInvoker")
        @Primary
        public BpmTaskCandidateInvoker bpmTaskCandidateInvoker() {
            BpmTaskCandidateInvoker invoker = mock(BpmTaskCandidateInvoker.class);
            when(invoker.calculateUsersByTask(any())).thenReturn(Collections.singleton(1L));
            return invoker;
        }

        /**
         * 子流程发起人监听器：BPMN 通过 ${bpmCallActivityListener} 引用，需与组件扫描的 Bean 名称一致。
         *
         * @return 交由 Spring 管理的 BpmCallActivityListener 实例
         * @since 1.0.0
         */
        @Bean("bpmCallActivityListener")
        public BpmCallActivityListener bpmCallActivityListener() {
            return new BpmCallActivityListener();
        }
    }

    /**
     * 审批人计算的 Mock，属于上下文单例（非 {@link MockitoBean}），每个测试前重置，避免测试间相互影响。
     *
     * @since 1.0.0
     */
    @Resource(name = "testBpmTaskCandidateInvoker")
    protected BpmTaskCandidateInvoker taskCandidateInvoker;

    /**
     * 重置任务候选人调用器。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void resetTaskCandidateInvoker() {
        // 默认：任务的审批人为用户 1
        reset(taskCandidateInvoker);
        when(taskCandidateInvoker.calculateUsersByTask(any())).thenReturn(Collections.singleton(1L));
    }

    /**
     * 将流程定义、模型、用户相关的 Mock 委托给真实 Flowable 引擎，模拟业务表中已有对应数据。
     *
     * <p>流程定义信息默认为允许撤回的 BPMN 流程；用户编号为 id 时，昵称为「用户 + id」。</p>
     *
     * @param repositoryService 资源库服务
     * @since 1.0.0
     */
    @SuppressWarnings("unchecked")
    protected void mockFlowableBackedServices(RepositoryService repositoryService) {
        when(processDefinitionService.getActiveProcessDefinition(anyString())).thenAnswer(invocation ->
                repositoryService.createProcessDefinitionQuery().processDefinitionKey(invocation.getArgument(0))
                        .latestVersion().singleResult());
        when(processDefinitionService.getProcessDefinition(anyString())).thenAnswer(invocation ->
                repositoryService.createProcessDefinitionQuery().processDefinitionId(invocation.getArgument(0))
                        .singleResult());
        when(processDefinitionService.getProcessDefinitionBpmnModel(anyString())).thenAnswer(invocation ->
                repositoryService.getBpmnModel(invocation.getArgument(0)));
        when(processDefinitionService.getProcessDefinitionInfo(anyString())).thenAnswer(invocation ->
                new BpmProcessDefinitionInfoDO().setProcessDefinitionId(invocation.getArgument(0))
                        .setModelType(BpmModelTypeEnum.BPMN.getType()).setAllowWithdrawTask(true));
        when(processDefinitionService.canUserStartProcessDefinition(any(), any())).thenReturn(true);
        when(modelService.getBpmnModelByDefinitionId(anyString())).thenAnswer(invocation ->
                repositoryService.getBpmnModel(invocation.getArgument(0)));
        when(adminUserApi.getUser(any())).thenAnswer(invocation -> buildUser(invocation.getArgument(0)));
        when(adminUserApi.getUserList(anyCollection())).thenAnswer(invocation ->
                ((Collection<Long>) invocation.getArgument(0)).stream().map(BaseFlowableUnitTest::buildUser).collect(Collectors.toList()));
        when(adminUserApi.getUserMap(anyCollection())).thenAnswer(invocation ->
                ((Collection<Long>) invocation.getArgument(0)).stream()
                        .collect(Collectors.toMap(Function.identity(), BaseFlowableUnitTest::buildUser)));
    }

    /**
     * 构建用户信息。
     *
     * @param id 编号
     * @return 用户信息
     * @since 1.0.0
     */
    private static AdminUserRespDTO buildUser(Long id) {
        return new AdminUserRespDTO().setId(id).setNickname("用户" + id);
    }

}
