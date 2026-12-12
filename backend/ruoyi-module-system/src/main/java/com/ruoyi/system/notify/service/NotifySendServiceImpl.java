package com.ruoyi.system.notify.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.system.notify.model.entity.NotifyTemplateDO;
import com.google.common.annotations.VisibleForTesting;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.annotation.Resource;
import java.util.Map;
import java.util.Objects;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;

/**
 * 站内信发送服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
@Slf4j
public class NotifySendServiceImpl implements NotifySendService {

    /**
     * 站内信模版服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private NotifyTemplateService notifyTemplateService;

    /**
     * 站内信服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private NotifyMessageService notifyMessageService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long sendSingleNotifyToAdmin(Long userId, String templateCode, Map<String, Object> templateParams) {
        return sendSingleNotify(userId, UserTypeEnum.ADMIN.getValue(), templateCode, templateParams);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long sendSingleNotifyToMember(Long userId, String templateCode, Map<String, Object> templateParams) {
        return sendSingleNotify(userId, UserTypeEnum.MEMBER.getValue(), templateCode, templateParams);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long sendSingleNotify(Long userId, Integer userType, String templateCode, Map<String, Object> templateParams) {
        // 校验模版
        NotifyTemplateDO template = validateNotifyTemplate(templateCode);
        if (Objects.equals(template.getStatus(), CommonStatusEnum.DISABLE.getStatus())) {
            log.info("[sendSingleNotify][模版({})已经关闭，无法给用户({}/{})发送]", templateCode, userId, userType);
            return null;
        }
        validateTemplateParams(template, templateParams);

        // 发送站内信
        String content = notifyTemplateService.formatNotifyTemplateContent(template.getContent(), templateParams);
        return notifyMessageService.createNotifyMessage(userId, userType, template, content, templateParams);
    }

    /**
     * 校验站内信模板。
     *
     * @param templateCode 模板编码
     * @return 站内信模版持久化对象
     * @since 1.0.0
     */
    @VisibleForTesting
    public NotifyTemplateDO validateNotifyTemplate(String templateCode) {
        // 获得站内信模板。考虑到效率，从缓存中获取
        NotifyTemplateDO template = notifyTemplateService.getNotifyTemplateByCodeFromCache(templateCode);
        // 站内信模板不存在
        if (template == null) {
            throw exception(NOTIFY_TEMPLATE_NOT_EXISTS);
        }
        return template;
    }

    /**
     * 校验站内信模版参数是否确实。
     *
     * @param template 邮箱模板
     * @param templateParams 参数列表
     * @since 1.0.0
     */
    @VisibleForTesting
    public void validateTemplateParams(NotifyTemplateDO template, Map<String, Object> templateParams) {
        template.getParams().forEach(key -> {
            Object value = templateParams.get(key);
            if (value == null) {
                throw exception(NOTIFY_SEND_TEMPLATE_PARAM_MISS, key);
            }
        });
    }
}
