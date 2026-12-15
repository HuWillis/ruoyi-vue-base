package com.ruoyi.system.notify.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.notify.model.vo.message.NotifyMessageMyPageReqVO;
import com.ruoyi.system.notify.model.vo.message.NotifyMessagePageReqVO;
import com.ruoyi.system.notify.model.entity.NotifyMessageDO;
import com.ruoyi.system.notify.model.entity.NotifyTemplateDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 站内信服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface NotifyMessageService {

    /**
     * 创建站内信。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @param template 模版信息
     * @param templateContent 模版内容
     * @param templateParams 模版参数
     * @return 站内信编号
     * @since 1.0.0
     */
    Long createNotifyMessage(Long userId, Integer userType,
                             NotifyTemplateDO template, String templateContent, Map<String, Object> templateParams);

    /**
     * 获取站内信分页。
     *
     * @param pageReqVO 分页查询
     * @return 站内信分页
     * @since 1.0.0
     */
    PageResult<NotifyMessageDO> getNotifyMessagePage(NotifyMessagePageReqVO pageReqVO);

    /**
     * 获取【我的】站内信分页。
     *
     * @param pageReqVO 分页查询
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 站内信分页
     * @since 1.0.0
     */
    PageResult<NotifyMessageDO> getMyMyNotifyMessagePage(NotifyMessageMyPageReqVO pageReqVO, Long userId, Integer userType);

    /**
     * 获取站内信。
     *
     * @param id 编号
     * @return 站内信
     * @since 1.0.0
     */
    NotifyMessageDO getNotifyMessage(Long id);

    /**
     * 获取【我的】未读站内信列表。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @param size 数量
     * @return 站内信列表
     * @since 1.0.0
     */
    List<NotifyMessageDO> getUnreadNotifyMessageList(Long userId, Integer userType, Integer size);

    /**
     * 统计用户未读站内信条数。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 返回未读站内信条数
     * @since 1.0.0
     */
    Long getUnreadNotifyMessageCount(Long userId, Integer userType);

    /**
     * 标记站内信为已读。
     *
     * @param ids 站内信编号集合
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 更新到的条数
     * @since 1.0.0
     */
    int updateNotifyMessageRead(Collection<Long> ids, Long userId, Integer userType);

    /**
     * 标记所有站内信为已读。
     *
     * @param userId 用户编号
     * @param userType 用户类型
     * @return 更新到的条数
     * @since 1.0.0
     */
    int updateAllNotifyMessageRead(Long userId, Integer userType);

}
