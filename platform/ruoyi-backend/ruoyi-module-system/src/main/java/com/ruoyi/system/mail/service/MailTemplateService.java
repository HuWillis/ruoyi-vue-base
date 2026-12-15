package com.ruoyi.system.mail.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.mail.model.vo.template.MailTemplatePageReqVO;
import com.ruoyi.system.mail.model.vo.template.MailTemplateSaveReqVO;
import com.ruoyi.system.mail.model.entity.MailTemplateDO;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

/**
 * 邮件模版服务接口。
 * <p>
 * 上游版本记录为 2022-03-21。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface MailTemplateService {

    /**
     * 邮件模版创建。
     *
     * @param createReqVO 邮件信息
     * @return 编号
     * @since 1.0.0
     */
    Long createMailTemplate(@Valid MailTemplateSaveReqVO createReqVO);

    /**
     * 邮件模版修改。
     *
     * @param updateReqVO 邮件信息
     * @since 1.0.0
     */
    void updateMailTemplate(@Valid MailTemplateSaveReqVO updateReqVO);

    /**
     * 邮件模版删除。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteMailTemplate(Long id);

    /**
     * 批量删除邮件模版。
     *
     * @param ids 编号列表
     * @since 1.0.0
     */
    void deleteMailTemplateList(List<Long> ids);

    /**
     * 获取邮件模版。
     *
     * @param id 编号
     * @return 邮件模版
     * @since 1.0.0
     */
    MailTemplateDO getMailTemplate(Long id);

    /**
     * 获取邮件模版分页。
     *
     * @param pageReqVO 模版信息
     * @return 邮件模版分页信息
     * @since 1.0.0
     */
    PageResult<MailTemplateDO> getMailTemplatePage(MailTemplatePageReqVO pageReqVO);

    /**
     * 获取邮件模板数组。
     *
     * @return 模版数组
     * @since 1.0.0
     */
    List<MailTemplateDO> getMailTemplateList();

    /**
     * 获取指定状态的邮件模版数组。
     *
     * @param status 状态
     * @return 邮件模版数组
     * @since 1.0.0
     */
    List<MailTemplateDO> getMailTemplateListByStatus(Integer status);

    /**
     * 从缓存中获取邮件模版。
     *
     * @param code 模板编码
     * @return 邮件模板
     * @since 1.0.0
     */
    MailTemplateDO getMailTemplateByCodeFromCache(String code);

    /**
     * 邮件模版内容合成。
     *
     * @param content 邮件模版
     * @param params 合成参数
     * @return 格式化后的内容
     * @since 1.0.0
     */
    String formatMailTemplateContent(String content, Map<String, Object> params);

    /**
     * 获取指定邮件账号下的邮件模板数量。
     *
     * @param accountId 账号编号
     * @return 数量
     * @since 1.0.0
     */
    long getMailTemplateCountByAccountId(Long accountId);

}
