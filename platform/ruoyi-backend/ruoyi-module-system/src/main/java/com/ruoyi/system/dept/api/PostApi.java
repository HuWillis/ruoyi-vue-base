package com.ruoyi.system.dept.api;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.system.dept.api.dto.PostRespDTO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 岗位跨模块接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface PostApi {

    /**
     * 校验岗位们是否有效。如下情况，视为无效：
     * <p>
     * 1. 岗位编号不存在
     * 2. 岗位被禁用
     *
     * @param ids 岗位编号数组
     * @since 1.0.0
     */
    void validPostList(Collection<Long> ids);

    /**
     * 获取岗位列表。
     *
     * @param ids 编号集合
     * @return 岗位 Response DTO列表
     * @since 1.0.0
     */
    List<PostRespDTO> getPostList(Collection<Long> ids);

    /**
     * 获取岗位映射表。
     *
     * @param ids 编号集合
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    default Map<Long, PostRespDTO> getPostMap(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return MapUtil.empty();
        }

        List<PostRespDTO> list = getPostList(ids);
        return CollectionUtils.convertMap(list, PostRespDTO::getId);
    }

}
