package com.ruoyi.system.sms.service;

import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.collection.ArrayUtils;
import com.ruoyi.common.util.object.ObjectUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.sms.model.vo.template.SmsTemplatePageReqVO;
import com.ruoyi.system.sms.model.vo.template.SmsTemplateSaveReqVO;
import com.ruoyi.system.sms.model.entity.SmsChannelDO;
import com.ruoyi.system.sms.model.entity.SmsTemplateDO;
import com.ruoyi.system.sms.mapper.SmsTemplateMapper;
import com.ruoyi.system.sms.model.enums.SmsTemplateTypeEnum;
import com.ruoyi.system.sms.gateway.client.SmsClient;
import com.ruoyi.system.sms.gateway.client.dto.SmsTemplateRespDTO;
import com.ruoyi.system.sms.gateway.enums.SmsTemplateAuditStatusEnum;
import com.google.common.collect.Lists;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * 验证 SmsTemplateServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(SmsTemplateServiceImpl.class)
public class SmsTemplateServiceImplTest extends BaseDbUnitTest {

    /**
     * 短信模板服务。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsTemplateServiceImpl smsTemplateService;

    /**
     * 短信模板数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private SmsTemplateMapper smsTemplateMapper;

    /**
     * 模拟短信渠道服务接口的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private SmsChannelService smsChannelService;
    /**
     * 模拟短信客户端的调用结果。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private SmsClient smsClient;

    /**
     * 核对 formatSmsTemplateContent 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testFormatSmsTemplateContent() {
        String content = "正在进行登录操作{operation}，您的验证码是{code}";
        Map<String, Object> params = MapUtil.<String, Object>builder("operation", "登录")
                .put("code", "1234").build();

        String result = smsTemplateService.formatSmsTemplateContent(content, params);
        assertEquals("正在进行登录操作登录，您的验证码是1234", result);
    }

    /**
     * 核对 parseTemplateContentParams 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testParseTemplateContentParams() {
        String content = "正在进行登录操作{operation}，您的验证码是{code}";

        List<String> params = smsTemplateService.parseTemplateContentParams(content);
        assertEquals(Lists.newArrayList("operation", "code"), params);
    }

    /**
     * 验证 createSmsTemplate 正常输入时的处理结果。
     *
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testCreateSmsTemplate_success() throws Throwable {
        SmsTemplateSaveReqVO reqVO = randomPojo(SmsTemplateSaveReqVO.class, o -> {
            o.setContent("正在进行登录操作{operation}，您的验证码是{code}");
            o.setStatus(randomEle(CommonStatusEnum.values()).getStatus()); // 保证 status 的范围
            o.setType(randomEle(SmsTemplateTypeEnum.values()).getType()); // 保证 type 的 范围
        }).setId(null); // 防止 id 被赋值
        // mock Channel 的方法
        SmsChannelDO channelDO = randomPojo(SmsChannelDO.class, o -> {
            o.setSmsChannelId(reqVO.getChannelId());
            o.setStatus(CommonStatusEnum.ENABLE.getStatus()); // 保证 status 开启，创建必须处于这个状态
        });
        when(smsChannelService.getSmsChannel(eq(channelDO.getSmsChannelId()))).thenReturn(channelDO);
        // mock 获得 API 短信模板成功
        when(smsChannelService.getSmsClient(eq(reqVO.getChannelId()))).thenReturn(smsClient);
        when(smsClient.getSmsTemplate(eq(reqVO.getApiTemplateId()))).thenReturn(
                randomPojo(SmsTemplateRespDTO.class, o -> o.setAuditStatus(SmsTemplateAuditStatusEnum.SUCCESS.getStatus())));

        Long smsTemplateId = smsTemplateService.createSmsTemplate(reqVO);
        assertNotNull(smsTemplateId);
        SmsTemplateDO smsTemplate = smsTemplateMapper.selectById(smsTemplateId);
        assertPojoEquals(reqVO, smsTemplate, "id");
        assertEquals(Lists.newArrayList("operation", "code"), smsTemplate.getParams());
        assertEquals(channelDO.getCode(), smsTemplate.getChannelCode());
    }

    /**
     * 验证 updateSmsTemplate 正常输入时的处理结果。
     *
     * @throws Throwable 底层操作失败时抛出
     * @since 1.0.0
     */
    @Test
    public void testUpdateSmsTemplate_success() throws Throwable {
        SmsTemplateDO dbSmsTemplate = randomSmsTemplateDO();
        smsTemplateMapper.insert(dbSmsTemplate);// @Sql: 先插入出一条存在的数据
        SmsTemplateSaveReqVO reqVO = randomPojo(SmsTemplateSaveReqVO.class, o -> {
            o.setId(dbSmsTemplate.getSmsTemplateId()); // 设置更新的 ID
            o.setContent("正在进行登录操作{operation}，您的验证码是{code}");
            o.setStatus(randomEle(CommonStatusEnum.values()).getStatus()); // 保证 status 的范围
            o.setType(randomEle(SmsTemplateTypeEnum.values()).getType()); // 保证 type 的 范围
        });
        SmsChannelDO channelDO = randomPojo(SmsChannelDO.class, o -> {
            o.setSmsChannelId(reqVO.getChannelId());
            o.setStatus(CommonStatusEnum.ENABLE.getStatus()); // 保证 status 开启，创建必须处于这个状态
        });
        when(smsChannelService.getSmsChannel(eq(channelDO.getSmsChannelId()))).thenReturn(channelDO);
        // mock 获得 API 短信模板成功
        when(smsChannelService.getSmsClient(eq(reqVO.getChannelId()))).thenReturn(smsClient);
        when(smsClient.getSmsTemplate(eq(reqVO.getApiTemplateId()))).thenReturn(
                randomPojo(SmsTemplateRespDTO.class, o -> o.setAuditStatus(SmsTemplateAuditStatusEnum.SUCCESS.getStatus())));

        smsTemplateService.updateSmsTemplate(reqVO);
        SmsTemplateDO smsTemplate = smsTemplateMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, smsTemplate);
        assertEquals(Lists.newArrayList("operation", "code"), smsTemplate.getParams());
        assertEquals(channelDO.getCode(), smsTemplate.getChannelCode());
    }

    /**
     * 验证 updateSmsTemplate 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateSmsTemplate_notExists() {
        SmsTemplateSaveReqVO reqVO = randomPojo(SmsTemplateSaveReqVO.class);

        assertServiceException(() -> smsTemplateService.updateSmsTemplate(reqVO), SMS_TEMPLATE_NOT_EXISTS);
    }

    /**
     * 验证 deleteSmsTemplate 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteSmsTemplate_success() {
        SmsTemplateDO dbSmsTemplate = randomSmsTemplateDO();
        smsTemplateMapper.insert(dbSmsTemplate);// @Sql: 先插入出一条存在的数据
        Long id = dbSmsTemplate.getSmsTemplateId();

        smsTemplateService.deleteSmsTemplate(id);
        assertNull(smsTemplateMapper.selectById(id));
    }

    /**
     * 验证 deleteSmsTemplate 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteSmsTemplate_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> smsTemplateService.deleteSmsTemplate(id), SMS_TEMPLATE_NOT_EXISTS);
    }

    /**
     * 逐项核对 getSmsTemplate 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsTemplate() {
        SmsTemplateDO dbSmsTemplate = randomSmsTemplateDO();
        smsTemplateMapper.insert(dbSmsTemplate);// @Sql: 先插入出一条存在的数据
        Long id = dbSmsTemplate.getSmsTemplateId();

        SmsTemplateDO smsTemplate = smsTemplateService.getSmsTemplate(id);
        assertPojoEquals(dbSmsTemplate, smsTemplate);
    }

    /**
     * 逐项核对 getSmsTemplateByCodeFromCache 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsTemplateByCodeFromCache() {
        SmsTemplateDO dbSmsTemplate = randomSmsTemplateDO();
        smsTemplateMapper.insert(dbSmsTemplate);// @Sql: 先插入出一条存在的数据
        String code = dbSmsTemplate.getCode();

        SmsTemplateDO smsTemplate = smsTemplateService.getSmsTemplateByCodeFromCache(code);
        assertPojoEquals(dbSmsTemplate, smsTemplate);
    }

    /**
     * 逐项核对 getSmsTemplatePage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsTemplatePage() {
        SmsTemplateDO dbSmsTemplate = randomPojo(SmsTemplateDO.class, o -> { // 等会查询到
            o.setType(SmsTemplateTypeEnum.PROMOTION.getType());
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setCode("tudou");
            o.setContent("芋道源码");
            o.setApiTemplateId("yunai");
            o.setChannelId(1L);
            o.setCreateTime(buildTime(2021, 11, 11));
        });
        smsTemplateMapper.insert(dbSmsTemplate);
        // 测试 type 不匹配
        smsTemplateMapper.insert(ObjectUtils.cloneIgnoreId(dbSmsTemplate, o -> o.setType(SmsTemplateTypeEnum.VERIFICATION_CODE.getType())));
        // 测试 status 不匹配
        smsTemplateMapper.insert(ObjectUtils.cloneIgnoreId(dbSmsTemplate, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        // 测试 code 不匹配
        smsTemplateMapper.insert(ObjectUtils.cloneIgnoreId(dbSmsTemplate, o -> o.setCode("yuanma")));
        // 测试 content 不匹配
        smsTemplateMapper.insert(ObjectUtils.cloneIgnoreId(dbSmsTemplate, o -> o.setContent("源码")));
        // 测试 apiTemplateId 不匹配
        smsTemplateMapper.insert(ObjectUtils.cloneIgnoreId(dbSmsTemplate, o -> o.setApiTemplateId("nai")));
        // 测试 channelId 不匹配
        smsTemplateMapper.insert(ObjectUtils.cloneIgnoreId(dbSmsTemplate, o -> o.setChannelId(2L)));
        // 测试 createTime 不匹配
        smsTemplateMapper.insert(ObjectUtils.cloneIgnoreId(dbSmsTemplate, o -> o.setCreateTime(buildTime(2021, 12, 12))));
        SmsTemplatePageReqVO reqVO = new SmsTemplatePageReqVO();
        reqVO.setType(SmsTemplateTypeEnum.PROMOTION.getType());
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
        reqVO.setCode("tu");
        reqVO.setContent("芋道");
        reqVO.setApiTemplateId("yu");
        reqVO.setChannelId(1L);
        reqVO.setCreateTime(buildBetweenTime(2021, 11, 1, 2021, 12, 1));

        PageResult<SmsTemplateDO> pageResult = smsTemplateService.getSmsTemplatePage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbSmsTemplate, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getSmsTemplateListByStatus 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsTemplateListByStatus() {
        SmsTemplateDO dbSmsTemplate = randomSmsTemplateDO(o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        smsTemplateMapper.insert(dbSmsTemplate);
        smsTemplateMapper.insert(ObjectUtils.cloneIgnoreId(dbSmsTemplate,
                o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));

        List<SmsTemplateDO> list = smsTemplateService.getSmsTemplateListByStatus(
                CommonStatusEnum.ENABLE.getStatus());
        assertEquals(1, list.size());
        assertPojoEquals(dbSmsTemplate, list.get(0));
    }

    /**
     * 核对 getSmsTemplateCountByChannelId 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSmsTemplateCountByChannelId() {
        SmsTemplateDO dbSmsTemplate = randomPojo(SmsTemplateDO.class, o -> o.setChannelId(1L));
        smsTemplateMapper.insert(dbSmsTemplate);
        // 测试 channelId 不匹配
        smsTemplateMapper.insert(ObjectUtils.cloneIgnoreId(dbSmsTemplate, o -> o.setChannelId(2L)));
        Long channelId = 1L;

        Long count = smsTemplateService.getSmsTemplateCountByChannelId(channelId);
        assertEquals(1, count);
    }

    /**
     * 验证 validateSmsChannel 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateSmsChannel_success() {
        Long channelId = randomLongId();
        SmsChannelDO channelDO = randomPojo(SmsChannelDO.class, o -> {
            o.setSmsChannelId(channelId);
            o.setStatus(CommonStatusEnum.ENABLE.getStatus()); // 保证 status 开启，创建必须处于这个状态
        });
        when(smsChannelService.getSmsChannel(eq(channelId))).thenReturn(channelDO);

        SmsChannelDO returnChannelDO = smsTemplateService.validateSmsChannel(channelId);
        assertPojoEquals(returnChannelDO, channelDO);
    }

    /**
     * 验证 validateSmsChannel 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateSmsChannel_notExists() {
        Long channelId = randomLongId();

        assertServiceException(() -> smsTemplateService.validateSmsChannel(channelId),
                SMS_CHANNEL_NOT_EXISTS);
    }

    /**
     * 验证 validateSmsChannel 在 disable 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateSmsChannel_disable() {
        Long channelId = randomLongId();
        SmsChannelDO channelDO = randomPojo(SmsChannelDO.class, o -> {
            o.setSmsChannelId(channelId);
            o.setStatus(CommonStatusEnum.DISABLE.getStatus()); // 保证 status 禁用，触发失败
        });
        when(smsChannelService.getSmsChannel(eq(channelId))).thenReturn(channelDO);

        assertServiceException(() -> smsTemplateService.validateSmsChannel(channelId),
                SMS_CHANNEL_DISABLE);
    }

    /**
     * 验证 validateSmsTemplateCodeDuplicate 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataValueUnique_success() {
        // 调用，成功
        smsTemplateService.validateSmsTemplateCodeDuplicate(randomLongId(), randomString());
    }

    /**
     * 验证 validateSmsTemplateCodeDuplicate 在 valueDuplicateForCreate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateSmsTemplateCodeDuplicate_valueDuplicateForCreate() {
        String code = randomString();
        smsTemplateMapper.insert(randomSmsTemplateDO(o -> o.setCode(code)));

        assertServiceException(() -> smsTemplateService.validateSmsTemplateCodeDuplicate(null, code),
                SMS_TEMPLATE_CODE_DUPLICATE, code);
    }

    /**
     * 验证 insert 在 valueDuplicateForUpdate 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateDictDataValueUnique_valueDuplicateForUpdate() {
        Long id = randomLongId();
        String code = randomString();
        smsTemplateMapper.insert(randomSmsTemplateDO(o -> o.setCode(code)));

        assertServiceException(() -> smsTemplateService.validateSmsTemplateCodeDuplicate(id, code),
                SMS_TEMPLATE_CODE_DUPLICATE, code);
    }

    // ========== 随机对象 ==========

    /**
     * 为测试构造短信模板数据对象。
     *
     * @param consumers 消费者集合
     * @return 短信模板持久化对象
     * @since 1.0.0
     */
    @SafeVarargs
    private static SmsTemplateDO randomSmsTemplateDO(Consumer<SmsTemplateDO>... consumers) {
        Consumer<SmsTemplateDO> consumer = (o) -> {
            o.setStatus(randomEle(CommonStatusEnum.values()).getStatus()); // 保证 status 的范围
            o.setType(randomEle(SmsTemplateTypeEnum.values()).getType()); // 保证 type 的 范围
        };
        return randomPojo(SmsTemplateDO.class, ArrayUtils.append(consumer, consumers));
    }

}
