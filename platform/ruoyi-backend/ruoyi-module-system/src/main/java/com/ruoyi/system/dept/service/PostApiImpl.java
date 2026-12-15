package com.ruoyi.system.dept.service;

import com.ruoyi.system.dept.api.PostApi;

import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.dept.api.dto.PostRespDTO;
import com.ruoyi.system.dept.model.entity.PostDO;
import com.ruoyi.system.dept.service.PostService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.List;

/**
 * 岗位跨模块接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class PostApiImpl implements PostApi {

    /**
     * 岗位服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PostService postService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void validPostList(Collection<Long> ids) {
        postService.validatePostList(ids);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<PostRespDTO> getPostList(Collection<Long> ids) {
        List<PostDO> list = postService.getPostList(ids);
        return BeanUtils.toBean(list, PostRespDTO.class);
    }

}
