package com.ruoyi.system.notice.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.notice.model.vo.NoticePageReqVO;
import com.ruoyi.system.notice.model.vo.NoticeSaveReqVO;
import com.ruoyi.system.notice.model.entity.NoticeDO;

import java.util.List;

/**
 * 通知公告服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface NoticeService {

    /**
     * 创建通知公告。
     *
     * @param createReqVO 通知公告
     * @return 编号
     * @since 1.0.0
     */
    Long createNotice(NoticeSaveReqVO createReqVO);

    /**
     * 更新通知公告。
     *
     * @param reqVO 通知公告
     * @since 1.0.0
     */
    void updateNotice(NoticeSaveReqVO reqVO);

    /**
     * 删除通知公告。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteNotice(Long id);

    /**
     * 批量删除通知公告。
     *
     * @param ids 编号列表
     * @since 1.0.0
     */
    void deleteNoticeList(List<Long> ids);

    /**
     * 获取通知公告分页列表。
     *
     * @param reqVO 分页条件
     * @return 部门分页列表
     * @since 1.0.0
     */
    PageResult<NoticeDO> getNoticePage(NoticePageReqVO reqVO);

    /**
     * 获取通知公告。
     *
     * @param id 编号
     * @return 通知公告
     * @since 1.0.0
     */
    NoticeDO getNotice(Long id);

}
