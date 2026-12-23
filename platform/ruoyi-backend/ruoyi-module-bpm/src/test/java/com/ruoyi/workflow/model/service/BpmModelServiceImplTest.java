package com.ruoyi.workflow.model.service;

import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import com.ruoyi.workflow.model.vo.BpmModelSaveReqVO;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelUpdateReqVO;
import com.ruoyi.workflow.model.enums.BpmModelTypeEnum;
import com.ruoyi.workflow.model.enums.BpmSimpleModelNodeTypeEnum;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ModelQuery;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.MODEL_KEY_EXISTS;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.MODEL_KEY_VALID;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.MODEL_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.AdditionalMatchers.aryEq;
import static org.mockito.Mockito.*;

/**
 * {@link BpmModelServiceImpl} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmModelServiceImplTest extends BaseMockitoUnitTest {

    /**
     * 租户编号。
     *
     * @since 1.0.0
     */
    private static final Long TENANT_ID = 1L;
    /**
     * 模型编号。
     *
     * @since 1.0.0
     */
    private static final String MODEL_ID = "model-id";

    /**
     * 模型服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private BpmModelServiceImpl modelService;

    /**
     * 管理流程模型、流程定义与部署记录。
     *
     * @since 1.0.0
     */
    @Mock
    private RepositoryService repositoryService;
    /**
     * 模型查询。
     *
     * @since 1.0.0
     */
    @Mock
    private ModelQuery modelQuery;
    /**
     * 模拟流程定义接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private BpmProcessDefinitionService processDefinitionService;

    /**
     * 在测试前初始化当前用例所需的环境。
     *
     * @since 1.0.0
     */
    @BeforeEach
    public void setUp() {
        TenantContextHolder.setTenantId(TENANT_ID);
    }

    /**
     * 在测试结束后释放资源并清理共享状态。
     *
     * @since 1.0.0
     */
    @AfterEach
    public void tearDown() {
        TenantContextHolder.clear();
    }

    /**
     * 验证 exportModel 在 bpmn 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testExportModel_bpmn() {
        Model model = mockModel(BpmModelTypeEnum.BPMN.getType());
        String bpmnXml = "<definitions />";
        // mock 方法（repositoryService）
        mockGetModel(model);
        when(repositoryService.getModelEditorSource(eq(MODEL_ID))).thenReturn(StrUtil.utf8Bytes(bpmnXml));

        BpmModelSaveReqVO result = modelService.exportModel(MODEL_ID);

        assertEquals(model.getKey(), result.getKey());
        assertEquals(model.getName(), result.getName());
        assertEquals(model.getCategory(), result.getCategory());
        assertEquals(BpmModelTypeEnum.BPMN.getType(), result.getType());
        assertEquals(bpmnXml, result.getBpmnXml());
        assertNull(result.getSimpleModel());
    }

    /**
     * 验证 exportModel 在 simple 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testExportModel_simple() {
        Model model = mockModel(BpmModelTypeEnum.SIMPLE.getType());
        BpmSimpleModelNodeVO simpleModel = new BpmSimpleModelNodeVO();
        simpleModel.setId("start");
        simpleModel.setType(BpmSimpleModelNodeTypeEnum.START_NODE.getType());
        // mock 方法（repositoryService）
        mockGetModel(model);
        when(repositoryService.getModelEditorSourceExtra(eq(MODEL_ID)))
                .thenReturn(JsonUtils.toJsonByte(simpleModel));

        BpmModelSaveReqVO result = modelService.exportModel(MODEL_ID);

        assertEquals(BpmModelTypeEnum.SIMPLE.getType(), result.getType());
        assertNotNull(result.getSimpleModel());
        assertEquals(simpleModel.getId(), result.getSimpleModel().getId());
        assertEquals(simpleModel.getType(), result.getSimpleModel().getType());
        assertNull(result.getBpmnXml());
    }

    /**
     * 验证 exportModel 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testExportModel_notExists() {
        // mock 方法（repositoryService）
        when(repositoryService.createModelQuery()).thenReturn(modelQuery);
        when(modelQuery.modelId(eq(MODEL_ID))).thenReturn(modelQuery);
        when(modelQuery.modelTenantId(eq(TENANT_ID.toString()))).thenReturn(modelQuery);
        when(modelQuery.singleResult()).thenReturn(null);

        assertServiceException(() -> modelService.exportModel(MODEL_ID), MODEL_NOT_EXISTS);
    }

    /**
     * 核对 importModel 在 bpmn 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testImportModel_bpmn() {
        BpmModelSaveReqVO reqVO = new BpmModelSaveReqVO();
        reqVO.setKey("test_process");
        reqVO.setName("测试流程");
        reqVO.setCategory("OA");
        reqVO.setType(BpmModelTypeEnum.BPMN.getType());
        reqVO.setBpmnXml("<definitions />");
        reqVO.setStartUserIds(Arrays.asList(10L, 20L));
        reqVO.setStartDeptIds(Collections.singletonList(30L));
        reqVO.setManagerUserIds(Collections.singletonList(40L));
        Model model = mock(Model.class);
        when(model.getId()).thenReturn(MODEL_ID);
        // mock 方法（repositoryService）
        when(repositoryService.createModelQuery()).thenReturn(modelQuery);
        when(modelQuery.modelTenantId(eq(TENANT_ID.toString()))).thenReturn(modelQuery);
        when(modelQuery.modelKey(eq(reqVO.getKey()))).thenReturn(modelQuery);
        when(modelQuery.singleResult()).thenReturn(null);
        when(repositoryService.newModel()).thenReturn(model);

        String result = modelService.importModel(reqVO);

        assertEquals(MODEL_ID, result);
        verify(model).setTenantId(TENANT_ID.toString());
        verify(repositoryService).saveModel(same(model));
        verify(repositoryService).addModelEditorSource(eq(MODEL_ID),
                aryEq(StrUtil.utf8Bytes(reqVO.getBpmnXml())));
        ArgumentCaptor<String> metaInfoCaptor = ArgumentCaptor.forClass(String.class);
        verify(model).setMetaInfo(metaInfoCaptor.capture());
        BpmModelMetaInfoVO metaInfo = JsonUtils.parseObject(metaInfoCaptor.getValue(), BpmModelMetaInfoVO.class);
        assertNotNull(metaInfo);
        assertEquals(Arrays.asList(10L, 20L), metaInfo.getStartUserIds());
        assertEquals(Collections.singletonList(30L), metaInfo.getStartDeptIds());
        assertEquals(Collections.singletonList(40L), metaInfo.getManagerUserIds());
    }

    /**
     * 核对 createModel 在 simple 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateModel_simple() {
        BpmSimpleModelNodeVO simpleModel = simpleModel();
        BpmModelSaveReqVO reqVO = new BpmModelSaveReqVO();
        reqVO.setKey("simple_process");
        reqVO.setName("简单流程");
        reqVO.setCategory("OA");
        reqVO.setType(BpmModelTypeEnum.SIMPLE.getType());
        reqVO.setSimpleModel(simpleModel);
        Model model = mock(Model.class);
        when(model.getId()).thenReturn(MODEL_ID);
        when(model.getKey()).thenReturn(reqVO.getKey());
        when(model.getName()).thenReturn(reqVO.getName());
        mockModelKeyNotExists(reqVO.getKey());
        when(repositoryService.newModel()).thenReturn(model);

        String result = modelService.createModel(reqVO);

        assertEquals(MODEL_ID, result);
        verify(repositoryService).saveModel(same(model));
        verify(repositoryService).addModelEditorSource(eq(MODEL_ID), any(byte[].class));
        verify(repositoryService).addModelEditorSourceExtra(eq(MODEL_ID), aryEq(JsonUtils.toJsonByte(simpleModel)));
    }

    /**
     * 验证 createModel 在 invalidKey 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateModel_invalidKey() {
        BpmModelSaveReqVO reqVO = new BpmModelSaveReqVO().setKey("bad key");

        assertServiceException(() -> modelService.createModel(reqVO), MODEL_KEY_VALID);
        verifyNoInteractions(repositoryService);
    }

    /**
     * 核对 createModel 在 duplicateKey 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateModel_duplicateKey() {
        BpmModelSaveReqVO reqVO = new BpmModelSaveReqVO().setKey("duplicate_process");
        mockModelKeyExists(reqVO.getKey());

        assertServiceException(() -> modelService.createModel(reqVO), MODEL_KEY_EXISTS, reqVO.getKey());
        verify(repositoryService, never()).newModel();
    }

    /**
     * 核对 getModelList 在 nameFilter 场景下的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetModelList_nameFilter() {
        Model model = mock(Model.class);
        when(repositoryService.createModelQuery()).thenReturn(modelQuery);
        when(modelQuery.modelNameLike(eq("%请假%"))).thenReturn(modelQuery);
        when(modelQuery.modelTenantId(eq(TENANT_ID.toString()))).thenReturn(modelQuery);
        when(modelQuery.list()).thenReturn(Collections.singletonList(model));

        List<Model> result = modelService.getModelList("请假");

        assertEquals(Collections.singletonList(model), result);
        verify(modelQuery).modelNameLike(eq("%请假%"));
    }

    /**
     * 验证 getSimpleModel 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSimpleModel_success() {
        Model model = mock(Model.class);
        BpmSimpleModelNodeVO simpleModel = simpleModel();
        when(model.getId()).thenReturn(MODEL_ID);
        mockGetModel(model);
        when(repositoryService.getModelEditorSourceExtra(eq(MODEL_ID))).thenReturn(JsonUtils.toJsonByte(simpleModel));

        BpmSimpleModelNodeVO result = modelService.getSimpleModel(MODEL_ID);

        assertEquals(simpleModel.getId(), result.getId());
        assertEquals(simpleModel.getType(), result.getType());
    }

    /**
     * 验证 updateSimpleModel 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateSimpleModel_success() {
        Model model = mock(Model.class);
        when(model.getId()).thenReturn(MODEL_ID);
        when(model.getKey()).thenReturn("simple_process");
        when(model.getName()).thenReturn("简单流程");
        when(model.getCreateTime()).thenReturn(new Date(1_000L));
        BpmModelMetaInfoVO metaInfo = new BpmModelMetaInfoVO();
        metaInfo.setType(BpmModelTypeEnum.SIMPLE.getType());
        metaInfo.setManagerUserIds(Collections.singletonList(10L));
        when(model.getMetaInfo()).thenReturn(JsonUtils.toJsonString(metaInfo));
        BpmSimpleModelNodeVO simpleModel = simpleModel();
        BpmSimpleModelUpdateReqVO reqVO = new BpmSimpleModelUpdateReqVO().setId(MODEL_ID).setSimpleModel(simpleModel);
        mockGetModel(model);

        modelService.updateSimpleModel(10L, reqVO);

        verify(repositoryService).addModelEditorSource(eq(MODEL_ID), any(byte[].class));
        verify(repositoryService).addModelEditorSourceExtra(eq(MODEL_ID), aryEq(JsonUtils.toJsonByte(simpleModel)));
    }

    /** 旧模型已删除后标识可能复用，未部署的新模型不能清理旧模型的流程。 */
    @Test
    void protectReusedKey() {
        Model model = mockSortableModel(MODEL_ID);
        when(model.getKey()).thenReturn("reused");
        mockGetModel(model);
        BpmModelSaveReqVO request = new BpmModelSaveReqVO();
        request.setId(MODEL_ID);
        request.setKey("renamed");
        assertThrows(com.ruoyi.common.exception.ServiceException.class, () -> modelService.updateModel(1L, request));
        verify(repositoryService, never()).saveModel(any());
        modelService.cleanModel(1L, MODEL_ID);
        verify(processDefinitionService).getDefinitionIdsByModelId(MODEL_ID);
    }

    /**
     * 验证 updateModelSortBatch 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateModelSortBatch_success() {
        List<String> ids = Arrays.asList("model-1", "model-2", "model-3");
        Model model1 = mockSortableModel("model-1");
        Model model2 = mockSortableModel("model-2");
        Model model3 = mockSortableModel("model-3");
        ModelQuery listQuery = mock(ModelQuery.class);
        ModelQuery managerQuery = mock(ModelQuery.class);
        when(repositoryService.createModelQuery()).thenReturn(listQuery, managerQuery, managerQuery, managerQuery);
        when(listQuery.modelTenantId(eq(TENANT_ID.toString()))).thenReturn(listQuery);
        when(listQuery.list()).thenReturn(Arrays.asList(model1, model2, model3));
        when(managerQuery.modelId(anyString())).thenReturn(managerQuery);
        when(managerQuery.modelTenantId(eq(TENANT_ID.toString()))).thenReturn(managerQuery);
        when(managerQuery.singleResult()).thenReturn(model1, model2, model3);

        modelService.updateModelSortBatch(1L, ids);

        // 断言：所有模型（包括第一个）都更新排序，且按 ids 顺序递增（列表按 sort 升序展示）
        verify(repositoryService, times(3)).saveModel(any(Model.class));
        ArgumentCaptor<String> modelIdCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Long> sortCaptor = ArgumentCaptor.forClass(Long.class);
        verify(processDefinitionService, times(3))
                .updateProcessDefinitionSortByModelId(modelIdCaptor.capture(), sortCaptor.capture());
        assertEquals(Arrays.asList("model-3", "model-2", "model-1"), modelIdCaptor.getAllValues());
        List<Long> sorts = sortCaptor.getAllValues();
        assertTrue(sorts.get(0) > sorts.get(1) && sorts.get(1) > sorts.get(2));
    }

    /**
     * 模拟模型键不存在。
     *
     * @param key 键
     * @since 1.0.0
     */
    private void mockModelKeyNotExists(String key) {
        when(repositoryService.createModelQuery()).thenReturn(modelQuery);
        when(modelQuery.modelTenantId(eq(TENANT_ID.toString()))).thenReturn(modelQuery);
        when(modelQuery.modelKey(eq(key))).thenReturn(modelQuery);
        when(modelQuery.singleResult()).thenReturn(null);
    }

    /**
     * 模拟模型键存在。
     *
     * @param key 键
     * @since 1.0.0
     */
    private void mockModelKeyExists(String key) {
        when(repositoryService.createModelQuery()).thenReturn(modelQuery);
        when(modelQuery.modelTenantId(eq(TENANT_ID.toString()))).thenReturn(modelQuery);
        when(modelQuery.modelKey(eq(key))).thenReturn(modelQuery);
        when(modelQuery.singleResult()).thenReturn(mock(Model.class));
    }

    /**
     * 构造简易流程模型。
     *
     * @return 管理端仿钉钉流程设计模型节点
     * @since 1.0.0
     */
    private BpmSimpleModelNodeVO simpleModel() {
        return new BpmSimpleModelNodeVO().setId("start-user")
                .setType(BpmSimpleModelNodeTypeEnum.START_USER_NODE.getType())
                .setChildNode(new BpmSimpleModelNodeVO().setId("end")
                        .setType(BpmSimpleModelNodeTypeEnum.END_NODE.getType()));
    }

    /**
     * 模拟模型信息。
     *
     * @param type 类型
     * @return 按当前测试场景配置的 Model 模拟对象
     * @since 1.0.0
     */
    private Model mockModel(Integer type) {
        Model model = mock(Model.class);
        when(model.getKey()).thenReturn("test_process");
        when(model.getName()).thenReturn("测试流程");
        when(model.getCategory()).thenReturn("OA");
        when(model.getCreateTime()).thenReturn(new Date(1_000L));
        BpmModelMetaInfoVO metaInfo = new BpmModelMetaInfoVO();
        metaInfo.setType(type);
        when(model.getMetaInfo()).thenReturn(JsonUtils.toJsonString(metaInfo));
        return model;
    }

    /**
     * 模拟支持排序的模型记录。
     *
     * @param id 编号
     * @return 按当前测试场景配置的 Model 模拟对象
     * @since 1.0.0
     */
    private Model mockSortableModel(String id) {
        Model model = mock(Model.class);
        when(model.getId()).thenReturn(id);
        when(model.getCreateTime()).thenReturn(new Date(1_000L));
        BpmModelMetaInfoVO metaInfo = new BpmModelMetaInfoVO();
        metaInfo.setManagerUserIds(Collections.singletonList(1L));
        when(model.getMetaInfo()).thenReturn(JsonUtils.toJsonString(metaInfo));
        return model;
    }

    /**
     * 模拟流程模型查询结果。
     *
     * @param model 模型信息
     * @since 1.0.0
     */
    private void mockGetModel(Model model) {
        when(repositoryService.createModelQuery()).thenReturn(modelQuery);
        when(modelQuery.modelId(eq(MODEL_ID))).thenReturn(modelQuery);
        when(modelQuery.modelTenantId(eq(TENANT_ID.toString()))).thenReturn(modelQuery);
        when(modelQuery.singleResult()).thenReturn(model);
    }

}
