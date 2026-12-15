package com.ruoyi.system.sms.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.sms.model.vo.template.SmsTemplatePageReqVO;
import com.ruoyi.system.sms.model.vo.template.SmsTemplateSaveReqVO;
import com.ruoyi.system.sms.model.entity.SmsTemplateDO;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

/**
 * 短信模板服务接口。
 * <p>
 * 上游版本记录为 2021/1/25 9:24。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface SmsTemplateService {

    /**
     * 创建短信模板。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createSmsTemplate(@Valid SmsTemplateSaveReqVO createReqVO);

    /**
     * 更新短信模板。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateSmsTemplate(@Valid SmsTemplateSaveReqVO updateReqVO);

    /**
     * 删除短信模板。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteSmsTemplate(Long id);

    /**
     * 批量删除短信模板。
     *
     * @param ids 编号数组
     * @since 1.0.0
     */
    void deleteSmsTemplateList(List<Long> ids);

    /**
     * 获取短信模板。
     *
     * @param id 编号
     * @return 短信模板
     * @since 1.0.0
     */
    SmsTemplateDO getSmsTemplate(Long id);

    /**
     * 获取短信模板，从缓存中。
     *
     * @param code 模板编码
     * @return 短信模板
     * @since 1.0.0
     */
    SmsTemplateDO getSmsTemplateByCodeFromCache(String code);

    /**
     * 获取短信模板分页。
     *
     * @param pageReqVO 分页查询
     * @return 短信模板分页
     * @since 1.0.0
     */
    PageResult<SmsTemplateDO> getSmsTemplatePage(SmsTemplatePageReqVO pageReqVO);

    /**
     * 获取指定状态的短信模板列表。
     *
     * @param status 状态
     * @return 短信模板列表
     * @since 1.0.0
     */
    List<SmsTemplateDO> getSmsTemplateListByStatus(Integer status);

    /**
     * 获取指定短信渠道下的短信模板数量。
     *
     * @param channelId 短信渠道编号
     * @return 数量
     * @since 1.0.0
     */
    Long getSmsTemplateCountByChannelId(Long channelId);

    /**
     * 格式化短信内容。
     *
     * @param content 短信模板的内容
     * @param params 内容的参数
     * @return 格式化后的内容
     * @since 1.0.0
     */
    String formatSmsTemplateContent(String content, Map<String, Object> params);

}
