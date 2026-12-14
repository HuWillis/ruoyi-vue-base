package com.ruoyi.system.sms.service;

import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.ArrayUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.sms.model.vo.log.SmsLogPageReqVO;
import com.ruoyi.system.sms.model.entity.SmsLogDO;
import com.ruoyi.system.sms.model.entity.SmsTemplateDO;
import com.ruoyi.system.sms.mapper.SmsLogMapper;
import com.ruoyi.system.sms.model.enums.SmsReceiveStatusEnum;
import com.ruoyi.system.sms.model.enums.SmsSendStatusEnum;
import com.ruoyi.system.sms.model.enums.SmsTemplateTypeEnum;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.function.Consumer;

import static cn.hutool.core.util.RandomUtil.randomBoolean;
import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 验证 SmsLogServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(SmsLogServiceImpl.class)
public class SmsLogServiceImplTest extends BaseDbUnitTest {

    /**
     * 短信日志服务。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsLogServiceImpl smsLogService;

    /**
     * 短信日志数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsLogMapper smsLogMapper;

    /**
     * 逐项核对 getSmsLogPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsLogPage() {
        SmsLogDO dbSmsLog = randomSmsLogDO(o -> { // 等会查询到
            o.setChannelId(1L);
            o.setTemplateId(10L);
            o.setMobile("15601691300");
            o.setSendStatus(SmsSendStatusEnum.INIT.getStatus());
            o.setSendTime(buildTime(2020, 11, 11));
            o.setReceiveStatus(SmsReceiveStatusEnum.INIT.getStatus());
            o.setReceiveTime(buildTime(2021, 11, 11));
        });
        smsLogMapper.insert(dbSmsLog);
        // 测试 channelId 不匹配
        smsLogMapper.insert(cloneIgnoreId(dbSmsLog, o -> o.setChannelId(2L)));
        // 测试 templateId 不匹配
        smsLogMapper.insert(cloneIgnoreId(dbSmsLog, o -> o.setTemplateId(20L)));
        // 测试 mobile 不匹配
        smsLogMapper.insert(cloneIgnoreId(dbSmsLog, o -> o.setMobile("18818260999")));
        // 测试 sendStatus 不匹配
        smsLogMapper.insert(cloneIgnoreId(dbSmsLog, o -> o.setSendStatus(SmsSendStatusEnum.IGNORE.getStatus())));
        // 测试 sendTime 不匹配
        smsLogMapper.insert(cloneIgnoreId(dbSmsLog, o -> o.setSendTime(buildTime(2020, 12, 12))));
        // 测试 receiveStatus 不匹配
        smsLogMapper.insert(cloneIgnoreId(dbSmsLog, o -> o.setReceiveStatus(SmsReceiveStatusEnum.SUCCESS.getStatus())));
        // 测试 receiveTime 不匹配
        smsLogMapper.insert(cloneIgnoreId(dbSmsLog, o -> o.setReceiveTime(buildTime(2021, 12, 12))));
        SmsLogPageReqVO reqVO = new SmsLogPageReqVO();
        reqVO.setChannelId(1L);
        reqVO.setTemplateId(10L);
        reqVO.setMobile("156");
        reqVO.setSendStatus(SmsSendStatusEnum.INIT.getStatus());
        reqVO.setSendTime(buildBetweenTime(2020, 11, 1, 2020, 11, 30));
        reqVO.setReceiveStatus(SmsReceiveStatusEnum.INIT.getStatus());
        reqVO.setReceiveTime(buildBetweenTime(2021, 11, 1, 2021, 11, 30));

        PageResult<SmsLogDO> pageResult = smsLogService.getSmsLogPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbSmsLog, pageResult.getList().get(0));
    }

    /**
     * 核对 createSmsLog 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateSmsLog() {
        String mobile = randomString();
        Long userId = randomLongId();
        Integer userType = randomEle(UserTypeEnum.values()).getValue();
        Boolean isSend = randomBoolean();
        SmsTemplateDO templateDO = randomPojo(SmsTemplateDO.class,
                o -> o.setType(randomEle(SmsTemplateTypeEnum.values()).getType()));
        String templateContent = randomString();
        Map<String, Object> templateParams = randomTemplateParams();

        Long logId = smsLogService.createSmsLog(mobile, userId, userType, isSend,
                templateDO, templateContent, templateParams);
        SmsLogDO logDO = smsLogMapper.selectById(logId);
        assertEquals(isSend ? SmsSendStatusEnum.INIT.getStatus() : SmsSendStatusEnum.IGNORE.getStatus(),
                logDO.getSendStatus());
        assertEquals(mobile, logDO.getMobile());
        assertEquals(userType, logDO.getUserType());
        assertEquals(userId, logDO.getUserId());
        assertEquals(templateDO.getSmsTemplateId(), logDO.getTemplateId());
        assertEquals(templateDO.getCode(), logDO.getTemplateCode());
        assertEquals(templateDO.getType(), logDO.getTemplateType());
        assertEquals(templateDO.getChannelId(), logDO.getChannelId());
        assertEquals(templateDO.getChannelCode(), logDO.getChannelCode());
        assertEquals(templateContent, logDO.getTemplateContent());
        assertEquals(templateParams, logDO.getTemplateParams());
        assertEquals(SmsReceiveStatusEnum.INIT.getStatus(), logDO.getReceiveStatus());
    }

    /**
     * 核对 updateSmsSendResult 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateSmsSendResult() {
        SmsLogDO dbSmsLog = randomSmsLogDO(
                o -> o.setSendStatus(SmsSendStatusEnum.IGNORE.getStatus()));
        smsLogMapper.insert(dbSmsLog);
        Long id = dbSmsLog.getSmsLogId();
        Boolean success = randomBoolean();
        String apiSendCode = randomString();
        String apiSendMsg = randomString();
        String apiRequestId = randomString();
        String apiSerialNo = randomString();

        smsLogService.updateSmsSendResult(id, success,
                apiSendCode, apiSendMsg, apiRequestId, apiSerialNo);
        dbSmsLog = smsLogMapper.selectById(id);
        assertEquals(success ? SmsSendStatusEnum.SUCCESS.getStatus() : SmsSendStatusEnum.FAILURE.getStatus(),
                dbSmsLog.getSendStatus());
        assertNotNull(dbSmsLog.getSendTime());
        assertEquals(apiSendCode, dbSmsLog.getApiSendCode());
        assertEquals(apiSendMsg, dbSmsLog.getApiSendMsg());
        assertEquals(apiRequestId, dbSmsLog.getApiRequestId());
        assertEquals(apiSerialNo, dbSmsLog.getApiSerialNo());
    }

    /**
     * 同一渠道的流水号在两个租户重复时，缺少本地日志编号的回执不能写入任何租户。
     *
     * @since 1.0.0
     */
    @Test
    public void rejectAmbiguousReceipt() {
        SmsLogDO first = randomSmsLogDO(o -> o.setReceiveStatus(SmsReceiveStatusEnum.INIT.getStatus()));
        first.setTenantId(11L);
        smsLogMapper.insert(first);
        SmsLogDO second = cloneIgnoreId(first, o -> o.setTenantId(12L));
        smsLogMapper.insert(second);

        smsLogService.updateSmsReceiveResult(first.getChannelCode(), null, first.getApiSerialNo(), true,
                randomLocalDateTime(), randomString(), randomString());
        assertEquals(SmsReceiveStatusEnum.INIT.getStatus(), smsLogMapper.selectById(first.getSmsLogId()).getReceiveStatus());
        assertEquals(SmsReceiveStatusEnum.INIT.getStatus(), smsLogMapper.selectById(second.getSmsLogId()).getReceiveStatus());

        smsLogService.updateSmsReceiveResult(second.getChannelCode(), second.getSmsLogId(), second.getApiSerialNo(), true,
                randomLocalDateTime(), randomString(), randomString());
        assertEquals(SmsReceiveStatusEnum.INIT.getStatus(), smsLogMapper.selectById(first.getSmsLogId()).getReceiveStatus());
        assertEquals(SmsReceiveStatusEnum.SUCCESS.getStatus(), smsLogMapper.selectById(second.getSmsLogId()).getReceiveStatus());
    }

