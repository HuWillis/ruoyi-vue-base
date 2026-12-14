package com.ruoyi.system.mail.service;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.framework.test.core.util.RandomUtils;
import com.ruoyi.system.mail.model.entity.MailAccountDO;
import com.ruoyi.system.mail.model.entity.MailTemplateDO;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.mail.messaging.message.MailSendMessage;
import com.ruoyi.system.mail.messaging.producer.MailProducer;
import com.ruoyi.system.user.service.AdminUserService;
import org.assertj.core.util.Lists;
import org.dromara.hutool.extra.mail.MailAccount;
import org.dromara.hutool.extra.mail.MailUtil;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import java.io.File;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 验证 MailSendServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class MailSendServiceImplTest extends BaseMockitoUnitTest {

    /**
     * 邮件发送服务。
     *
     * @since 1.0.0
     */
    @InjectMocks
    private MailSendServiceImpl mailSendService;

    /**
     * 模拟后台用户服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private AdminUserService adminUserService;
    /**
     * 模拟邮箱账号服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private MailAccountService mailAccountService;
    /**
     * 模拟邮件模版服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private MailTemplateService mailTemplateService;
    /**
     * 模拟邮件日志服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @Mock
    private MailLogService mailLogService;
    /**
     * 邮件生产者。
     *
     * @since 1.0.0
     */
    @Mock
    private MailProducer mailProducer;

    /**
     * 用于快速测试你的邮箱账号是否正常。
     *
     * @since 1.0.0
     */
    @Test
    @Disabled
    public void testDemo() {
        MailAccount mailAccount = new MailAccount()
                .setFrom("ydym_test@163.com") // 邮箱地址
                .setHost("smtp.163.com").setPort(465).setSslEnable(true) // SMTP 服务器
                .setAuth(true).setUser("ydym_test@163.com").setPass("WBZTEINMIFVRYSOE".toCharArray()); // 登录账号密码
        String messageId = MailUtil.send(mailAccount, "7685413@qq.com", "主题", "内容", false);
        System.out.println("发送结果：" + messageId);
    }

    /**
     * 验证 sendSingleMail 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendSingleMail_success() {
        Long userId = randomLongId();
        String templateCode = RandomUtils.randomString();
        Map<String, Object> templateParams = MapUtil.<String, Object>builder().put("code", "1234")
                .put("op", "login").build();
        Collection<String> toMails = Lists.newArrayList("admin@test.com");
        Collection<String> ccMails = Lists.newArrayList("cc@test.com");
        Collection<String> bccMails = Lists.newArrayList("bcc@test.com");

        // mock adminUserService 的方法
        AdminUserDO user = randomPojo(AdminUserDO.class, o -> o.setEmail("admin@example.com"));
        when(adminUserService.getUser(eq(userId))).thenReturn(user);

        // mock MailTemplateService 的方法
        MailTemplateDO template = randomPojo(MailTemplateDO.class, o -> {
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setTitle("{op} 验证码");
            o.setContent("验证码为{code}, 操作为{op}");
            o.setParams(Lists.newArrayList("code", "op"));
        });
        when(mailTemplateService.getMailTemplateByCodeFromCache(eq(templateCode))).thenReturn(template);
        String content = RandomUtils.randomString();
        when(mailTemplateService.formatMailTemplateContent(eq(template.getContent()), eq(templateParams)))
                .thenReturn(content);
        // mock MailAccountService 的方法
        MailAccountDO account = randomPojo(MailAccountDO.class);
        when(mailAccountService.getMailAccountFromCache(eq(template.getAccountId()))).thenReturn(account);
        // mock MailLogService 的方法
        Long mailLogId = randomLongId();
        when(mailLogService.createMailLog(eq(userId), eq(UserTypeEnum.ADMIN.getValue()),
                argThat(toMailSet -> toMailSet.contains(user.getEmail()) && toMailSet.contains("admin@test.com")),
                argThat(ccMailSet -> ccMailSet.contains("cc@test.com")),
                argThat(bccMailSet -> bccMailSet.contains("bcc@test.com")),
                eq(account), eq(template), eq(content), eq(templateParams), eq(true))).thenReturn(mailLogId);

        Long resultMailLogId = mailSendService.sendSingleMail(toMails, ccMails, bccMails, userId,
                UserTypeEnum.ADMIN.getValue(), templateCode, templateParams, (File[]) null);
        assertEquals(mailLogId, resultMailLogId);
        verify(mailProducer).sendMailSendMessage(eq(mailLogId),
                argThat(toMailSet -> toMailSet.contains(user.getEmail()) && toMailSet.contains("admin@test.com")),
                argThat(ccMailSet -> ccMailSet.contains("cc@test.com")),
                argThat(bccMailSet -> bccMailSet.contains("bcc@test.com")),
                eq(account.getMailAccountId()), eq(template.getNickname()), eq("login 验证码"), eq(content), isNull());
    }

    /**
     * 发送成功，当邮件模板开启时。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendSingleMail_successWhenMailTemplateEnable() {
        String mail = randomEmail();
        Long userId = randomLongId();
        Integer userType = randomEle(UserTypeEnum.values()).getValue();
        String templateCode = RandomUtils.randomString();
        Map<String, Object> templateParams = MapUtil.<String, Object>builder().put("code", "1234")
                .put("op", "login").build();
        Collection<String> toMails = Lists.newArrayList(mail);

        // mock MailTemplateService 的方法
        MailTemplateDO template = randomPojo(MailTemplateDO.class, o -> {
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setTitle("验证码通知");
            o.setContent("验证码为{code}, 操作为{op}");
            o.setParams(Lists.newArrayList("code", "op"));
        });
        when(mailTemplateService.getMailTemplateByCodeFromCache(eq(templateCode))).thenReturn(template);
        String content = RandomUtils.randomString();
        when(mailTemplateService.formatMailTemplateContent(eq(template.getContent()), eq(templateParams)))
                .thenReturn(content);
        // mock MailAccountService 的方法
        MailAccountDO account = randomPojo(MailAccountDO.class);
        when(mailAccountService.getMailAccountFromCache(eq(template.getAccountId()))).thenReturn(account);
        // mock MailLogService 的方法
        Long mailLogId = randomLongId();
        when(mailLogService.createMailLog(eq(userId), eq(userType),
                argThat(toMailSet -> toMailSet.contains(mail)),
                argThat(Collection::isEmpty),
                argThat(Collection::isEmpty),
                eq(account), eq(template), eq(content), eq(templateParams), eq(true))).thenReturn(mailLogId);

        Long resultMailLogId = mailSendService.sendSingleMail(toMails, null, null, userId, userType, templateCode, templateParams, (java.io.File[]) null);
        assertEquals(mailLogId, resultMailLogId);
        verify(mailProducer).sendMailSendMessage(eq(mailLogId),
                argThat(toMailSet -> toMailSet.contains(mail)),
                argThat(Collection::isEmpty),
                argThat(Collection::isEmpty),
                eq(account.getMailAccountId()), eq(template.getNickname()), eq("验证码通知"), eq(content), isNull());
    }

    /**
     * 发送成功，标题按纯文本处理：替换参数、按原有替换链反转义 HTML 实体，不按 HTML 正文解析。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendSingleMail_plainTextTitle() {
        String templateCode = RandomUtils.randomString();
        Map<String, Object> templateParams = MapUtil.<String, Object>builder().put("shop", "芋道 <商城>").build();
        Collection<String> toMails = Lists.newArrayList("admin@test.com");

        // mock MailTemplateService 的方法
        MailTemplateDO template = randomPojo(MailTemplateDO.class, o -> {
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setTitle("【{shop}】研发 & 运维 &amp; 测试 <待发货>&nbsp;&amp;lt;急&amp;gt; &amp;amp;");
            o.setContent("<p>{shop}</p>");
            o.setParams(Lists.newArrayList("shop"));
        });
        when(mailTemplateService.getMailTemplateByCodeFromCache(eq(templateCode))).thenReturn(template);
        String content = RandomUtils.randomString();
        when(mailTemplateService.formatMailTemplateContent(eq(template.getContent()), eq(templateParams)))
                .thenReturn(content);
        // mock MailAccountService 的方法
        MailAccountDO account = randomPojo(MailAccountDO.class);
        when(mailAccountService.getMailAccountFromCache(eq(template.getAccountId()))).thenReturn(account);
        // mock MailLogService 的方法
        Long mailLogId = randomLongId();
        when(mailLogService.createMailLog(isNull(), isNull(), any(), any(), any(),
                eq(account), eq(template), eq(content), eq(templateParams), eq(true))).thenReturn(mailLogId);

        mailSendService.sendSingleMail(toMails, null, null, null, null, templateCode, templateParams, (File[]) null);
        // 断言：MQ 消息中的标题完整保留 &、尖括号，参数被替换；
        // 实体按原有替换链反转义：&amp;lt; 还原为 <，&nbsp; 为 ASCII 空格，&amp;amp; 只还原一次为 &amp;
        String expectedTitle = "【芋道 <商城>】研发 & 运维 & 测试 <待发货> <急> &amp;";
        ArgumentCaptor<String> titleCaptor = ArgumentCaptor.forClass(String.class);
        verify(mailProducer).sendMailSendMessage(eq(mailLogId), any(), any(), any(),
                eq(account.getMailAccountId()), eq(template.getNickname()), titleCaptor.capture(), eq(content), isNull());
        assertEquals(expectedTitle, titleCaptor.getValue());
        // 断言：标题没有走 HTML 正文格式化
        verify(mailTemplateService, never()).formatMailTemplateContent(eq(template.getTitle()), any());

        // 继续执行 MQ 消费，断言最终传给 MailUtil.send 的标题一致
        try (MockedStatic<MailUtil> mailUtilMock = mockStatic(MailUtil.class)) {
            MailSendMessage message = randomPojo(MailSendMessage.class, o -> o.setLogId(mailLogId)
                    .setAccountId(template.getAccountId()).setNickname(template.getNickname())
                    .setTitle(titleCaptor.getValue()).setContent(content));
            String messageId = randomString();
            mailUtilMock.when(() -> MailUtil.send(any(MailAccount.class), eq(message.getToMails()),
                    eq(message.getCcMails()), eq(message.getBccMails()), eq(expectedTitle), eq(content),
                    eq(true), eq(message.getAttachments()))).thenReturn(messageId);

            mailSendService.doSendMail(message);
            verify(mailLogService).updateMailSendResult(eq(mailLogId), eq(messageId), isNull());
        }
    }

    /**
     * 发送成功，当邮件模板关闭时。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendSingleMail_successWhenMailTemplateDisable() {
        String mail = randomEmail();
        Long userId = randomLongId();
        Integer userType = randomEle(UserTypeEnum.values()).getValue();
        String templateCode = RandomUtils.randomString();
        Map<String, Object> templateParams = MapUtil.<String, Object>builder().put("code", "1234")
                .put("op", "login").build();
        Collection<String> toMails = Lists.newArrayList(mail);

        // mock MailTemplateService 的方法
        MailTemplateDO template = randomPojo(MailTemplateDO.class, o -> {
            o.setStatus(CommonStatusEnum.DISABLE.getStatus());
            o.setContent("验证码为{code}, 操作为{op}");
            o.setParams(Lists.newArrayList("code", "op"));
        });
        when(mailTemplateService.getMailTemplateByCodeFromCache(eq(templateCode))).thenReturn(template);
        String content = RandomUtils.randomString();
        when(mailTemplateService.formatMailTemplateContent(eq(template.getContent()), eq(templateParams)))
                .thenReturn(content);
        // mock MailAccountService 的方法
        MailAccountDO account = randomPojo(MailAccountDO.class);
        when(mailAccountService.getMailAccountFromCache(eq(template.getAccountId()))).thenReturn(account);
        // mock MailLogService 的方法
        Long mailLogId = randomLongId();
        when(mailLogService.createMailLog(eq(userId), eq(userType),
                argThat(toMailSet -> toMailSet.contains(mail)),
                argThat(Collection::isEmpty),
                argThat(Collection::isEmpty),
                eq(account), eq(template), eq(content), eq(templateParams), eq(false))).thenReturn(mailLogId);

        Long resultMailLogId = mailSendService.sendSingleMail(toMails, null, null, userId, userType, templateCode, templateParams, (java.io.File[]) null);
        assertEquals(mailLogId, resultMailLogId);
        verify(mailProducer, times(0)).sendMailSendMessage(anyLong(), any(), any(), any(),
                anyLong(), anyString(), anyString(), anyString(), any());
    }

    /**
     * 验证 randomString 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateMailTemplateValid_notExists() {
        String templateCode = RandomUtils.randomString();

        assertServiceException(() -> mailSendService.validateMailTemplate(templateCode),
                MAIL_TEMPLATE_NOT_EXISTS);
    }

    /**
     * 验证 validateTemplateParams 在 paramMiss 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateTemplateParams_paramMiss() {
        MailTemplateDO template = randomPojo(MailTemplateDO.class,
                o -> o.setParams(Lists.newArrayList("code")));
        Map<String, Object> templateParams = new HashMap<>();

        assertServiceException(() -> mailSendService.validateTemplateParams(template, templateParams),
                MAIL_SEND_TEMPLATE_PARAM_MISS, "code");
    }

    /**
     * 验证 sendSingleMail 在 noValidEmail 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testSendSingleMail_noValidEmail() {
        Long userId = randomLongId();
        String templateCode = RandomUtils.randomString();
        Map<String, Object> templateParams = MapUtil.<String, Object>builder().put("code", "1234")
                .put("op", "login").build();
        Collection<String> toMails = Lists.newArrayList("invalid-email"); // 非法邮箱

        // mock MailTemplateService 的方法
        MailTemplateDO template = randomPojo(MailTemplateDO.class, o -> {
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setContent("验证码为{code}, 操作为{op}");
            o.setParams(Lists.newArrayList("code", "op"));
        });
        when(mailTemplateService.getMailTemplateByCodeFromCache(eq(templateCode))).thenReturn(template);

        // mock MailAccountService 的方法
        MailAccountDO account = randomPojo(MailAccountDO.class);
        when(mailAccountService.getMailAccountFromCache(eq(template.getAccountId()))).thenReturn(account);

        assertServiceException(() -> mailSendService.sendSingleMail(toMails, null, null, userId,
                UserTypeEnum.ADMIN.getValue(), templateCode, templateParams, (java.io.File[]) null),
                MAIL_SEND_MAIL_NOT_EXISTS);
    }

    /**
     * 验证 doSendMail 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDoSendMail_success() {
        try (final MockedStatic<MailUtil> mailUtilMock = mockStatic(MailUtil.class)) {
            MailSendMessage message = randomPojo(MailSendMessage.class, o -> o.setNickname("芋艿"));
            // mock 方法（获得邮箱账号）
            MailAccountDO account = randomPojo(MailAccountDO.class, o -> o.setMail("7685@qq.com").setTimeout(10000));
            when(mailAccountService.getMailAccountFromCache(eq(message.getAccountId())))
                    .thenReturn(account);

            // mock 方法（发送邮件）
            String messageId = randomString();
            mailUtilMock.when(() -> MailUtil.send(
                    argThat(mailAccount -> {
                        assertEquals("芋艿 <7685@qq.com>", mailAccount.getFrom());
                        assertTrue(mailAccount.isAuth());
                        assertEquals(account.getUsername(), mailAccount.getUser());
                        assertArrayEquals(account.getPassword().toCharArray(), mailAccount.getPass());
                        assertEquals(account.getHost(), mailAccount.getHost());
                        assertEquals(account.getPort(), mailAccount.getPort());
                        assertEquals(account.getSslEnable(), mailAccount.isSslEnable());
                        assertEquals("10000", mailAccount.getSmtpProps().getProperty("mail.smtp.timeout"));
                        return true;
                    }), eq(message.getToMails()), eq(message.getCcMails()), eq(message.getBccMails()),
                    eq(message.getTitle()), eq(message.getContent()), eq(true), eq(message.getAttachments())))
                    .thenReturn(messageId);

            mailSendService.doSendMail(message);
            verify(mailLogService).updateMailSendResult(eq(message.getLogId()), eq(messageId), isNull());
        }
    }

    /**
     * 验证 doSendMail 在 exception 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDoSendMail_exception() {
        try (MockedStatic<MailUtil> mailUtilMock = mockStatic(MailUtil.class)) {
            MailSendMessage message = randomPojo(MailSendMessage.class, o -> o.setNickname("芋艿"));
            // mock 方法（获得邮箱账号）
            MailAccountDO account = randomPojo(MailAccountDO.class, o -> o.setMail("7685@qq.com").setTimeout(0));
            when(mailAccountService.getMailAccountFromCache(eq(message.getAccountId())))
                    .thenReturn(account);

            // mock 方法（发送邮件）
            Exception e = new NullPointerException("啦啦啦");
            mailUtilMock.when(() -> MailUtil.send(argThat(mailAccount -> {
                        assertEquals("芋艿 <7685@qq.com>", mailAccount.getFrom());
                        assertTrue(mailAccount.isAuth());
                        assertEquals(account.getUsername(), mailAccount.getUser());
                        assertArrayEquals(account.getPassword().toCharArray(), mailAccount.getPass());
                        assertEquals(account.getHost(), mailAccount.getHost());
                        assertEquals(account.getPort(), mailAccount.getPort());
                        assertEquals(account.getSslEnable(), mailAccount.isSslEnable());
                        // 读取超时为 0 时不限制，不写入 SMTP 属性
                        assertNull(mailAccount.getSmtpProps().getProperty("mail.smtp.timeout"));
                        return true;
                    }), eq(message.getToMails()), eq(message.getCcMails()), eq(message.getBccMails()),
                    eq(message.getTitle()), eq(message.getContent()), eq(true), same(message.getAttachments()))).thenThrow(e);

            mailSendService.doSendMail(message);
            verify(mailLogService).updateMailSendResult(eq(message.getLogId()), isNull(), same(e));
        }
    }

    /**
     * 验证 doSendMail 在 readTimeout 场景下的成立条件。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testDoSendMail_readTimeout() throws Exception {
        // 准备参数：本地 SMTP 服务端只接受连接、不发送问候语，读取超时 500 毫秒
        ExecutorService executor = Executors.newFixedThreadPool(2, DAEMON_THREAD_FACTORY);
        ServerSocket server = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
        Future<Socket> accepted = executor.submit(server::accept);
        try {
            MailSendMessage message = mockLocalMailAccount(server.getLocalPort(), 500);

            // 调用：经真实 MailUtil 连接本地服务端
            long start = System.nanoTime();
            executor.submit(() -> mailSendService.doSendMail(message)).get(5, TimeUnit.SECONDS);
            long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            // 断言：等待问候语读取超时，失败结果写入发送日志
            ArgumentCaptor<Exception> exceptionCaptor = ArgumentCaptor.forClass(Exception.class);
            verify(mailLogService).updateMailSendResult(eq(message.getLogId()), isNull(), exceptionCaptor.capture());
            assertTrue(ExceptionUtil.getThrowableList(exceptionCaptor.getValue()).stream()
                    .anyMatch(SocketTimeoutException.class::isInstance));
            assertTrue(elapsedMillis >= 400 && elapsedMillis < 5000, "实际耗时：" + elapsedMillis + " 毫秒");
        } finally {
            closeLocalSmtpServer(server, accepted);
            executor.shutdownNow();
        }
    }

    /**
     * 验证 doSendMail 在 noReadTimeout 场景下的否定判断。
     *
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testDoSendMail_noReadTimeout() throws Exception {
        // 准备参数：本地 SMTP 服务端只接受连接、不发送问候语，读取超时 0 表示不限制
        ExecutorService executor = Executors.newFixedThreadPool(2, DAEMON_THREAD_FACTORY);
        ServerSocket server = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"));
        Future<Socket> accepted = executor.submit(server::accept);
        try {
            MailSendMessage message = mockLocalMailAccount(server.getLocalPort(), 0);

            // 调用：经真实 MailUtil 连接本地服务端
            Future<?> sending = executor.submit(() -> mailSendService.doSendMail(message));
            // 断言：超过正值用例的读取超时后，仍在等待问候语
            Thread.sleep(1500);
            assertFalse(sending.isDone());
            verifyNoInteractions(mailLogService);

            // 调用：服务端主动断开连接，结束等待
            accepted.get(1, TimeUnit.SECONDS).close();
            sending.get(5, TimeUnit.SECONDS);
            // 断言：因连接断开而失败，不是读取超时
            ArgumentCaptor<Exception> exceptionCaptor = ArgumentCaptor.forClass(Exception.class);
            verify(mailLogService).updateMailSendResult(eq(message.getLogId()), isNull(), exceptionCaptor.capture());
            assertFalse(ExceptionUtil.getThrowableList(exceptionCaptor.getValue()).stream()
                    .anyMatch(SocketTimeoutException.class::isInstance));
        } finally {
            closeLocalSmtpServer(server, accepted);
            executor.shutdownNow();
        }
    }

    /**
     * 守护线程工厂，避免发送线程意外阻塞时拖住测试进程退出。
     *
     * @since 1.0.0
     */
    private static final ThreadFactory DAEMON_THREAD_FACTORY = runnable -> {
        Thread thread = new Thread(runnable);
        thread.setDaemon(true);
        return thread;
    };

    /**
     * 模拟本地邮件账号。
     *
     * @param port SMTP 服务器端口
     * @param timeout 超时时间
     * @return 邮箱发送消息
     * @since 1.0.0
     */
    private MailSendMessage mockLocalMailAccount(int port, int timeout) {
        MailSendMessage message = randomPojo(MailSendMessage.class, o -> o.setNickname("芋艿")
                .setToMails(Lists.newArrayList("to@example.com")).setCcMails(Collections.emptyList())
                .setBccMails(Collections.emptyList()).setAttachments(new File[0]));
        MailAccountDO account = randomPojo(MailAccountDO.class, o -> o.setMail("from@example.com")
                .setHost("127.0.0.1").setPort(port).setSslEnable(false).setStarttlsEnable(false)
                .setTimeout(timeout));
        when(mailAccountService.getMailAccountFromCache(eq(message.getAccountId()))).thenReturn(account);
        return message;
    }

    /**
     * 关闭测试启动的本地邮件服务。
     *
     * @param server 服务端
     * @param accepted 是否接受
     * @throws Exception 测试执行或环境初始化失败时抛出
     * @since 1.0.0
     */
    private static void closeLocalSmtpServer(ServerSocket server, Future<Socket> accepted) throws Exception {
        // 先关闭已接受的连接，解除仍在等待的发送线程，再关闭监听端口
        if (accepted.isDone() && !accepted.isCancelled()) {
            try {
                accepted.get().close();
            } catch (ExecutionException ignored) {
                // 监听端口已关闭，没有接受到连接
            }
        }
        server.close();
    }

}
