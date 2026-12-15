package com.ruoyi.system.notify.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplatePageReqVO;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplateSaveReqVO;
import com.ruoyi.system.notify.model.entity.NotifyTemplateDO;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

/**
 * 站内信模版服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface NotifyTemplateService {

    /**
     * 创建站内信模版。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createNotifyTemplate(@Valid NotifyTemplateSaveReqVO createReqVO);

    /**
     * 更新站内信模版。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateNotifyTemplate(@Valid NotifyTemplateSaveReqVO updateReqVO);

    /**
     * 删除站内信模版。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteNotifyTemplate(Long id);

    /**
     * 批量删除站内信模版。
     *
     * @param ids 编号列表
     * @since 1.0.0
     */
    void deleteNotifyTemplateList(List<Long> ids);

    /**
     * 获取站内信模版。
     *
     * @param id 编号
     * @return 站内信模版
     * @since 1.0.0
     */
    NotifyTemplateDO getNotifyTemplate(Long id);

    /**
     * 获取站内信模板，从缓存中。
     *
     * @param code 模板编码
     * @return 站内信模板
     * @since 1.0.0
     */
    NotifyTemplateDO getNotifyTemplateByCodeFromCache(String code);

    /**
     * 获取站内信模版分页。
     *
     * @param pageReqVO 分页查询
     * @return 站内信模版分页
     * @since 1.0.0
     */
    PageResult<NotifyTemplateDO> getNotifyTemplatePage(NotifyTemplatePageReqVO pageReqVO);

    /**
     * 获取指定状态的站内信模版列表。
     *
     * @param status 状态
     * @return 站内信模版列表
     * @since 1.0.0
     */
    List<NotifyTemplateDO> getNotifyTemplateListByStatus(Integer status);

    /**
     * 格式化站内信内容。
     *
     * @param content 站内信模板的内容
     * @param params 站内信内容的参数
     * @return 格式化后的内容
     * @since 1.0.0
     */
    String formatNotifyTemplateContent(String content, Map<String, Object> params);

}
