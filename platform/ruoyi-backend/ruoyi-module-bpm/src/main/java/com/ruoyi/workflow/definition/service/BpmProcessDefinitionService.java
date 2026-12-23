package com.ruoyi.workflow.definition.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.workflow.definition.model.vo.BpmProcessDefinitionPageReqVO;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ProcessDefinition;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.ruoyi.common.util.collection.CollectionUtils.convertMap;

/**
 * 流程定义接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmProcessDefinitionService {

    /**
     * 获取流程定义分页。
     *
     * @param pageReqVO 分页入参
     * @return 流程定义 Page
     * @since 1.0.0
     */
    PageResult<ProcessDefinition> getProcessDefinitionPage(BpmProcessDefinitionPageReqVO pageReqVO);

    /**
     * 获取流程定义列表。
     *
     * @param suspensionState 中断状态
     * @return 流程定义列表
     * @since 1.0.0
     */
    List<ProcessDefinition> getProcessDefinitionListBySuspensionState(Integer suspensionState);

    /**
     * 基于流程模型，创建流程定义。
     *
     * @param model 流程模型
     * @param modelMetaInfo 流程模型元信息
     * @param bpmnBytes BPMN XML 字节数组
     * @param simpleJson 精简JSON
     * @param form 表单
     * @return 流程编号
     * @since 1.0.0
     */
    String createProcessDefinition(Model model, BpmModelMetaInfoVO modelMetaInfo,
                                   byte[] bpmnBytes, String simpleJson, BpmFormDO form);

    /**
     * 更新流程定义状态。
     *
     * @param id 流程定义的编号
     * @param state 状态
     * @since 1.0.0
     */
    void updateProcessDefinitionState(String id, Integer state);

    /**
     * 更新模型编号。
     *
     * @param modelId 流程定义编号
     * @param sort 排序
     * @since 1.0.0
     */
    void updateProcessDefinitionSortByModelId(String modelId, Long sort);

    /**
     * 获取流程定义对应的 BPMN。
     *
     * @param id 流程定义编号
     * @return BPMN
     * @since 1.0.0
     */
    BpmnModel getProcessDefinitionBpmnModel(String id);

    /**
     * 获取流程定义的信息。
     *
     * @param id 流程定义编号
     * @return 流程定义信息
     * @since 1.0.0
     */
    BpmProcessDefinitionInfoDO getProcessDefinitionInfo(String id);

    /**
     * 获取流程定义的信息 List。
     *
     * @param ids 流程定义编号数组
     * @return 流程额定义信息数组
     * @since 1.0.0
     */
    List<BpmProcessDefinitionInfoDO> getProcessDefinitionInfoList(Collection<String> ids);

    /**
     * 获取流程定义信息映射表。
     *
     * @param ids 编号集合
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    default Map<String, BpmProcessDefinitionInfoDO> getProcessDefinitionInfoMap(Set<String> ids) {
        return convertMap(getProcessDefinitionInfoList(ids), BpmProcessDefinitionInfoDO::getProcessDefinitionId);
    }

    /**
     * 获取流程定义编号对应的 ProcessDefinition。
     *
     * @param id 流程定义编号
     * @return 流程定义
     * @since 1.0.0
     */
    ProcessDefinition getProcessDefinition(String id);

    /**
     * 获取 ids 对应的 ProcessDefinition 数组。
     *
     * @param ids 编号的数组
     * @return 流程定义的数组
     * @since 1.0.0
     */
    List<ProcessDefinition> getProcessDefinitionList(Set<String> ids);

    /**
     * 获取流程定义映射表。
     *
     * @param ids 编号集合
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    default Map<String, ProcessDefinition> getProcessDefinitionMap(Set<String> ids) {
        return convertMap(getProcessDefinitionList(ids), ProcessDefinition::getId);
    }

    /**
     * 获取 deploymentId 对应的 ProcessDefinition。
     *
     * @param deploymentId 部署编号
     * @return 流程定义
     * @since 1.0.0
     */
    ProcessDefinition getProcessDefinitionByDeploymentId(String deploymentId);

    /**
     * 获取 deploymentIds 对应的 ProcessDefinition 数组。
     *
     * @param deploymentIds 部署编号的数组
     * @return 流程定义的数组
     * @since 1.0.0
     */
    List<ProcessDefinition> getProcessDefinitionListByDeploymentIds(Set<String> deploymentIds);

    /**
     * 获取流程定义标识对应的激活的流程定义。
     *
     * @param key 流程定义的标识
     * @return 流程定义
     * @since 1.0.0
     */
    ProcessDefinition getActiveProcessDefinition(String key);

    /**
     * 判断用户是否可以使用该流程定义，进行流程的发起。
     *
     * @param processDefinition 流程定义
     * @param userId 用户编号
     * @return 是否可以发起流程
     * @since 1.0.0
     */
    boolean canUserStartProcessDefinition(BpmProcessDefinitionInfoDO processDefinition, Long userId);

    /**
     * 获取 ids 对应的 Deployment Map。
     *
     * @param ids 部署编号的数组
     * @return 流程部署 Map
     * @since 1.0.0
     */
    default Map<String, Deployment> getDeploymentMap(Set<String> ids) {
        return convertMap(getDeploymentList(ids), Deployment::getId);
    }

    /**
     * 获取 ids 对应的 Deployment 数组。
     *
     * @param ids 部署编号的数组
     * @return 流程部署的数组
     * @since 1.0.0
     */
    List<Deployment> getDeploymentList(Set<String> ids);

    /**
     * 获取 id 对应的 Deployment。
     *
     * @param id 部署编号
     * @return 流程部署
     * @since 1.0.0
     */
    Deployment getDeployment(String id);


    /**
     * 获取当前租户下该模型历次发布的定义编号，供按模型清理流程数据。
     *
     * @param modelId 模型编号
     * @return 该模型的定义编号，未发布时返回空列表
     * @since 1.0.0
     */
    List<String> getDefinitionIdsByModelId(String modelId);

}
