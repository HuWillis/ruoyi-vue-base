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
 * 岗位 API 实现类
 *
 * @author 芋道源码
 */
@Service
public class PostApiImpl implements PostApi {

    @Resource
    private PostService postService;

    @Override
    public void validPostList(Collection<Long> ids) {
        postService.validatePostList(ids);
    }

    @Override
    public List<PostRespDTO> getPostList(Collection<Long> ids) {
        List<PostDO> list = postService.getPostList(ids);
        return BeanUtils.toBean(list, PostRespDTO.class);
    }

}
