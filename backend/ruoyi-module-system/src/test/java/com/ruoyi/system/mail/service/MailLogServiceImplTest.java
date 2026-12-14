package com.ruoyi.system.mail.service;

import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.mail.model.vo.log.MailLogPageReqVO;
import com.ruoyi.system.mail.model.entity.MailAccountDO;
import com.ruoyi.system.mail.model.entity.MailLogDO;
import com.ruoyi.system.mail.model.entity.MailTemplateDO;
import com.ruoyi.system.mail.mapper.MailLogMapper;
import com.ruoyi.system.mail.model.enums.MailSendStatusEnum;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.Map;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link MailLogServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(MailLogServiceImpl.class)
public class MailLogServiceImplTest extends BaseDbUnitTest {

    /**
     * 邮件日志服务。
     *
     * @since 1.0.0
     */
    @Resource
    private MailLogServiceImpl mailLogService;

    /**
     * 邮件日志数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private MailLogMapper mailLogMapper;

    /**
     * 验证 createMailLog 的成立条件。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateMailLog() {
        Long userId = randomLongId();
        Integer userType = randomEle(UserTypeEnum.values()).getValue();
        Collection<String> toMails = Lists.newArrayList(randomEmail(), randomEmail());
        Collection<String> ccMails = Lists.newArrayList(randomEmail());
        Collection<String> bccMails = Lists.newArrayList(randomEmail());
        MailAccountDO account = randomPojo(MailAccountDO.class);
        MailTemplateDO template = randomPojo(MailTemplateDO.class);
        String templateContent = randomString();
        Map<String, Object> templateParams = randomTemplateParams();
        Boolean isSend = true;

        Long logId = mailLogService.createMailLog(userId, userType, toMails, ccMails, bccMails,
                account, template, templateContent, templateParams, isSend);
        MailLogDO log = mailLogMapper.selectById(logId);
        assertNotNull(log);
        assertEquals(MailSendStatusEnum.INIT.getStatus(), log.getSendStatus());
        assertEquals(userId, log.getUserId());
        assertEquals(userType, log.getUserType());
        assertEquals(toMails.size(), log.getToMails().size());
        assertTrue(log.getToMails().containsAll(toMails));
        assertEquals(ccMails.size(), log.getCcMails().size());
        assertTrue(log.getCcMails().containsAll(ccMails));
        assertEquals(bccMails.size(), log.getBccMails().size());
        assertTrue(log.getBccMails().containsAll(bccMails));
        assertEquals(account.getMailAccountId(), log.getAccountId());
        assertEquals(account.getMail(), log.getFromMail());
        assertEquals(template.getMailTemplateId(), log.getTemplateId());
        assertEquals(template.getCode(), log.getTemplateCode());
        assertEquals(template.getNickname(), log.getTemplateNickname());
        assertEquals(template.getTitle(), log.getTemplateTitle());
        assertEquals(templateContent, log.getTemplateContent());
        assertEquals(templateParams, log.getTemplateParams());
    }

    /**
     * 验证 updateMailSendResult 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateMailSendResult_success() {
        MailLogDO log = randomPojo(MailLogDO.class, o -> {
            o.setSendStatus(MailSendStatusEnum.INIT.getStatus());
            o.setSendTime(null).setSendMessageId(null).setSendException(null)
                    .setTemplateParams(randomTemplateParams());
        });
        mailLogMapper.insert(log);
        Long logId = log.getMailLogId();
        String messageId = randomString();

        mailLogService.updateMailSendResult(logId, messageId, null);
        MailLogDO dbLog = mailLogMapper.selectById(logId);
        assertEquals(MailSendStatusEnum.SUCCESS.getStatus(), dbLog.getSendStatus());
        assertNotNull(dbLog.getSendTime());
        assertEquals(messageId, dbLog.getSendMessageId());
        assertNull(dbLog.getSendException());
    }

    /**
     * 验证 updateMailSendResult 在 exception 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateMailSendResult_exception() {
        MailLogDO log = randomPojo(MailLogDO.class, o -> {
            o.setSendStatus(MailSendStatusEnum.INIT.getStatus());
            o.setSendTime(null).setSendMessageId(null).setSendException(null)
                    .setTemplateParams(randomTemplateParams());
        });
        mailLogMapper.insert(log);
        Long logId = log.getMailLogId();
        Exception exception = new NullPointerException("测试异常");

        mailLogService.updateMailSendResult(logId, null, exception);
        MailLogDO dbLog = mailLogMapper.selectById(logId);
        assertEquals(MailSendStatusEnum.FAILURE.getStatus(), dbLog.getSendStatus());
        assertNotNull(dbLog.getSendTime());
        assertNull(dbLog.getSendMessageId());
        assertEquals("NullPointerException: 测试异常", dbLog.getSendException());
    }

    /**
     * 逐项核对 getMailLog 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMailLog() {
        MailLogDO dbMailLog = randomPojo(MailLogDO.class, o -> o.setTemplateParams(randomTemplateParams()));
        mailLogMapper.insert(dbMailLog);
        Long id = dbMailLog.getMailLogId();

        MailLogDO mailLog = mailLogService.getMailLog(id);
        assertPojoEquals(dbMailLog, mailLog);
    }

    /**
     * 逐项核对 getMailLogPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMailLogPage() {
       MailLogDO dbMailLog = randomPojo(MailLogDO.class, o -> { // 等会查询到
           o.setUserId(1L);
           o.setUserType(UserTypeEnum.ADMIN.getValue());
           o.setToMails(Lists.newArrayList("768@qq.com"));
           o.setCcMails(Lists.newArrayList());
           o.setBccMails(Lists.newArrayList());
           o.setAccountId(10L);
           o.setTemplateId(100L);
           o.setSendStatus(MailSendStatusEnum.INIT.getStatus());
           o.setSendTime(buildTime(2023, 2, 10));
           o.setTemplateParams(randomTemplateParams());
       });
       mailLogMapper.insert(dbMailLog);
       // 测试 userId 不匹配
       mailLogMapper.insert(cloneIgnoreId(dbMailLog, o -> o.setUserId(2L)));
       // 测试 userType 不匹配
       mailLogMapper.insert(cloneIgnoreId(dbMailLog, o -> o.setUserType(UserTypeEnum.MEMBER.getValue())));
       // 测试 toMails 不匹配
       mailLogMapper.insert(cloneIgnoreId(dbMailLog, o -> o.setToMails(Lists.newArrayList("788@qq.com"))));
       // 测试 accountId 不匹配
       mailLogMapper.insert(cloneIgnoreId(dbMailLog, o -> o.setAccountId(11L)));
       // 测试 templateId 不匹配
       mailLogMapper.insert(cloneIgnoreId(dbMailLog, o -> o.setTemplateId(101L)));
       // 测试 sendStatus 不匹配
       mailLogMapper.insert(cloneIgnoreId(dbMailLog, o -> o.setSendStatus(MailSendStatusEnum.SUCCESS.getStatus())));
       // 测试 sendTime 不匹配
       mailLogMapper.insert(cloneIgnoreId(dbMailLog, o -> o.setSendTime(buildTime(2023, 3, 10))));
       MailLogPageReqVO reqVO = new MailLogPageReqVO();
       reqVO.setUserId(1L);
       reqVO.setUserType(UserTypeEnum.ADMIN.getValue());
       reqVO.setToMail("768@qq.com");
       reqVO.setAccountId(10L);
       reqVO.setTemplateId(100L);
       reqVO.setSendStatus(MailSendStatusEnum.INIT.getStatus());
       reqVO.setSendTime((buildBetweenTime(2023, 2, 1, 2023, 2, 15)));

       PageResult<MailLogDO> pageResult = mailLogService.getMailLogPage(reqVO);
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbMailLog, pageResult.getList().get(0));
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
