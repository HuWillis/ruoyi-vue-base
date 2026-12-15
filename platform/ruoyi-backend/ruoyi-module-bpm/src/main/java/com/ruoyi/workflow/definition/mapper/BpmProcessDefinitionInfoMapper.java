package com.ruoyi.workflow.definition.mapper;

import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 查询和维护流程定义信息记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmProcessDefinitionInfoMapper extends BaseMapperX<BpmProcessDefinitionInfoDO> {

    /**
     * 按流程定义编号集合查询记录列表。
     *
     * @param processDefinitionIds 流程定义编号集合
     * @return BPM 流程定义的扩展信息列表
     * @since 1.0.0
     */
    default List<BpmProcessDefinitionInfoDO> selectListByProcessDefinitionIds(Collection<String> processDefinitionIds) {
        return selectList(BpmProcessDefinitionInfoDO::getProcessDefinitionId, processDefinitionIds);
    }

    /**
     * 按流程定义编号查询记录。
     *
     * @param processDefinitionId 流程定义编号
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default BpmProcessDefinitionInfoDO selectByProcessDefinitionId(String processDefinitionId) {
        return selectOne(BpmProcessDefinitionInfoDO::getProcessDefinitionId, processDefinitionId);
    }

    /**
     * 按模型编号更新记录。
     *
     * @param modelId 模型编号
     * @param updateObj BPM 流程定义的扩展信息
     * @since 1.0.0
     */
    default void updateByModelId(String modelId, BpmProcessDefinitionInfoDO updateObj) {
        update(updateObj,
                new LambdaQueryWrapperX<BpmProcessDefinitionInfoDO>().eq(BpmProcessDefinitionInfoDO::getModelId, modelId));
    }

}
