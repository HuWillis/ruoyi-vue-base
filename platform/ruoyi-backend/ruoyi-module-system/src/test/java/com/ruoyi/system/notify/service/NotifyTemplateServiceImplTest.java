package com.ruoyi.system.notify.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplatePageReqVO;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplateSaveReqVO;
import com.ruoyi.system.notify.model.entity.NotifyTemplateDO;
import com.ruoyi.system.notify.mapper.NotifyTemplateMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.*;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.NOTIFY_TEMPLATE_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link NotifyTemplateServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(NotifyTemplateServiceImpl.class)
public class NotifyTemplateServiceImplTest extends BaseDbUnitTest {

    /**
     * 站内信模板服务。
     *
     * @since 1.0.0
     */
    @Resource
    private NotifyTemplateServiceImpl notifyTemplateService;

    /**
     * 站内信模板数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private NotifyTemplateMapper notifyTemplateMapper;

    /**
     * 验证 createNotifyTemplate 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateNotifyTemplate_success() {
        NotifyTemplateSaveReqVO reqVO = randomPojo(NotifyTemplateSaveReqVO.class,
                o -> o.setStatus(randomCommonStatus()))
                .setId(null); // 防止 id 被赋值

        Long notifyTemplateId = notifyTemplateService.createNotifyTemplate(reqVO);
        assertNotNull(notifyTemplateId);
        NotifyTemplateDO notifyTemplate = notifyTemplateMapper.selectById(notifyTemplateId);
        assertPojoEquals(reqVO, notifyTemplate, "id");
    }

    /**
     * 验证 updateNotifyTemplate 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateNotifyTemplate_success() {
        NotifyTemplateDO dbNotifyTemplate = randomPojo(NotifyTemplateDO.class);
        notifyTemplateMapper.insert(dbNotifyTemplate);// @Sql: 先插入出一条存在的数据
        NotifyTemplateSaveReqVO reqVO = randomPojo(NotifyTemplateSaveReqVO.class, o -> {
            o.setId(dbNotifyTemplate.getNotifyTemplateId()); // 设置更新的 ID
            o.setStatus(randomCommonStatus());
        });

        notifyTemplateService.updateNotifyTemplate(reqVO);
        NotifyTemplateDO notifyTemplate = notifyTemplateMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, notifyTemplate);
    }

    /**
     * 验证 updateNotifyTemplate 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateNotifyTemplate_notExists() {
        NotifyTemplateSaveReqVO reqVO = randomPojo(NotifyTemplateSaveReqVO.class);

        assertServiceException(() -> notifyTemplateService.updateNotifyTemplate(reqVO), NOTIFY_TEMPLATE_NOT_EXISTS);
    }

    /**
     * 验证 deleteNotifyTemplate 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteNotifyTemplate_success() {
        NotifyTemplateDO dbNotifyTemplate = randomPojo(NotifyTemplateDO.class);
        notifyTemplateMapper.insert(dbNotifyTemplate);// @Sql: 先插入出一条存在的数据
        Long id = dbNotifyTemplate.getNotifyTemplateId();

        notifyTemplateService.deleteNotifyTemplate(id);
        assertNull(notifyTemplateMapper.selectById(id));
    }

    /**
     * 验证 deleteNotifyTemplate 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteNotifyTemplate_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> notifyTemplateService.deleteNotifyTemplate(id), NOTIFY_TEMPLATE_NOT_EXISTS);
    }

    /**
     * 逐项核对 getNotifyTemplatePage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetNotifyTemplatePage() {
        NotifyTemplateDO dbNotifyTemplate = randomPojo(NotifyTemplateDO.class, o -> { // 等会查询到
            o.setName("芋头");
            o.setCode("test_01");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setCreateTime(buildTime(2022, 2, 3));
        });
        notifyTemplateMapper.insert(dbNotifyTemplate);
        // 测试 name 不匹配
        notifyTemplateMapper.insert(cloneIgnoreId(dbNotifyTemplate, o -> o.setName("投")));
        // 测试 code 不匹配
        notifyTemplateMapper.insert(cloneIgnoreId(dbNotifyTemplate, o -> o.setCode("test_02")));
        // 测试 status 不匹配
        notifyTemplateMapper.insert(cloneIgnoreId(dbNotifyTemplate, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        // 测试 createTime 不匹配
        notifyTemplateMapper.insert(cloneIgnoreId(dbNotifyTemplate, o -> o.setCreateTime(buildTime(2022, 1, 5))));
        NotifyTemplatePageReqVO reqVO = new NotifyTemplatePageReqVO();
        reqVO.setName("芋");
        reqVO.setCode("est_01");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
        reqVO.setCreateTime(buildBetweenTime(2022, 2, 1, 2022, 2, 5));

        PageResult<NotifyTemplateDO> pageResult = notifyTemplateService.getNotifyTemplatePage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbNotifyTemplate, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 getNotifyTemplateListByStatus 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetNotifyTemplateListByStatus() {
        NotifyTemplateDO dbNotifyTemplate = randomPojo(NotifyTemplateDO.class,
                o -> o.setStatus(CommonStatusEnum.ENABLE.getStatus()));
        notifyTemplateMapper.insert(dbNotifyTemplate);
        notifyTemplateMapper.insert(cloneIgnoreId(dbNotifyTemplate,
                o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));

        List<NotifyTemplateDO> list = notifyTemplateService.getNotifyTemplateListByStatus(
                CommonStatusEnum.ENABLE.getStatus());
        assertEquals(1, list.size());
        assertPojoEquals(dbNotifyTemplate, list.get(0));
    }

    /**
     * 逐项核对 getNotifyTemplate 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetNotifyTemplate() {
        NotifyTemplateDO dbNotifyTemplate = randomPojo(NotifyTemplateDO.class);
        notifyTemplateMapper.insert(dbNotifyTemplate);
        Long id = dbNotifyTemplate.getNotifyTemplateId();

        NotifyTemplateDO notifyTemplate = notifyTemplateService.getNotifyTemplate(id);
        assertPojoEquals(dbNotifyTemplate, notifyTemplate);
    }

    /**
     * 逐项核对 getNotifyTemplateByCodeFromCache 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetNotifyTemplateByCodeFromCache() {
        NotifyTemplateDO dbNotifyTemplate = randomPojo(NotifyTemplateDO.class);
        notifyTemplateMapper.insert(dbNotifyTemplate);
        String code = dbNotifyTemplate.getCode();

        NotifyTemplateDO notifyTemplate = notifyTemplateService.getNotifyTemplateByCodeFromCache(code);
        assertPojoEquals(dbNotifyTemplate, notifyTemplate);
    }

    /**
     * 核对 formatNotifyTemplateContent 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testFormatNotifyTemplateContent() {
        Map<String, Object> params = new HashMap<>();
        params.put("name", "小红");
        params.put("what", "饭");

        assertEquals("小红，你好，饭吃了吗？",
                notifyTemplateService.formatNotifyTemplateContent("{name}，你好，{what}吃了吗？", params));
    }
}
