package com.ruoyi.workflow.instance.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstanceCopyPageReqVO;
import com.ruoyi.workflow.instance.model.entity.BpmProcessInstanceCopyDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护流程实例抄送记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmProcessInstanceCopyMapper extends BaseMapperX<BpmProcessInstanceCopyDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param loginUserId 登录用户编号
     * @param reqVO 管理端流程实例抄送的分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<BpmProcessInstanceCopyDO> selectPage(Long loginUserId, BpmProcessInstanceCopyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BpmProcessInstanceCopyDO>()
                .eqIfPresent(BpmProcessInstanceCopyDO::getUserId, loginUserId)
                .likeIfPresent(BpmProcessInstanceCopyDO::getProcessInstanceName, reqVO.getProcessInstanceName())
                .betweenIfPresent(BpmProcessInstanceCopyDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(BpmProcessInstanceCopyDO::getProcessInstanceCopyId));
    }

    /**
     * 按流程实例编号删除记录。
     *
     * @param processInstanceId 流程实例编号
     * @since 1.0.0
     */
    default void deleteByProcessInstanceId(String processInstanceId) {
        delete(BpmProcessInstanceCopyDO::getProcessInstanceId, processInstanceId);
    }

}
