package com.ruoyi.workflow.model.convert;

import cn.hutool.core.util.ArrayUtil;
import com.ruoyi.common.util.date.DateUtils;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.workflow.common.model.vo.dept.DeptSimpleBaseVO;
import com.ruoyi.workflow.common.model.vo.user.UserSimpleBaseVO;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import com.ruoyi.workflow.model.vo.BpmModelRespVO;
import com.ruoyi.workflow.model.vo.BpmModelSaveReqVO;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.definition.model.vo.BpmProcessDefinitionRespVO;
import com.ruoyi.workflow.category.model.entity.BpmCategoryDO;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import com.ruoyi.workflow.engine.util.BpmnModelUtils;
import com.ruoyi.system.dept.api.dto.DeptRespDTO;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
import org.flowable.common.engine.impl.db.SuspensionState;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ProcessDefinition;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.util.collection.CollectionUtils.convertList;

/**
 * 流程模型对象转换器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmModelConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    BpmModelConvert INSTANCE = Mappers.getMapper(BpmModelConvert.class);

    /**
     * 构建模型列表。
     *
     * @param list 数据列表
     * @param formMap 表单映射表
     * @param categoryMap 分类映射表
     * @param deploymentMap 部署映射表
     * @param processDefinitionMap 流程定义映射表
     * @param userMap 用户映射表
     * @param deptMap 部门映射表
     * @return 管理端流程模型列表
     * @since 1.0.0
     */
    default List<BpmModelRespVO> buildModelList(List<Model> list,
                                                Map<Long, BpmFormDO> formMap,
                                                Map<String, BpmCategoryDO> categoryMap,
                                                Map<String, Deployment> deploymentMap,
                                                Map<String, ProcessDefinition> processDefinitionMap,
                                                Map<Long, AdminUserRespDTO> userMap,
                                                Map<Long, DeptRespDTO> deptMap) {
        List<BpmModelRespVO> result = convertList(list, model -> {
            BpmModelMetaInfoVO metaInfo = parseMetaInfo(model);
            BpmFormDO form = metaInfo != null ? formMap.get(metaInfo.getFormId()) : null;
            BpmCategoryDO category = categoryMap.get(model.getCategory());
            Deployment deployment = model.getDeploymentId() != null ? deploymentMap.get(model.getDeploymentId()) : null;
            ProcessDefinition processDefinition = model.getDeploymentId() != null ?
                    processDefinitionMap.get(model.getDeploymentId()) : null;
            List<AdminUserRespDTO> startUsers = metaInfo != null ? convertList(metaInfo.getStartUserIds(), userMap::get) : null;
            List<DeptRespDTO> startDepts = metaInfo != null ? convertList(metaInfo.getStartDeptIds(), deptMap::get) : null;
            return buildModel0(model, metaInfo, form, category, deployment, processDefinition, startUsers, startDepts);
        });
        // 排序
        result.sort(Comparator.comparing(BpmModelMetaInfoVO::getSort));
        return result;
    }

    /**
     * 构建模型信息。
     *
     * @param model 模型信息
     * @param bpmnBytes BPMN字节数组
     * @param simpleModel 管理端仿钉钉流程设计模型节点
     * @return 模型信息
     * @since 1.0.0
     */
    default BpmModelRespVO buildModel(Model model, byte[] bpmnBytes, BpmSimpleModelNodeVO simpleModel) {
        BpmModelMetaInfoVO metaInfo = parseMetaInfo(model);
        BpmModelRespVO modelVO = buildModel0(model, metaInfo, null, null, null, null, null, null);
        if (ArrayUtil.isNotEmpty(bpmnBytes)) {
            modelVO.setBpmnXml(BpmnModelUtils.getBpmnXml(bpmnBytes));
        }
        modelVO.setSimpleModel(simpleModel);
        return modelVO;
    }

    /**
     * 构建模型0。
     *
     * @param model 模型信息
     * @param metaInfo BPM 流程 MetaInfo Response DTO
     * @param form BPM 工作流的表单定义
     * @param category BPM 流程分类持久化对象
     * @param deployment 部署
     * @param processDefinition 流程定义
     * @param startUsers 开始用户
     * @param startDepts 开始部门
     * @return 模型0
     * @since 1.0.0
     */
    default BpmModelRespVO buildModel0(Model model,
                                       BpmModelMetaInfoVO metaInfo, BpmFormDO form, BpmCategoryDO category,
                                       Deployment deployment, ProcessDefinition processDefinition,
                                       List<AdminUserRespDTO> startUsers, List<DeptRespDTO> startDepts) {
        BpmModelRespVO modelRespVO = new BpmModelRespVO().setId(model.getId()).setName(model.getName())
                .setKey(model.getKey()).setCategory(model.getCategory())
                .setCreateTime(DateUtils.of(model.getCreateTime()));
        // Form
        BeanUtils.copyProperties(metaInfo, modelRespVO);
        if (form != null) {
            modelRespVO.setFormName(form.getName());
        }
        // Category
        if (category != null) {
            modelRespVO.setCategoryName(category.getName());
        }
        // ProcessDefinition
        if (processDefinition != null) {
            modelRespVO.setProcessDefinition(BeanUtils.toBean(processDefinition, BpmProcessDefinitionRespVO.class));
            modelRespVO.getProcessDefinition().setSuspensionState(processDefinition.isSuspended() ?
                    SuspensionState.SUSPENDED.getStateCode() : SuspensionState.ACTIVE.getStateCode());
            if (deployment != null) {
                modelRespVO.getProcessDefinition().setDeploymentTime(DateUtils.of(deployment.getDeploymentTime()));
            }
        }
        // User、Dept
        modelRespVO.setStartUsers(BeanUtils.toBean(startUsers, UserSimpleBaseVO.class))
                .setStartDepts(BeanUtils.toBean(startDepts, DeptSimpleBaseVO.class));
        return modelRespVO;
    }

    /**
     * 将配置复制到目标模型。
     *
     * @param model 模型信息
     * @param reqVO 管理端流程模型的保存
     * @since 1.0.0
     */
    default void copyToModel(Model model, BpmModelSaveReqVO reqVO) {
        model.setName(reqVO.getName());
        model.setKey(reqVO.getKey());
        model.setCategory(reqVO.getCategory());
        model.setMetaInfo(JsonUtils.toJsonString(BeanUtils.toBean(reqVO, BpmModelMetaInfoVO.class)));
    }

    /**
     * 将现有数据转换为保存请求。
     *
     * @param model 模型信息
     * @return 管理端流程模型的保存
     * @since 1.0.0
     */
    default BpmModelSaveReqVO convertToSaveReqVO(Model model) {
        BpmModelMetaInfoVO metaInfo = parseMetaInfo(model);
        BpmModelSaveReqVO reqVO = new BpmModelSaveReqVO();
        reqVO.setKey(model.getKey());
        reqVO.setName(model.getName());
        reqVO.setCategory(model.getCategory());
        if (metaInfo != null) {
            BeanUtils.copyProperties(metaInfo, reqVO);
        }
        return reqVO;
    }

    /**
     * 解析流程模型的元数据。
     *
     * @param model 模型信息
     * @return 流程模型的元数据，未匹配时为 null
     * @since 1.0.0
     */
    default BpmModelMetaInfoVO parseMetaInfo(Model model) {
        BpmModelMetaInfoVO vo = JsonUtils.parseObject(model.getMetaInfo(), BpmModelMetaInfoVO.class);
        if (vo == null) {
            return null;
        }
        if (vo.getManagerUserIds() == null) {
            vo.setManagerUserIds(Collections.emptyList());
        }
        if (vo.getStartUserIds() == null) {
            vo.setStartUserIds(Collections.emptyList());
        }
        // 如果为空，兜底处理，使用 createTime 创建时间
        if (vo.getSort() == null) {
            vo.setSort(model.getCreateTime().getTime());
        }
        return vo;
    }

}
