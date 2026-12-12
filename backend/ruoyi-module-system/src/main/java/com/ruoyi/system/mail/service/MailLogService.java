package com.ruoyi.system.mail.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.mail.model.vo.log.MailLogPageReqVO;
import com.ruoyi.system.mail.model.entity.MailAccountDO;
import com.ruoyi.system.mail.model.entity.MailLogDO;
import com.ruoyi.system.mail.model.entity.MailTemplateDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 邮件日志服务接口。
 *
 * 上游版本记录为 2022-03-21。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface MailLogService {

    /**
     * 邮件日志分页。
     *
     * @param pageVO 分页参数
     * @return 分页结果
     * @since 1.0.0
     */
    PageResult<MailLogDO> getMailLogPage(MailLogPageReqVO pageVO);

    /**
     * 获取指定编号的邮件日志。
     *
     * @param id 日志编号
     * @return 邮件日志
     * @since 1.0.0
     */
    MailLogDO getMailLog(Long id);

    /**
     * 创建邮件日志。
     *
     * @param userId 用户编码
     * @param userType 用户类型
     * @param toMails 收件人邮件
     * @param ccMails 收件人邮件
     * @param bccMails 收件人邮件
     * @param account 邮件账号信息
     * @param template 模版信息
     * @param templateContent 模版内容
     * @param templateParams 模版参数
     * @param isSend 是否发送成功
     * @return 日志编号
     * @since 1.0.0
     */
    Long createMailLog(Long userId, Integer userType,
                       Collection<String> toMails, Collection<String> ccMails, Collection<String> bccMails,
                       MailAccountDO account, MailTemplateDO template,
                       String templateContent, Map<String, Object> templateParams, Boolean isSend);

    /**
     * 更新邮件发送结果。
     *
     * @param logId 日志编号
     * @param messageId 发送后的消息编号
     * @param exception 发送异常
     * @since 1.0.0
     */
    void updateMailSendResult(Long logId, String messageId, Exception exception);

}
