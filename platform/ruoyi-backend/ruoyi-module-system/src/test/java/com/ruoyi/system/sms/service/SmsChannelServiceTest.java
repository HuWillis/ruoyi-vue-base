package com.ruoyi.system.sms.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.sms.model.vo.channel.SmsChannelPageReqVO;
import com.ruoyi.system.sms.model.vo.channel.SmsChannelSaveReqVO;
import com.ruoyi.system.sms.model.entity.SmsChannelDO;
import com.ruoyi.system.sms.mapper.SmsChannelMapper;
import com.ruoyi.system.sms.gateway.client.SmsClient;
import com.ruoyi.system.sms.gateway.client.SmsClientFactory;
import com.ruoyi.system.sms.gateway.property.SmsChannelProperties;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.SMS_CHANNEL_HAS_CHILDREN;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.SMS_CHANNEL_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证 SmsChannelService 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(SmsChannelServiceImpl.class)
public class SmsChannelServiceTest extends BaseDbUnitTest {

    /**
     * 短信渠道服务。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsChannelServiceImpl smsChannelService;

    /**
     * 短信渠道数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsChannelMapper smsChannelMapper;

    /**
     * 模拟短信客户端的工厂接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private SmsClientFactory smsClientFactory;
    /**
     * 模拟短信模板服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private SmsTemplateService smsTemplateService;

    /**
     * 验证 createSmsChannel 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateSmsChannel_success() {
        SmsChannelSaveReqVO reqVO = randomPojo(SmsChannelSaveReqVO.class, o -> o.setStatus(randomCommonStatus()))
                .setId(null); // 防止 id 被赋值

        Long smsChannelId = smsChannelService.createSmsChannel(reqVO);
        assertNotNull(smsChannelId);
        SmsChannelDO smsChannel = smsChannelMapper.selectById(smsChannelId);
        assertPojoEquals(reqVO, smsChannel, "id");
    }

    /**
     * 验证 updateSmsChannel 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateSmsChannel_success() {
        SmsChannelDO dbSmsChannel = randomPojo(SmsChannelDO.class);
        smsChannelMapper.insert(dbSmsChannel);// @Sql: 先插入出一条存在的数据
        SmsChannelSaveReqVO reqVO = randomPojo(SmsChannelSaveReqVO.class, o -> {
            o.setId(dbSmsChannel.getSmsChannelId()); // 设置更新的 ID
            o.setStatus(randomCommonStatus());
            o.setCallbackUrl(randomString());
        });

        smsChannelService.updateSmsChannel(reqVO);
        SmsChannelDO smsChannel = smsChannelMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, smsChannel);
    }

    /**
     * 验证 updateSmsChannel 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateSmsChannel_notExists() {
        SmsChannelSaveReqVO reqVO = randomPojo(SmsChannelSaveReqVO.class);

        assertServiceException(() -> smsChannelService.updateSmsChannel(reqVO), SMS_CHANNEL_NOT_EXISTS);
    }

    /**
     * 验证 deleteSmsChannel 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteSmsChannel_success() {
        SmsChannelDO dbSmsChannel = randomPojo(SmsChannelDO.class);
        smsChannelMapper.insert(dbSmsChannel);// @Sql: 先插入出一条存在的数据
        Long id = dbSmsChannel.getSmsChannelId();

        smsChannelService.deleteSmsChannel(id);
        assertNull(smsChannelMapper.selectById(id));
    }

    /**
     * 验证 deleteSmsChannel 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteSmsChannel_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> smsChannelService.deleteSmsChannel(id), SMS_CHANNEL_NOT_EXISTS);
    }

    /**
     * 验证 deleteSmsChannel 在 hasChildren 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteSmsChannel_hasChildren() {
        SmsChannelDO dbSmsChannel = randomPojo(SmsChannelDO.class);
        smsChannelMapper.insert(dbSmsChannel);// @Sql: 先插入出一条存在的数据
        Long id = dbSmsChannel.getSmsChannelId();
        when(smsTemplateService.getSmsTemplateCountByChannelId(eq(id))).thenReturn(10L);

        assertServiceException(() -> smsChannelService.deleteSmsChannel(id), SMS_CHANNEL_HAS_CHILDREN);
    }

    /**
     * 逐项核对 getSmsChannel 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsChannel() {
        SmsChannelDO dbSmsChannel = randomPojo(SmsChannelDO.class);
        smsChannelMapper.insert(dbSmsChannel); // @Sql: 先插入出一条存在的数据
        Long id = dbSmsChannel.getSmsChannelId();

        assertPojoEquals(dbSmsChannel, smsChannelService.getSmsChannel(id));
    }

    /**
     * 逐项核对 getSmsChannelList 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsChannelList() {
        SmsChannelDO dbSmsChannel01 = randomPojo(SmsChannelDO.class);
        smsChannelMapper.insert(dbSmsChannel01);
        SmsChannelDO dbSmsChannel02 = randomPojo(SmsChannelDO.class);
        smsChannelMapper.insert(dbSmsChannel02);

        List<SmsChannelDO> list = smsChannelService.getSmsChannelList();
        assertEquals(2, list.size());
        assertPojoEquals(dbSmsChannel01, list.get(0));
        assertPojoEquals(dbSmsChannel02, list.get(1));
    }

    /**
     * 逐项核对 getSmsChannelPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsChannelPage() {
       SmsChannelDO dbSmsChannel = randomPojo(SmsChannelDO.class, o -> { // 等会查询到
           o.setSignature("芋道源码");
           o.setStatus(CommonStatusEnum.ENABLE.getStatus());
           o.setCreateTime(buildTime(2020, 12, 12));
       });
       smsChannelMapper.insert(dbSmsChannel);
       // 测试 signature 不匹配
       smsChannelMapper.insert(cloneIgnoreId(dbSmsChannel, o -> o.setSignature("源码")));
       // 测试 status 不匹配
       smsChannelMapper.insert(cloneIgnoreId(dbSmsChannel, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
       // 测试 createTime 不匹配
       smsChannelMapper.insert(cloneIgnoreId(dbSmsChannel, o -> o.setCreateTime(buildTime(2020, 11, 11))));
       SmsChannelPageReqVO reqVO = new SmsChannelPageReqVO();
       reqVO.setSignature("芋道");
       reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
       reqVO.setCreateTime(buildBetweenTime(2020, 12, 1, 2020, 12, 24));

       PageResult<SmsChannelDO> pageResult = smsChannelService.getSmsChannelPage(reqVO);
       assertEquals(1, pageResult.getTotal());
       assertEquals(1, pageResult.getList().size());
       assertPojoEquals(dbSmsChannel, pageResult.getList().get(0));
    }

    /**
     * 验证 getSmsClient 在 id 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsClient_id() {
        SmsChannelDO channel = randomPojo(SmsChannelDO.class);
        smsChannelMapper.insert(channel);
        Long id = channel.getSmsChannelId();
        SmsClient mockClient = mock(SmsClient.class);
        SmsChannelProperties properties = BeanUtils.toBean(channel, SmsChannelProperties.class);
        when(smsClientFactory.createOrUpdateSmsClient(eq(properties))).thenReturn(mockClient);

        SmsClient client = smsChannelService.getSmsClient(id);
        assertSame(client, mockClient);
    }

    /**
     * 验证 getSmsClient 在 code 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsClient_code() {
        String code = randomString();
        SmsClient mockClient = mock(SmsClient.class);
        when(smsClientFactory.getSmsClient(eq(code))).thenReturn(mockClient);

        SmsClient client = smsChannelService.getSmsClient(code);
        assertSame(client, mockClient);
    }

}
