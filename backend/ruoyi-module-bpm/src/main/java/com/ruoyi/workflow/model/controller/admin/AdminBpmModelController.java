package com.ruoyi.workflow.model.controller.admin;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.common.util.validation.ValidationUtils;
import com.ruoyi.workflow.model.vo.BpmModelUpdateStateReqVO;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import com.ruoyi.workflow.model.vo.BpmModeUpdateBpmnReqVO;
import com.ruoyi.workflow.model.vo.BpmModelRespVO;
import com.ruoyi.workflow.model.vo.BpmModelSaveReqVO;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelUpdateReqVO;
import com.ruoyi.workflow.model.convert.BpmModelConvert;
import com.ruoyi.workflow.category.model.entity.BpmCategoryDO;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import com.ruoyi.workflow.category.service.BpmCategoryService;
import com.ruoyi.workflow.form.service.BpmFormService;
import com.ruoyi.workflow.model.service.BpmModelService;
import com.ruoyi.workflow.definition.service.BpmProcessDefinitionService;
import com.ruoyi.system.dept.api.DeptApi;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.user.api.AdminUserApi;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.common.util.collection.CollectionUtils.*;
import static com.ruoyi.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.MODEL_IMPORT_FAIL_INVALID;

/**
 * 管理端流程模型接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 流程模型")
@RestController("bpmModelController")
@RequestMapping("/bpm/model")
@Validated
public class AdminBpmModelController {

    /**
     * 流程模型接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmModelService modelService;
    /**
     * 动态表单服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmFormService formService;
    /**
     * BPM 流程分类服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmCategoryService categoryService;
    /**
     * 流程定义接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessDefinitionService processDefinitionService;

    /**
     * 后台用户跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserApi adminUserApi;
    /**
     * 部门跨模块接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DeptApi deptApi;

    /**
     * 获取模型分页。
     *
     * @param name 模型名称
     * @return 管理端流程模型列表
     * @since 1.0.0
     */
    @GetMapping("/list")
    @Operation(summary = "获得模型分页")
    @Parameter(name = "name", description = "模型名称", example = "芋艿")
    public CommonResult<List<BpmModelRespVO>> getModelList(@RequestParam(value = "name", required = false) String name) {
        List<Model> list = modelService.getModelList(name);
        if (CollUtil.isEmpty(list)) {
            return success(Collections.emptyList());
        }

        // 获得 Form 表单
        Set<Long> formIds = convertSet(list, model -> {
            BpmModelMetaInfoVO metaInfo = BpmModelConvert.INSTANCE.parseMetaInfo(model);
            return metaInfo != null ? metaInfo.getFormId() : null;
        });
        Map<Long, BpmFormDO> formMap = formService.getFormMap(formIds);
        // 获得 Category Map
        Map<String, BpmCategoryDO> categoryMap = categoryService.getCategoryMap(
                convertSet(list, Model::getCategory));
        // 获得 Deployment Map
        Map<String, Deployment> deploymentMap = processDefinitionService.getDeploymentMap(
                convertSet(list, Model::getDeploymentId));
        // 获得 ProcessDefinition Map
        List<ProcessDefinition> processDefinitions = processDefinitionService.getProcessDefinitionListByDeploymentIds(
                deploymentMap.keySet());
        Map<String, ProcessDefinition> processDefinitionMap = convertMap(processDefinitions, ProcessDefinition::getDeploymentId);
        // 获得 User Map、Dept Map
        Set<Long> userIds = convertSetByFlatMap(list, model -> {
            BpmModelMetaInfoVO metaInfo = BpmModelConvert.INSTANCE.parseMetaInfo(model);
            return metaInfo != null ? metaInfo.getStartUserIds().stream() : Stream.empty();
        });
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        Set<Long> deptIds = convertSetByFlatMap(list, model -> {
            BpmModelMetaInfoVO metaInfo = BpmModelConvert.INSTANCE.parseMetaInfo(model);
            return metaInfo != null && metaInfo.getStartDeptIds() != null ? metaInfo.getStartDeptIds().stream() : Stream.empty();
        });
        Map<Long, DeptRespDTO> deptMap = deptApi.getDeptMap(deptIds);
        return success(BpmModelConvert.INSTANCE.buildModelList(list,
                formMap, categoryMap, deploymentMap, processDefinitionMap, userMap, deptMap));
    }

    /**
     * 获取模型。
     *
     * @param id 编号
     * @return 模型，未匹配时为 null
     * @since 1.0.0
     */
    @GetMapping("/get")
    @Operation(summary = "获得模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bpm:model:query')")
    public CommonResult<BpmModelRespVO> getModel(@RequestParam("id") String id) {
        Model model = modelService.getModel(id);
        if (model == null) {
            return null;
        }
        byte[] bpmnBytes = modelService.getModelBpmnXML(id);
        BpmSimpleModelNodeVO simpleModel = modelService.getSimpleModel(id);
        return success(BpmModelConvert.INSTANCE.buildModel(model, bpmnBytes, simpleModel));
    }

    /**
     * 导出模型。
     *
     * @param id 编号
     * @return 管理端流程模型的保存
     * @since 1.0.0
     */
    @GetMapping("/export")
    @Operation(summary = "导出模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bpm:model:export')")
    public CommonResult<BpmModelSaveReqVO> exportModel(@RequestParam("id") String id) {
        return success(modelService.exportModel(id));
    }

    /**
     * 新建模型。
     *
     * @param createRetVO 管理端流程模型的保存
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "新建模型")
    @PreAuthorize("@ss.hasPermission('bpm:model:create')")
    public CommonResult<String> createModel(@Valid @RequestBody BpmModelSaveReqVO createRetVO) {
        return success(modelService.createModel(createRetVO));
    }

    /**
     * 导入模型。
     *
     * @param file 流程模型 JSON 文件
     * @param key 流程标识，替换导入文件中的标识
     * @param name 流程名称，替换导入文件中的名称
     * @return 封装处理结果的统一响应
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @PostMapping("/import")
    @Operation(summary = "导入模型")
    @Parameters({
            @Parameter(name = "file", description = "流程模型 JSON 文件", required = true),
            @Parameter(name = "key", description = "流程标识，替换导入文件中的标识", example = "process_ruoyi"),
            @Parameter(name = "name", description = "流程名称，替换导入文件中的名称", example = "芋道")
    })
    @PreAuthorize("@ss.hasPermission('bpm:model:import')")
    public CommonResult<String> importModel(@RequestParam("file") MultipartFile file,
                                            @RequestParam(value = "key", required = false) String key,
                                            @RequestParam(value = "name", required = false) String name) throws IOException {
        BpmModelSaveReqVO reqVO;
        try {
            reqVO = JsonUtils.parseObject(file.getBytes(), BpmModelSaveReqVO.class);
        } catch (RuntimeException ex) {
            throw exception(MODEL_IMPORT_FAIL_INVALID);
        }
        if (reqVO == null) {
            throw exception(MODEL_IMPORT_FAIL_INVALID);
        }
        if (StrUtil.isNotEmpty(key)) {
            reqVO.setKey(key);
        }
        if (StrUtil.isNotEmpty(name)) {
            reqVO.setName(name);
        }
        ValidationUtils.validate(reqVO);
        return success(modelService.importModel(reqVO));
    }

    /**
     * 修改模型。
     *
     * @param modelVO 管理端流程模型的保存
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "修改模型")
    @PreAuthorize("@ss.hasPermission('bpm:model:update')")
    public CommonResult<Boolean> updateModel(@Valid @RequestBody BpmModelSaveReqVO modelVO) {
        modelService.updateModel(getLoginUserId(), modelVO);
        return success(true);
    }

    /**
     * 批量修改模型排序。
     *
     * @param ids 编号数组
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update-sort-batch")
    @Operation(summary = "批量修改模型排序")
    @Parameter(name = "ids", description = "编号数组", required = true, example = "1,2,3")
    public CommonResult<Boolean> updateModelSortBatch(@RequestParam("ids") List<String> ids) {
        modelService.updateModelSortBatch(getLoginUserId(), ids);
        return success(true);
    }

    /**
     * 部署模型。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PostMapping("/deploy")
    @Operation(summary = "部署模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bpm:model:deploy')")
    public CommonResult<Boolean> deployModel(@RequestParam("id") String id) {
        modelService.deployModel(getLoginUserId(), id);
        return success(true);
    }

    /**
     * 修改模型的状态。
     *
     * @param reqVO 管理端流程模型更新状态
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update-state")
    @Operation(summary = "修改模型的状态", description = "实际更新的部署的流程定义的状态")
    @PreAuthorize("@ss.hasPermission('bpm:model:update')")
    public CommonResult<Boolean> updateModelState(@Valid @RequestBody BpmModelUpdateStateReqVO reqVO) {
        modelService.updateModelState(getLoginUserId(), reqVO.getId(), reqVO.getState());
        return success(true);
    }

    /**
     * 修改模型的 BPMN。
     *
     * @param reqVO 管理端流程模型的更新 BPMN XML
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @Deprecated
    @PutMapping("/update-bpmn")
    @Operation(summary = "修改模型的 BPMN")
    @PreAuthorize("@ss.hasPermission('bpm:model:update')")
    public CommonResult<Boolean> updateModelBpmn(@Valid @RequestBody BpmModeUpdateBpmnReqVO reqVO) {
        modelService.updateModelBpmnXml(reqVO.getId(), reqVO.getBpmnXml());
        return success(true);
    }

    /**
     * 删除模型。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bpm:model:delete')")
    public CommonResult<Boolean> deleteModel(@RequestParam("id") String id) {
        modelService.deleteModel(getLoginUserId(), id);
        return success(true);
    }

    /**
     * 清理模型。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/clean")
    @Operation(summary = "清理模型")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('bpm:model:clean')")
    public CommonResult<Boolean> cleanModel(@RequestParam("id") String id) {
        modelService.cleanModel(getLoginUserId(), id);
        return success(true);
    }

    // ========== 仿钉钉/飞书的精简模型 =========

    /**
     * 获取仿钉钉流程设计模型。
     *
     * @param modelId 流程模型编号
     * @return 仿钉钉流程设计模型
     * @since 1.0.0
     */
    @GetMapping("/simple/get")
    @Operation(summary = "获得仿钉钉流程设计模型")
    @Parameter(name = "modelId", description = "流程模型编号", required = true, example = "a2c5eee0-eb6c-11ee-abf4-0c37967c420a")
    public CommonResult<BpmSimpleModelNodeVO> getSimpleModel(@RequestParam("id") String modelId){
        return success(modelService.getSimpleModel(modelId));
    }

    /**
     * 保存仿钉钉流程设计模型。
     *
     * @param reqVO 管理端仿钉钉流程设计模型的新增/修改
     * @return 满足判断条件时为 true，否则为 false
     * @since 1.0.0
     */
    @Deprecated
    @PostMapping("/simple/update")
    @Operation(summary = "保存仿钉钉流程设计模型")
    @PreAuthorize("@ss.hasPermission('bpm:model:update')")
    public CommonResult<Boolean> updateSimpleModel(@Valid @RequestBody BpmSimpleModelUpdateReqVO reqVO) {
        modelService.updateSimpleModel(getLoginUserId(), reqVO);
        return success(Boolean.TRUE);
    }

}
