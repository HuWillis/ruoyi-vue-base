package com.ruoyi.system.notify.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.notify.model.vo.message.NotifyMessageMyPageReqVO;
import com.ruoyi.system.notify.model.vo.message.NotifyMessagePageReqVO;
import com.ruoyi.system.notify.model.entity.NotifyMessageDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 查询和维护站内信消息记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface NotifyMessageMapper extends BaseMapperX<NotifyMessageDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端站内信分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<NotifyMessageDO> selectPage(NotifyMessagePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<NotifyMessageDO>()
                .eqIfPresent(NotifyMessageDO::getUserId, reqVO.getUserId())
                .eqIfPresent(NotifyMessageDO::getUserType, reqVO.getUserType())
                .likeIfPresent(NotifyMessageDO::getTemplateCode, reqVO.getTemplateCode())
                .eqIfPresent(NotifyMessageDO::getTemplateType, reqVO.getTemplateType())
                .betweenIfPresent(NotifyMessageDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(NotifyMessageDO::getNotifyMessageId));
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端站内信分页
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<NotifyMessageDO> selectPage(NotifyMessageMyPageReqVO reqVO, Long userId, Integer userType) {
        return selectPage(reqVO, new LambdaQueryWrapperX<NotifyMessageDO>()
                .eqIfPresent(NotifyMessageDO::getReadStatus, reqVO.getReadStatus())
                .betweenIfPresent(NotifyMessageDO::getCreateTime, reqVO.getCreateTime())
                .eq(NotifyMessageDO::getUserId, userId)
                .eq(NotifyMessageDO::getUserType, userType)
                .orderByDesc(NotifyMessageDO::getNotifyMessageId));
    }

    /**
     * 对站内信消息记录执行 updateListRead 操作。
     *
     * @param ids 编号集合
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 受影响的记录数
     * @since 1.0.0
     */
    default int updateListRead(Collection<Long> ids, Long userId, Integer userType) {
        return update(new NotifyMessageDO().setReadStatus(true).setReadTime(LocalDateTime.now()),
                new LambdaQueryWrapperX<NotifyMessageDO>()
                        .in(NotifyMessageDO::getNotifyMessageId, ids)
                        .eq(NotifyMessageDO::getUserId, userId)
                        .eq(NotifyMessageDO::getUserType, userType)
                        .eq(NotifyMessageDO::getReadStatus, false));
    }

    /**
     * 对站内信消息记录执行 updateListRead 操作。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 受影响的记录数
     * @since 1.0.0
     */
    default int updateListRead(Long userId, Integer userType) {
        return update(new NotifyMessageDO().setReadStatus(true).setReadTime(LocalDateTime.now()),
                new LambdaQueryWrapperX<NotifyMessageDO>()
                        .eq(NotifyMessageDO::getUserId, userId)
                        .eq(NotifyMessageDO::getUserType, userType)
                        .eq(NotifyMessageDO::getReadStatus, false));
    }

    /**
     * 按指定条件查询站内信持久化对象。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @param size 大小
     * @return 站内信列表
     * @since 1.0.0
     */
    default List<NotifyMessageDO> selectUnreadListByUserIdAndUserType(Long userId, Integer userType, Integer size) {
        return selectListLimitN(new LambdaQueryWrapperX<NotifyMessageDO>()
                .eq(NotifyMessageDO::getUserId, userId)
                .eq(NotifyMessageDO::getUserType, userType)
                .eq(NotifyMessageDO::getReadStatus, false)
                .orderByDesc(NotifyMessageDO::getNotifyMessageId), size);
    }

    /**
     * 按指定条件查询记录。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 指定用户未读的消息条数
     * @since 1.0.0
     */
    default Long selectUnreadCountByUserIdAndUserType(Long userId, Integer userType) {
        return selectCount(new LambdaQueryWrapperX<NotifyMessageDO>()
                .eq(NotifyMessageDO::getReadStatus, false)
                .eq(NotifyMessageDO::getUserId, userId)
                .eq(NotifyMessageDO::getUserType, userType));
    }

}
