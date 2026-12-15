package com.ruoyi.system.logger.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.logger.api.dto.OperateLogPageReqDTO;
import com.ruoyi.system.logger.model.vo.operatelog.OperateLogPageReqVO;
import com.ruoyi.system.logger.model.entity.OperateLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护操作日志记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface OperateLogMapper extends BaseMapperX<OperateLogDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param pageReqDTO 管理端操作日志分页列表
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<OperateLogDO> selectPage(OperateLogPageReqVO pageReqDTO) {
        return selectPage(pageReqDTO, new LambdaQueryWrapperX<OperateLogDO>()
                .eqIfPresent(OperateLogDO::getTraceId, pageReqDTO.getTraceId())
                .eqIfPresent(OperateLogDO::getUserId, pageReqDTO.getUserId())
                .eqIfPresent(OperateLogDO::getBizId, pageReqDTO.getBizId())
                .likeIfPresent(OperateLogDO::getType, pageReqDTO.getType())
                .likeIfPresent(OperateLogDO::getSubType, pageReqDTO.getSubType())
                .likeIfPresent(OperateLogDO::getAction, pageReqDTO.getAction())
                .betweenIfPresent(OperateLogDO::getCreateTime, pageReqDTO.getCreateTime())
                .orderByDesc(OperateLogDO::getOperateLogId));
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param pageReqDTO 操作日志分页 Request DTO
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<OperateLogDO> selectPage(OperateLogPageReqDTO pageReqDTO) {
        return selectPage(pageReqDTO, new LambdaQueryWrapperX<OperateLogDO>()
                .eqIfPresent(OperateLogDO::getType, pageReqDTO.getType())
                .eqIfPresent(OperateLogDO::getBizId, pageReqDTO.getBizId())
                .eqIfPresent(OperateLogDO::getUserId, pageReqDTO.getUserId())
                .orderByDesc(OperateLogDO::getOperateLogId));
    }

}
