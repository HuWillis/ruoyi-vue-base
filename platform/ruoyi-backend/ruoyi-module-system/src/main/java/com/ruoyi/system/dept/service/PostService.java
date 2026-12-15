package com.ruoyi.system.dept.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.dept.model.vo.post.PostPageReqVO;
import com.ruoyi.system.dept.model.vo.post.PostSaveReqVO;
import com.ruoyi.system.dept.model.entity.PostDO;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * 岗位服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface PostService {

    /**
     * 创建岗位。
     *
     * @param createReqVO 岗位信息
     * @return 岗位编号
     * @since 1.0.0
     */
    Long createPost(PostSaveReqVO createReqVO);

    /**
     * 更新岗位。
     *
     * @param updateReqVO 岗位信息
     * @since 1.0.0
     */
    void updatePost(PostSaveReqVO updateReqVO);

    /**
     * 删除岗位信息。
     *
     * @param id 岗位编号
     * @since 1.0.0
     */
    void deletePost(Long id);

    /**
     * 批量删除岗位信息。
     *
     * @param ids 岗位编号数组
     * @since 1.0.0
     */
    void deletePostList(List<Long> ids);

    /**
     * 获取岗位列表。
     *
     * @param ids 岗位编号数组
     * @return 部门列表
     * @since 1.0.0
     */
    List<PostDO> getPostList(@Nullable Collection<Long> ids);

    /**
     * 获取符合条件的岗位列表。
     *
     * @param ids 岗位编号数组。如果为空，不进行筛选
     * @param statuses 状态数组。如果为空，不进行筛选
     * @return 部门列表
     * @since 1.0.0
     */
    List<PostDO> getPostList(@Nullable Collection<Long> ids,
                             @Nullable Collection<Integer> statuses);

    /**
     * 获取岗位分页列表。
     *
     * @param reqVO 分页条件
     * @return 部门分页列表
     * @since 1.0.0
     */
    PageResult<PostDO> getPostPage(PostPageReqVO reqVO);

    /**
     * 获取岗位信息。
     *
     * @param id 岗位编号
     * @return 岗位信息
     * @since 1.0.0
     */
    PostDO getPost(Long id);

    /**
     * 校验岗位们是否有效。如下情况，视为无效：
     * <p>
     * 1. 岗位编号不存在
     * 2. 岗位被禁用
     *
     * @param ids 岗位编号数组
     * @since 1.0.0
     */
    void validatePostList(Collection<Long> ids);

}
