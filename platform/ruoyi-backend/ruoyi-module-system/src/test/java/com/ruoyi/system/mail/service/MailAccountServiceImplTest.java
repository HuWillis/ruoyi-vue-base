package com.ruoyi.system.mail.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.mail.model.vo.account.MailAccountPageReqVO;
import com.ruoyi.system.mail.model.vo.account.MailAccountSaveReqVO;
import com.ruoyi.system.mail.model.entity.MailAccountDO;
import com.ruoyi.system.mail.mapper.MailAccountMapper;
import jakarta.annotation.Resource;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.MAIL_ACCOUNT_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * {@link MailAccountServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(MailAccountServiceImpl.class)
public class MailAccountServiceImplTest extends BaseDbUnitTest {

    /**
     * 邮件账号服务。
     *
     * @since 1.0.0
     */
    @Resource
    private MailAccountServiceImpl mailAccountService;

    /**
     * 邮件账号数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private MailAccountMapper mailAccountMapper;

    /**
     * 模拟邮件模版服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private MailTemplateService mailTemplateService;

    /**
     * 验证 createMailAccount 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateMailAccount_success() {
        MailAccountSaveReqVO reqVO = randomPojo(MailAccountSaveReqVO.class, o -> o.setMail(randomEmail()))
                .setId(null); // 防止 id 被赋值

        Long mailAccountId = mailAccountService.createMailAccount(reqVO);
        assertNotNull(mailAccountId);
        MailAccountDO mailAccount = mailAccountMapper.selectById(mailAccountId);
        assertPojoEquals(reqVO, mailAccount, "id");
    }

    /**
     * 验证 updateMailAccount 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateMailAccount_success() {
        MailAccountDO dbMailAccount = randomPojo(MailAccountDO.class);
        mailAccountMapper.insert(dbMailAccount);// @Sql: 先插入出一条存在的数据
        MailAccountSaveReqVO reqVO = randomPojo(MailAccountSaveReqVO.class, o -> {
            o.setId(dbMailAccount.getMailAccountId()); // 设置更新的 ID
            o.setMail(randomEmail());
        });

        mailAccountService.updateMailAccount(reqVO);
        MailAccountDO mailAccount = mailAccountMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, mailAccount);
    }

    /**
     * 验证 updateMailAccount 超时后的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateMailAccount_timeout() {
        // 准备参数：新增读取超时为 10000 毫秒的账号
        MailAccountSaveReqVO reqVO = randomPojo(MailAccountSaveReqVO.class, o -> o.setMail(randomEmail())
                .setTimeout(10000)).setId(null);
        Long id = mailAccountService.createMailAccount(reqVO);
        assertEquals(10000, mailAccountService.getMailAccount(id).getTimeout());

        // 调用：改回 0，表示不限制
        mailAccountService.updateMailAccount(reqVO.setId(id).setTimeout(0));
        assertEquals(0, mailAccountService.getMailAccount(id).getTimeout());
    }

    /**
     * 验证 validateProperty 在 timeoutConstraints 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testMailAccountSaveReqVO_timeoutConstraints() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            MailAccountSaveReqVO reqVO = randomPojo(MailAccountSaveReqVO.class, o -> o.setMail(randomEmail()));

            // 断言：0 与 65535 为有效边界
            assertTrue(validator.validateProperty(reqVO.setTimeout(0), "timeout").isEmpty());
            assertTrue(validator.validateProperty(reqVO.setTimeout(65535), "timeout").isEmpty());
            // 断言：为空、小于 0、大于 65535 均不通过
            assertFalse(validator.validateProperty(reqVO.setTimeout(null), "timeout").isEmpty());
            assertFalse(validator.validateProperty(reqVO.setTimeout(-1), "timeout").isEmpty());
            assertFalse(validator.validateProperty(reqVO.setTimeout(65536), "timeout").isEmpty());
        }
    }

    /**
     * 验证 updateMailAccount 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateMailAccount_notExists() {
        MailAccountSaveReqVO reqVO = randomPojo(MailAccountSaveReqVO.class);

        assertServiceException(() -> mailAccountService.updateMailAccount(reqVO), MAIL_ACCOUNT_NOT_EXISTS);
    }

    /**
     * 验证 deleteMailAccount 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteMailAccount_success() {
        MailAccountDO dbMailAccount = randomPojo(MailAccountDO.class);
        mailAccountMapper.insert(dbMailAccount);// @Sql: 先插入出一条存在的数据
        Long id = dbMailAccount.getMailAccountId();
        // mock 方法（无关联模版）
        when(mailTemplateService.getMailTemplateCountByAccountId(eq(id))).thenReturn(0L);

        mailAccountService.deleteMailAccount(id);
        assertNull(mailAccountMapper.selectById(id));
    }

    /**
     * 逐项核对 getMailAccountFromCache 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMailAccountFromCache() {
        MailAccountDO dbMailAccount = randomPojo(MailAccountDO.class);
        mailAccountMapper.insert(dbMailAccount);// @Sql: 先插入出一条存在的数据
        Long id = dbMailAccount.getMailAccountId();

        MailAccountDO mailAccount = mailAccountService.getMailAccountFromCache(id);
        assertPojoEquals(dbMailAccount, mailAccount);
    }

    /**
     * 验证 deleteMailAccount 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteMailAccount_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> mailAccountService.deleteMailAccount(id), MAIL_ACCOUNT_NOT_EXISTS);
    }

    /**
     * 逐项核对 getMailAccountPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMailAccountPage() {
        MailAccountDO dbMailAccount = randomPojo(MailAccountDO.class, o -> { // 等会查询到
            o.setMail("768@qq.com");
            o.setUsername("yunai");
        });
        mailAccountMapper.insert(dbMailAccount);
        // 测试 mail 不匹配
        mailAccountMapper.insert(cloneIgnoreId(dbMailAccount, o -> o.setMail("788@qq.com")));
        // 测试 username 不匹配
        mailAccountMapper.insert(cloneIgnoreId(dbMailAccount, o -> o.setUsername("tudou")));
        MailAccountPageReqVO reqVO = new MailAccountPageReqVO();
        reqVO.setMail("768");
        reqVO.setUsername("yu");
        java.time.LocalDateTime created = mailAccountMapper.selectById(dbMailAccount.getMailAccountId()).getCreateTime();
        reqVO.setCreateTime(new java.time.LocalDateTime[]{created.plusSeconds(1), created.plusDays(1)});
        assertEquals(0, mailAccountService.getMailAccountPage(reqVO).getTotal());
        reqVO.setCreateTime(new java.time.LocalDateTime[]{created, created});

        PageResult<MailAccountDO> pageResult = mailAccountService.getMailAccountPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbMailAccount, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getMailAccount 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMailAccount() {
        MailAccountDO dbMailAccount = randomPojo(MailAccountDO.class);
        mailAccountMapper.insert(dbMailAccount);// @Sql: 先插入出一条存在的数据
        Long id = dbMailAccount.getMailAccountId();

        MailAccountDO mailAccount = mailAccountService.getMailAccount(id);
        assertPojoEquals(dbMailAccount, mailAccount);
    }

    /**
     * 逐项核对 getMailAccountList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetMailAccountList() {
        MailAccountDO dbMailAccount01 = randomPojo(MailAccountDO.class);
        mailAccountMapper.insert(dbMailAccount01);
        MailAccountDO dbMailAccount02 = randomPojo(MailAccountDO.class);
        mailAccountMapper.insert(dbMailAccount02);

        List<MailAccountDO> list = mailAccountService.getMailAccountList();
        assertEquals(2, list.size());
        assertPojoEquals(dbMailAccount01, list.get(0));
        assertPojoEquals(dbMailAccount02, list.get(1));
    }

}
