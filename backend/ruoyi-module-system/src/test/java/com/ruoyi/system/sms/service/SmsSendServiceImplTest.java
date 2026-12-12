package com.ruoyi.system.sms.service;

import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.core.KeyValue;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.system.sms.gateway.client.SmsClient;
import com.ruoyi.system.sms.gateway.client.dto.SmsReceiveRespDTO;
import com.ruoyi.system.sms.gateway.client.dto.SmsSendRespDTO;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.system.sms.model.entity.SmsChannelDO;
import com.ruoyi.system.sms.model.entity.SmsTemplateDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.sms.messaging.message.SmsSendMessage;
import com.ruoyi.system.sms.messaging.producer.SmsProducer;
import com.ruoyi.system.user.service.AdminUserService;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 验证 SmsSendServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class SmsSendServiceImplTest extends BaseMockitoUnitTest {

    /**
     * 短信发送服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private SmsSendServiceImpl smsSendService;

    /**
     * 模拟后台用户服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private AdminUserService adminUserService;
    /**
     * 模拟短信渠道服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private SmsChannelService smsChannelService;
    /**
     * 模拟短信模板服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private SmsTemplateService smsTemplateService;
    /**
     * 模拟短信日志服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private SmsLogService smsLogService;
    /**
     * 短信生产者。
     *
     * @since 1.0.0
     */
    @Mock
    private SmsProducer smsProducer;

    /**
     * 核对 sendSingleSmsToAdmin 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendSingleSmsToAdmin() {
        Long userId = randomLongId();
        String templateCode = randomString();
        Map<String, Object> templateParams = MapUtil.<String, Object>builder().put("code", "1234")
                .put("op", "login").build();
        // mock adminUserService 的方法
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setMobile("15601691300"));
        when(adminUserService.getUser(eq(userId))).thenReturn(user);

        // mock SmsTemplateService 的方法
        SmsTemplateDO template = randomPojo(SmsTemplateDO.class, o -> {
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setContent("验证码为{code}, 操作为{op}");
            o.setParams(Lists.newArrayList("code", "op"));
        });
        when(smsTemplateService.getSmsTemplateByCodeFromCache(eq(templateCode))).thenReturn(template);
        String content = randomString();
        when(smsTemplateService.formatSmsTemplateContent(eq(template.getContent()), eq(templateParams)))
                .thenReturn(content);
        // mock SmsChannelService 的方法
        SmsChannelDO smsChannel = randomPojo(SmsChannelDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        when(smsChannelService.getSmsChannel(eq(template.getChannelId()))).thenReturn(smsChannel);
        // mock SmsLogService 的方法
        Long smsLogId = randomLongId();
        when(smsLogService.createSmsLog(eq(user.getMobile()), eq(userId), eq(UserTypeEnum.ADMIN.getValue()), eq(Boolean.TRUE), eq(template),
                eq(content), eq(templateParams))).thenReturn(smsLogId);

        Long resultSmsLogId = smsSendService.sendSingleSmsToAdmin(null, userId, templateCode, templateParams);
        assertEquals(smsLogId, resultSmsLogId);
        verify(smsProducer).sendSmsSendMessage(eq(smsLogId), eq(user.getMobile()),
                eq(template.getChannelId()), eq(template.getApiTemplateId()),
                eq(Lists.newArrayList(new KeyValue<>("code", "1234"), new KeyValue<>("op", "login"))));
    }

    /**
     * 发送成功，当短信模板开启时。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendSingleSms_successWhenSmsTemplateEnable() {
        String mobile = randomString();
        Long userId = randomLongId();
        Integer userType = randomEle(UserTypeEnum.values()).getValue();
        String templateCode = randomString();
        Map<String, Object> templateParams = MapUtil.<String, Object>builder().put("code", "1234")
                .put("op", "login").build();
        // mock SmsTemplateService 的方法
        SmsTemplateDO template = randomPojo(SmsTemplateDO.class, o -> {
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setContent("验证码为{code}, 操作为{op}");
            o.setParams(Lists.newArrayList("code", "op"));
        });
        when(smsTemplateService.getSmsTemplateByCodeFromCache(eq(templateCode))).thenReturn(template);
        String content = randomString();
        when(smsTemplateService.formatSmsTemplateContent(eq(template.getContent()), eq(templateParams)))
                .thenReturn(content);
        // mock SmsChannelService 的方法
        SmsChannelDO smsChannel = randomPojo(SmsChannelDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        when(smsChannelService.getSmsChannel(eq(template.getChannelId()))).thenReturn(smsChannel);
        // mock SmsLogService 的方法
        Long smsLogId = randomLongId();
        when(smsLogService.createSmsLog(eq(mobile), eq(userId), eq(userType), eq(Boolean.TRUE), eq(template),
                eq(content), eq(templateParams))).thenReturn(smsLogId);

        Long resultSmsLogId = smsSendService.sendSingleSms(mobile, userId, userType, templateCode, templateParams);
        assertEquals(smsLogId, resultSmsLogId);
        verify(smsProducer).sendSmsSendMessage(eq(smsLogId), eq(mobile),
                eq(template.getChannelId()), eq(template.getApiTemplateId()),
                eq(Lists.newArrayList(new KeyValue<>("code", "1234"), new KeyValue<>("op", "login"))));
    }

    /**
     * 发送成功，当短信模板关闭时。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendSingleSms_successWhenSmsTemplateDisable() {
        String mobile = randomString();
        Long userId = randomLongId();
        Integer userType = randomEle(UserTypeEnum.values()).getValue();
        String templateCode = randomString();
        Map<String, Object> templateParams = MapUtil.<String, Object>builder().put("code", "1234")
                .put("op", "login").build();
        // mock SmsTemplateService 的方法
        SmsTemplateDO template = randomPojo(SmsTemplateDO.class, o -> {
            o.setStatus(CommonStatusEnum.DISABLE.getStatus());
            o.setContent("验证码为{code}, 操作为{op}");
            o.setParams(Lists.newArrayList("code", "op"));
        });
        when(smsTemplateService.getSmsTemplateByCodeFromCache(eq(templateCode))).thenReturn(template);
        String content = randomString();
        when(smsTemplateService.formatSmsTemplateContent(eq(template.getContent()), eq(templateParams)))
                .thenReturn(content);
        // mock SmsChannelService 的方法
        SmsChannelDO smsChannel = randomPojo(SmsChannelDO.class, o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        when(smsChannelService.getSmsChannel(eq(template.getChannelId()))).thenReturn(smsChannel);
        // mock SmsLogService 的方法
        Long smsLogId = randomLongId();
        when(smsLogService.createSmsLog(eq(mobile), eq(userId), eq(userType), eq(Boolean.FALSE), eq(template),
                eq(content), eq(templateParams))).thenReturn(smsLogId);

        Long resultSmsLogId = smsSendService.sendSingleSms(mobile, userId, userType, templateCode, templateParams);
        assertEquals(smsLogId, resultSmsLogId);
        verify(smsProducer, times(0)).sendSmsSendMessage(anyLong(), anyString(),
                anyLong(), any(), anyList());
    }

    /**
     * 验证 validateSmsTemplate 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCheckSmsTemplateValid_notExists() {
        String templateCode = randomString();

        assertServiceException(() -> smsSendService.validateSmsTemplate(templateCode),
                SMS_SEND_TEMPLATE_NOT_EXISTS);
    }

    /**
     * 验证 buildTemplateParams 在 paramMiss 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testBuildTemplateParams_paramMiss() {
        SmsTemplateDO template = randomPojo(SmsTemplateDO.class,
                o -> o.setParams(Lists.newArrayList("code")));
        Map<String, Object> templateParams = new HashMap<>();

        assertServiceException(() -> smsSendService.buildTemplateParams(template, templateParams),
                SMS_SEND_MOBILE_TEMPLATE_PARAM_MISS, "code");
    }

    /**
     * 验证 validateMobile 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCheckMobile_notExists() {

        assertServiceException(() -> smsSendService.validateMobile(null),
                SMS_SEND_MOBILE_NOT_EXISTS);
    }

    /**
     * 验证 sendBatchSms 在异常分支抛出 UnsupportedOperationException。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendBatchNotify() {

        UnsupportedOperationException exception = Assertions.assertThrows(
                UnsupportedOperationException.class,
                () -> smsSendService.sendBatchSms(null, null, null, null, null)
        );
        assertEquals("暂时不支持该操作，感兴趣可以实现该功能哟！", exception.getMessage());
    }

    /**
     * 核对 doSendSms 的调用参数与执行次数。
     *
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    @SuppressWarnings("unchecked")
    public void testDoSendSms() throws Throwable {
        SmsSendMessage message = randomPojo(SmsSendMessage.class);
        // mock SmsClientFactory 的方法
        SmsClient smsClient = spy(SmsClient.class);
        when(smsChannelService.getSmsClient(eq(message.getChannelId()))).thenReturn(smsClient);
        // mock SmsClient 的方法
        SmsSendRespDTO sendResult = randomPojo(SmsSendRespDTO.class);
        when(smsClient.sendSms(eq(message.getLogId()), eq(message.getMobile()), eq(message.getApiTemplateId()),
                eq(message.getTemplateParams()))).thenReturn(sendResult);

        smsSendService.doSendSms(message);
        verify(smsLogService).updateSmsSendResult(eq(message.getLogId()),
                eq(sendResult.getSuccess()), eq(sendResult.getApiCode()),
                eq(sendResult.getApiMsg()), eq(sendResult.getApiRequestId()), eq(sendResult.getSerialNo()));
    }

    /**
     * 核对 receiveSmsStatus 的调用参数与执行次数。
     *
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testReceiveSmsStatus() throws Throwable {
        String channelCode = randomString();
        String text = randomString();
        // mock SmsClientFactory 的方法
        SmsClient smsClient = mock(SmsClient.class);
        when(smsChannelService.getSmsClient(eq(channelCode))).thenReturn(smsClient);
        // mock SmsClient 的方法：一条成功、一条失败
        SmsReceiveRespDTO successResult = new SmsReceiveRespDTO().setSuccess(true)
                .setErrorCode("DELIVRD").setErrorMsg("用户接收成功").setMobile("15601691300")
                .setReceiveTime(LocalDateTime.of(2026, 1, 2, 3, 4, 5))
                .setSerialNo("serial-success").setLogId(1024L);
        SmsReceiveRespDTO failureResult = new SmsReceiveRespDTO().setSuccess(false)
                .setErrorCode("UNDELIV").setErrorMsg("用户关机").setMobile("15601691301")
                .setReceiveTime(LocalDateTime.of(2026, 1, 2, 3, 4, 6))
                .setSerialNo("serial-failure").setLogId(2048L);
        when(smsClient.parseSmsReceiveStatus(eq(text))).thenReturn(List.of(successResult, failureResult));

        smsSendService.receiveSmsStatus(channelCode, text);
        verify(smsLogService).updateSmsReceiveResult(eq(1024L), eq("serial-success"), eq(true),
                eq(LocalDateTime.of(2026, 1, 2, 3, 4, 5)), eq("DELIVRD"), eq("用户接收成功"));
        verify(smsLogService).updateSmsReceiveResult(eq(2048L), eq("serial-failure"), eq(false),
                eq(LocalDateTime.of(2026, 1, 2, 3, 4, 6)), eq("UNDELIV"), eq("用户关机"));
        verifyNoMoreInteractions(smsLogService);
    }

}