    /**
     * 核对 updateSmsReceiveResult 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateSmsReceiveResult() {
        SmsLogDO dbSmsLog = randomSmsLogDO(
                o -> o.setReceiveStatus(SmsReceiveStatusEnum.INIT.getStatus()));
        dbSmsLog.setTenantId(11L);
        smsLogMapper.insert(dbSmsLog);
        Long id = dbSmsLog.getSmsLogId();
        String apiSerialNo = dbSmsLog.getApiSerialNo();
        Boolean success = randomBoolean();
        LocalDateTime receiveTime = randomLocalDateTime();
        String apiReceiveCode = randomString();
        String apiReceiveMsg = randomString();

        smsLogService.updateSmsReceiveResult("unmatched", id, apiSerialNo, success, receiveTime,
                apiReceiveCode, apiReceiveMsg);
        assertEquals(SmsReceiveStatusEnum.INIT.getStatus(), smsLogMapper.selectById(id).getReceiveStatus());
        smsLogService.updateSmsReceiveResult(dbSmsLog.getChannelCode(), id, apiSerialNo, success, receiveTime,
                apiReceiveCode, apiReceiveMsg);
        dbSmsLog = smsLogMapper.selectById(id);
        assertEquals(success ? SmsReceiveStatusEnum.SUCCESS.getStatus()
                : SmsReceiveStatusEnum.FAILURE.getStatus(), dbSmsLog.getReceiveStatus());
        assertEquals(receiveTime, dbSmsLog.getReceiveTime());
        assertEquals(apiReceiveCode, dbSmsLog.getApiReceiveCode());
        assertEquals(apiReceiveMsg, dbSmsLog.getApiReceiveMsg());
    }

    // ========== 随机对象 ==========

    /**
     * 为测试构造短信日志数据对象。
     *
     * @param consumers 消费者集合
     * @return 短信日志持久化对象
     * @since 1.0.0
     */
    @SafeVarargs
    private static SmsLogDO randomSmsLogDO(Consumer<SmsLogDO>... consumers) {
        Consumer<SmsLogDO> consumer = (o) -> {
            o.setTemplateParams(randomTemplateParams());
            o.setTemplateType(randomEle(SmsTemplateTypeEnum.values()).getType()); // 保证 templateType 的范围
            o.setUserType(randomEle(UserTypeEnum.values()).getValue()); // 保证 userType 的范围
            o.setSendStatus(randomEle(SmsSendStatusEnum.values()).getStatus()); // 保证 sendStatus 的范围
            o.setReceiveStatus(randomEle(SmsReceiveStatusEnum.values()).getStatus()); // 保证 receiveStatus 的范围
        };
        return randomPojo(SmsLogDO.class, ArrayUtils.append(consumer, consumers));
    }

    /**
     * 为测试构造模板参数。
     *
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private static Map<String, Object> randomTemplateParams() {
        return MapUtil.<String, Object>builder().put(randomString(), randomString())
                .put(randomString(), randomString()).build();
    }
}
