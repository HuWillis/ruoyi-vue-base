package com.ruoyi.workflow.group.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.framework.test.core.util.AssertUtils;
import com.ruoyi.framework.test.core.util.RandomUtils;
import com.ruoyi.workflow.group.model.vo.BpmUserGroupSaveReqVO;
import com.ruoyi.workflow.group.model.vo.BpmUserGroupPageReqVO;
import com.ruoyi.workflow.group.model.entity.BpmUserGroupDO;
import com.ruoyi.workflow.group.mapper.BpmUserGroupMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;

import java.time.LocalDateTime;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.USER_GROUP_NOT_EXISTS;

/**
 * {@link BpmUserGroupServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(BpmUserGroupServiceImpl.class)
public class BpmUserGroupServiceTest extends BaseDbUnitTest {

    /**
     * 用户组服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmUserGroupServiceImpl userGroupService;
    /**
     * 用户组数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmUserGroupMapper userGroupMapper;

    /**
     * 验证 createUserGroup 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateUserGroup_success() {
        BpmUserGroupSaveReqVO reqVO = RandomUtils.randomPojo(BpmUserGroupSaveReqVO.class);

        Long userGroupId = userGroupService.createUserGroup(reqVO);
        Assertions.assertNotNull(userGroupId);
        BpmUserGroupDO userGroup = userGroupMapper.selectById(userGroupId);
        Assertions.assertTrue(userGroupId > 9_007_199_254_740_991L);
        Assertions.assertNotEquals(reqVO.getId(), userGroupId);
        AssertUtils.assertPojoEquals(reqVO.setId(userGroupId), userGroup);
    }

    /**
     * 验证 updateUserGroup 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserGroup_success() {
        BpmUserGroupDO dbUserGroup = RandomUtils.randomPojo(BpmUserGroupDO.class);
        userGroupMapper.insert(dbUserGroup);// @Sql: 先插入出一条存在的数据
        BpmUserGroupSaveReqVO reqVO = RandomUtils.randomPojo(BpmUserGroupSaveReqVO.class, o -> {
            o.setId(dbUserGroup.getUserGroupId()); // 设置更新的 ID
        });

        userGroupService.updateUserGroup(reqVO);
        BpmUserGroupDO userGroup = userGroupMapper.selectById(reqVO.getId()); // 获取最新的
        AssertUtils.assertPojoEquals(reqVO, userGroup);
    }

    /**
     * 验证 updateUserGroup 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateUserGroup_notExists() {
        BpmUserGroupSaveReqVO reqVO = RandomUtils.randomPojo(BpmUserGroupSaveReqVO.class);

        AssertUtils.assertServiceException(() -> userGroupService.updateUserGroup(reqVO), USER_GROUP_NOT_EXISTS);
    }

    /**
     * 验证 deleteUserGroup 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteUserGroup_success() {
        BpmUserGroupDO dbUserGroup = RandomUtils.randomPojo(BpmUserGroupDO.class);
        userGroupMapper.insert(dbUserGroup);// @Sql: 先插入出一条存在的数据
        Long id = dbUserGroup.getUserGroupId();

        userGroupService.deleteUserGroup(id);
       Assertions.assertNull(userGroupMapper.selectById(id));
    }

    /**
     * 验证 deleteUserGroup 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteUserGroup_notExists() {
        Long id = RandomUtils.randomLongId();

        AssertUtils.assertServiceException(() -> userGroupService.deleteUserGroup(id), USER_GROUP_NOT_EXISTS);
    }

    /**
     * 逐项核对 getUserGroupPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetUserGroupPage() {
       BpmUserGroupDO dbUserGroup = RandomUtils.randomPojo(BpmUserGroupDO.class, o -> { // 等会查询到
           o.setName("芋道源码");
           o.setStatus(CommonStatusEnum.ENABLE.getStatus());
           o.setCreateTime(buildTime(2021, 11, 11));
       });
       userGroupMapper.insert(dbUserGroup);
       // 测试 name 不匹配
       userGroupMapper.insert(cloneIgnoreId(dbUserGroup, o -> o.setName("芋道")));
       // 测试 status 不匹配
       userGroupMapper.insert(cloneIgnoreId(dbUserGroup, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
       // 测试 createTime 不匹配
       userGroupMapper.insert(cloneIgnoreId(dbUserGroup, o -> o.setCreateTime(buildTime(2021, 12, 12))));
       BpmUserGroupPageReqVO reqVO = new BpmUserGroupPageReqVO();
       reqVO.setName("源码");
       reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
       reqVO.setCreateTime((new LocalDateTime[]{buildTime(2021, 11, 10),buildTime(2021, 11, 12)}));

       PageResult<BpmUserGroupDO> pageResult = userGroupService.getUserGroupPage(reqVO);
       Assertions.assertEquals(1, pageResult.getTotal());
       Assertions.assertEquals(1, pageResult.getList().size());
       AssertUtils.assertPojoEquals(dbUserGroup, pageResult.getList().get(0));
    }

}
