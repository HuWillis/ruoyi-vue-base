package com.ruoyi.system.sms.service;

import java.util.List;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.sms.model.vo.log.SmsLogPageReqVO;
import com.ruoyi.system.sms.model.entity.SmsLogDO;
import com.ruoyi.system.sms.model.entity.SmsTemplateDO;
import com.ruoyi.system.sms.mapper.SmsLogMapper;
import com.ruoyi.system.sms.model.enums.SmsReceiveStatusEnum;
import com.ruoyi.system.sms.model.enums.SmsSendStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * 短信日志服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@Service
public class SmsLogServiceImpl implements SmsLogService {

    /**
     * 短信日志数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsLogMapper smsLogMapper;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createSmsLog(String mobile, Long userId, Integer userType, Boolean isSend,
                             SmsTemplateDO template, String templateContent, Map<String, Object> templateParams) {
        SmsLogDO.SmsLogDOBuilder logBuilder = SmsLogDO.builder();
        // 根据是否要发送，设置状态
        logBuilder.sendStatus(Objects.equals(isSend, true) ? SmsSendStatusEnum.INIT.getStatus()
                : SmsSendStatusEnum.IGNORE.getStatus());
        // 设置手机相关字段
        logBuilder.mobile(mobile).userId(userId).userType(userType);
        // 设置模板相关字段
        logBuilder.templateId(template.getSmsTemplateId()).templateCode(template.getCode()).templateType(template.getType());
        logBuilder.templateContent(templateContent).templateParams(templateParams)
                .apiTemplateId(template.getApiTemplateId());
        // 设置渠道相关字段
        logBuilder.channelId(template.getChannelId()).channelCode(template.getChannelCode());
        // 设置接收相关字段
        logBuilder.receiveStatus(SmsReceiveStatusEnum.INIT.getStatus());

        SmsLogDO logDO = logBuilder.build();
        smsLogMapper.insert(logDO);
        return logDO.getSmsLogId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateSmsSendResult(Long id, Boolean success,
                                    String apiSendCode, String apiSendMsg,
                                    String apiRequestId, String apiSerialNo) {
        SmsSendStatusEnum sendStatus = success ? SmsSendStatusEnum.SUCCESS : SmsSendStatusEnum.FAILURE;
        smsLogMapper.updateById(SmsLogDO.builder().smsLogId(id)
                .sendStatus(sendStatus.getStatus()).sendTime(LocalDateTime.now())
                .apiSendCode(apiSendCode).apiSendMsg(apiSendMsg)
                .apiRequestId(apiRequestId).apiSerialNo(apiSerialNo).build());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateSmsReceiveResult(String channelCode, Long id, String apiSerialNo, Boolean success, LocalDateTime receiveTime,
                                       String apiReceiveCode, String apiReceiveMsg) {
        SmsReceiveStatusEnum receiveStatus = Objects.equals(success, true) ?
                SmsReceiveStatusEnum.SUCCESS : SmsReceiveStatusEnum.FAILURE;
        // 供应商解析器不绑定账户。只从发送日志解析租户，流水无法唯一定位时拒绝写入。
        if (!StringUtils.hasText(channelCode) || !StringUtils.hasText(apiSerialNo)) {
            return;
        }
        List<SmsLogDO> matches = TenantUtils.executeIgnore(() -> smsLogMapper.selectList(
                new LambdaQueryWrapperX<SmsLogDO>()
                        .select(SmsLogDO::getSmsLogId, SmsLogDO::getTenantId, SmsLogDO::getChannelId)
                        .eq(SmsLogDO::getChannelCode, channelCode)
                        .eq(SmsLogDO::getApiSerialNo, apiSerialNo)
                        .eq(id != null && id > 0, SmsLogDO::getSmsLogId, id)
                        .gt(SmsLogDO::getTenantId, 0).last("LIMIT 2")));
        if (matches.size() != 1 || matches.get(0).getChannelId() == null) {
            return;
        }
        SmsLogDO target = matches.get(0);
        TenantUtils.execute(target.getTenantId(), () -> smsLogMapper.updateById(SmsLogDO.builder()
                .smsLogId(target.getSmsLogId()).receiveStatus(receiveStatus.getStatus())
                .receiveTime(receiveTime).apiReceiveCode(apiReceiveCode).apiReceiveMsg(apiReceiveMsg).build()));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public SmsLogDO getSmsLog(Long id) {
        return smsLogMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<SmsLogDO> getSmsLogPage(SmsLogPageReqVO pageReqVO) {
        return smsLogMapper.selectPage(pageReqVO);
    }

}
