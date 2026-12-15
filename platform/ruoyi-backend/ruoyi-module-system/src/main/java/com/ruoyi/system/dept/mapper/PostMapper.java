package com.ruoyi.system.dept.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.dept.model.vo.post.PostPageReqVO;
import com.ruoyi.system.dept.model.entity.PostDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 查询和维护岗位记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface PostMapper extends BaseMapperX<PostDO> {

    /**
     * 查询满足筛选条件的记录列表。
     *
     * @param ids 编号集合
     * @param statuses 参与处理的元素集合
     * @return 岗位表列表
     * @since 1.0.0
     */
    default List<PostDO> selectList(Collection<Long> ids, Collection<Integer> statuses) {
        return selectList(new LambdaQueryWrapperX<PostDO>()
                .inIfPresent(PostDO::getPostId, ids)
                .inIfPresent(PostDO::getStatus, statuses));
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端岗位分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<PostDO> selectPage(PostPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<PostDO>()
                .likeIfPresent(PostDO::getCode, reqVO.getCode())
                .likeIfPresent(PostDO::getName, reqVO.getName())
                .eqIfPresent(PostDO::getStatus, reqVO.getStatus())
                .orderByDesc(PostDO::getPostId));
    }

    /**
     * 按名称查询记录。
     *
     * @param name 名称
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default PostDO selectByName(String name) {
        return selectOne(PostDO::getName, name);
    }

    /**
     * 按编码查询记录。
     *
     * @param code 编码
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default PostDO selectByCode(String code) {
        return selectOne(PostDO::getCode, code);
    }

}
