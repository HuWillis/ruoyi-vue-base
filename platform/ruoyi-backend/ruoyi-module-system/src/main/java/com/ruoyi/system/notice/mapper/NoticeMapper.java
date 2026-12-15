package com.ruoyi.system.notice.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.notice.model.vo.NoticePageReqVO;
import com.ruoyi.system.notice.model.entity.NoticeDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护公告记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface NoticeMapper extends BaseMapperX<NoticeDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端通知公告分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<NoticeDO> selectPage(NoticePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<NoticeDO>()
                .likeIfPresent(NoticeDO::getTitle, reqVO.getTitle())
                .eqIfPresent(NoticeDO::getStatus, reqVO.getStatus())
                .orderByDesc(NoticeDO::getNoticeId));
    }

}
