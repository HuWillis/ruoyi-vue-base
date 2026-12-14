package com.ruoyi.system.notice.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.notice.model.vo.NoticePageReqVO;
import com.ruoyi.system.notice.model.vo.NoticeSaveReqVO;
import com.ruoyi.system.notice.model.entity.NoticeDO;
import com.ruoyi.system.notice.mapper.NoticeMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;

import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomLongId;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.NOTICE_NOT_FOUND;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证 NoticeServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(NoticeServiceImpl.class)
class NoticeServiceImplTest extends BaseDbUnitTest {

    /**
     * 公告服务。
     *
     * @since 1.0.0
     */
    @Resource
    private NoticeServiceImpl noticeService;

    /**
     * 公告数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private NoticeMapper noticeMapper;

    /**
     * 验证 getNoticePage 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetNoticePage_success() {
        // 插入前置数据
        NoticeDO dbNotice = randomPojo(NoticeDO.class, o -> {
            o.setTitle("尼古拉斯赵四来啦！");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
        });
        noticeMapper.insert(dbNotice);
        // 测试 title 不匹配
        noticeMapper.insert(cloneIgnoreId(dbNotice, o -> o.setTitle("尼古拉斯凯奇也来啦！")));
        // 测试 status 不匹配
        noticeMapper.insert(cloneIgnoreId(dbNotice, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        NoticePageReqVO reqVO = new NoticePageReqVO();
        reqVO.setTitle("尼古拉斯赵四来啦！");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());

        PageResult<NoticeDO> pageResult = noticeService.getNoticePage(reqVO);
        // 验证查询结果经过筛选
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbNotice, pageResult.getList().get(0));
    }

    /**
     * 验证 getNotice 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetNotice_success() {
        // 插入前置数据
        NoticeDO dbNotice = randomPojo(NoticeDO.class);
        noticeMapper.insert(dbNotice);

        NoticeDO notice = noticeService.getNotice(dbNotice.getNoticeId());

        // 验证插入与读取对象是否一致
        assertNotNull(notice);
        assertPojoEquals(dbNotice, notice);
    }

    /**
     * 验证 createNotice 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateNotice_success() {
        NoticeSaveReqVO reqVO = randomPojo(NoticeSaveReqVO.class)
                .setId(null); // 避免 id 被赋值

        Long noticeId = noticeService.createNotice(reqVO);
        // 校验插入属性是否正确
        assertNotNull(noticeId);
        NoticeDO notice = noticeMapper.selectById(noticeId);
        assertPojoEquals(reqVO, notice, "id");
    }

    /**
     * 验证 updateNotice 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateNotice_success() {
        // 插入前置数据
        NoticeDO dbNoticeDO = randomPojo(NoticeDO.class);
        noticeMapper.insert(dbNoticeDO);

        // 准备更新参数
        NoticeSaveReqVO reqVO = randomPojo(NoticeSaveReqVO.class, o -> o.setId(dbNoticeDO.getNoticeId()));

        noticeService.updateNotice(reqVO);
        // 检验是否更新成功
        NoticeDO notice = noticeMapper.selectById(reqVO.getId());
        assertPojoEquals(reqVO, notice);
    }

    /**
     * 验证 deleteNotice 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteNotice_success() {
        // 插入前置数据
        NoticeDO dbNotice = randomPojo(NoticeDO.class);
        noticeMapper.insert(dbNotice);

        noticeService.deleteNotice(dbNotice.getNoticeId());

        // 检查是否删除成功
        assertNull(noticeMapper.selectById(dbNotice.getNoticeId()));
    }

    /**
     * 验证 validateNoticeExists 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateNoticeExists_success() {
        // 插入前置数据
        NoticeDO dbNotice = randomPojo(NoticeDO.class);
        noticeMapper.insert(dbNotice);

        // 成功调用
        noticeService.validateNoticeExists(dbNotice.getNoticeId());
    }

    /**
     * 验证 validateNoticeExists 在 noExists 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testValidateNoticeExists_noExists() {
        assertServiceException(() ->
                noticeService.validateNoticeExists(randomLongId()), NOTICE_NOT_FOUND);
    }

}
