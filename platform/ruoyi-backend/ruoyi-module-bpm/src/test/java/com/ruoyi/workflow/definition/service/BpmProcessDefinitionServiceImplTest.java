package com.ruoyi.workflow.definition.service;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.definition.model.vo.BpmProcessDefinitionPageReqVO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.definition.mapper.BpmProcessDefinitionInfoMapper;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.flowable.common.engine.impl.db.SuspensionState;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.DeploymentQuery;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link BpmProcessDefinitionServiceImpl} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmProcessDefinitionServiceImplTest extends BaseMockitoUnitTest {

    /**
     * 流程定义服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmProcessDefinitionServiceImpl processDefinitionService;

    /**
     * 管理流程模型、流程定义与部署记录。
     *
     * @since 1.0.0
     */
    @Mock
    private RepositoryService repositoryService;
    /**
     * 模拟流程定义信息数据访问接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessDefinitionInfoMapper processDefinitionMapper;
    /**
     * 模拟后台用户跨模块接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private AdminUserApi adminUserApi;
    /**
     * 流程定义查询。
     *
     * @since 1.0.0
     */
    @Mock
    private ProcessDefinitionQuery processDefinitionQuery;
    /**
     * 部署查询。
     *
     * @since 1.0.0
     */
    @Mock
    private DeploymentQuery deploymentQuery;

    /**
     * 验证 canUserStartProcessDefinition 对空值的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCanUserStartProcessDefinition_null() {
        assertFalse(processDefinitionService.canUserStartProcessDefinition(null, 1L));
    }

    /**
     * 验证 canUserStartProcessDefinition 在 startUserIds 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCanUserStartProcessDefinition_startUserIds() {
        BpmProcessDefinitionInfoDO definition = new BpmProcessDefinitionInfoDO().setStartUserIds(ImmutableList.of(1L, 2L));

        assertTrue(processDefinitionService.canUserStartProcessDefinition(definition, 2L));
        assertFalse(processDefinitionService.canUserStartProcessDefinition(definition, 3L));
    }

    /**
     * 验证 canUserStartProcessDefinition 在 startDeptIdsMatch 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testCanUserStartProcessDefinition_startDeptIdsMatch() {
        BpmProcessDefinitionInfoDO definition = new BpmProcessDefinitionInfoDO().setStartDeptIds(Collections.singletonList(10L));
        when(adminUserApi.getUser(1L)).thenReturn(new AdminUserRespDTO().setDeptId(10L));

        assertTrue(processDefinitionService.canUserStartProcessDefinition(definition, 1L));
    }

    /**
     * 验证 canUserStartProcessDefinition 在 startDeptIdsNotMatch 场景下的否定判断。
     *
     * @since 1.0.0
     */
    @Test
    public void testCanUserStartProcessDefinition_startDeptIdsNotMatch() {
        BpmProcessDefinitionInfoDO definition = new BpmProcessDefinitionInfoDO().setStartDeptIds(Collections.singletonList(10L));
        when(adminUserApi.getUser(1L)).thenReturn(new AdminUserRespDTO().setDeptId(20L));

        assertFalse(processDefinitionService.canUserStartProcessDefinition(definition, 1L));
    }

    /**
     * 验证 canUserStartProcessDefinition 在 noLimit 场景下的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testCanUserStartProcessDefinition_noLimit() {
        assertTrue(processDefinitionService.canUserStartProcessDefinition(new BpmProcessDefinitionInfoDO(), 1L));
    }

    /**
     * 验证 getProcessDefinitionByDeploymentId 对空集合的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetProcessDefinitionByDeploymentId_empty() {
        assertNull(processDefinitionService.getProcessDefinitionByDeploymentId(null));
        assertNull(processDefinitionService.getProcessDefinitionByDeploymentId(""));
    }

    /**
     * 验证 getProcessDefinitionListByDeploymentIds 对空集合的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetProcessDefinitionListByDeploymentIds_empty() {
        assertTrue(processDefinitionService.getProcessDefinitionListByDeploymentIds(Collections.emptySet()).isEmpty());
    }

    /**
     * 验证 getActiveProcessDefinition 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetActiveProcessDefinition_success() {
        ProcessDefinition definition = mock(ProcessDefinition.class);
        when(repositoryService.createProcessDefinitionQuery()).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.processDefinitionTenantId(anyString())).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.processDefinitionKey("leave")).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.active()).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.singleResult()).thenReturn(definition);

        assertSame(definition, processDefinitionService.getActiveProcessDefinition("leave"));
    }

    /**
     * 核对 getDeploymentList 在 filterNotExists 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetDeploymentList_filterNotExists() {
        Deployment deployment = mock(Deployment.class);
        when(repositoryService.createDeploymentQuery()).thenReturn(deploymentQuery);
        when(deploymentQuery.deploymentTenantId(FlowableUtils.getTenantId())).thenReturn(deploymentQuery);
        when(deploymentQuery.deploymentId(anyString())).thenReturn(deploymentQuery);
        when(deploymentQuery.singleResult()).thenReturn(deployment).thenReturn(null);

        assertEquals(Collections.singletonList(deployment),
                processDefinitionService.getDeploymentList(ImmutableSet.of("deployment-1", "deployment-2")));
    }

    /**
     * 核对 updateProcessDefinitionState 在 activeAndSuspended 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateProcessDefinitionState_activeAndSuspended() {
        ProcessDefinition definition = mock(ProcessDefinition.class);
        when(repositoryService.createProcessDefinitionQuery()).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.processDefinitionTenantId(FlowableUtils.getTenantId())).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.processDefinitionId("definition-1")).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.singleResult()).thenReturn(definition);

        // 调用：挂起状态恢复为激活
        when(definition.isSuspended()).thenReturn(true);
        processDefinitionService.updateProcessDefinitionState("definition-1", SuspensionState.ACTIVE.getStateCode());
        verify(repositoryService).activateProcessDefinitionById("definition-1", false, null);

        // 调用：激活状态挂起
        when(definition.isSuspended()).thenReturn(false);
        processDefinitionService.updateProcessDefinitionState("definition-1", SuspensionState.SUSPENDED.getStateCode());
        verify(repositoryService).suspendProcessDefinitionById("definition-1", false, null);
    }

    /**
     * 验证 getProcessDefinitionPage 对空集合的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetProcessDefinitionPage_empty() {
        BpmProcessDefinitionPageReqVO pageVO = new BpmProcessDefinitionPageReqVO();
        when(repositoryService.createProcessDefinitionQuery()).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.processDefinitionTenantId(anyString())).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.orderByProcessDefinitionVersion()).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.desc()).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.orderByProcessDefinitionId()).thenReturn(processDefinitionQuery);
        when(processDefinitionQuery.count()).thenReturn(0L);

        PageResult<ProcessDefinition> result = processDefinitionService.getProcessDefinitionPage(pageVO);
        assertEquals(0L, result.getTotal());
        assertTrue(result.getList().isEmpty());
        verify(processDefinitionQuery, never()).listPage(anyInt(), anyInt());
    }

}
