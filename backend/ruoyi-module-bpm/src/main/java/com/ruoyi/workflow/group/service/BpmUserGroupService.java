package com.ruoyi.workflow.group.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.workflow.group.model.vo.BpmUserGroupPageReqVO;
import com.ruoyi.workflow.group.model.vo.BpmUserGroupSaveReqVO;
import com.ruoyi.workflow.group.model.entity.BpmUserGroupDO;
import jakarta.validation.Valid;

import java.util.Collection;
import java.util.List;

/**
 * 用户组服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmUserGroupService {

    /**
     * 创建用户组。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createUserGroup(@Valid BpmUserGroupSaveReqVO createReqVO);

    /**
     * 更新用户组。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateUserGroup(@Valid BpmUserGroupSaveReqVO updateReqVO);

    /**
     * 删除用户组。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteUserGroup(Long id);

    /**
     * 获取用户组。
     *
     * @param id 编号
     * @return 用户组
     * @since 1.0.0
     */
    BpmUserGroupDO getUserGroup(Long id);

    /**
     * 获取用户组列表。
     *
     * @param ids 编号
     * @return 用户组列表
     * @since 1.0.0
     */
    List<BpmUserGroupDO> getUserGroupList(Collection<Long> ids);

    /**
     * 获取指定状态的用户组列表。
     *
     * @param status 状态
     * @return 用户组列表
     * @since 1.0.0
     */
    List<BpmUserGroupDO> getUserGroupListByStatus(Integer status);

    /**
     * 获取用户组分页。
     *
     * @param pageReqVO 分页查询
     * @return 用户组分页
     * @since 1.0.0
     */
    PageResult<BpmUserGroupDO> getUserGroupPage(BpmUserGroupPageReqVO pageReqVO);

    /**
     * 校验用户组们是否有效。如下情况，视为无效：
     * <p>
     * 1. 用户组编号不存在
     * 2. 用户组被禁用
     *
     * @param ids 用户组编号数组
     * @since 1.0.0
     */
    void validUserGroups(Collection<Long> ids);

}
