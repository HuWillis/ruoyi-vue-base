package com.ruoyi.system.dict.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.dict.model.vo.type.DictTypePageReqVO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

/**
 * 查询和维护字典类型记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface DictTypeMapper extends BaseMapperX<DictTypeDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端字典类型分页列表
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<DictTypeDO> selectPage(DictTypePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DictTypeDO>()
                .likeIfPresent(DictTypeDO::getName, reqVO.getName())
                .likeIfPresent(DictTypeDO::getType, reqVO.getType())
                .eqIfPresent(DictTypeDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(DictTypeDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(DictTypeDO::getDictTypeId));
    }

    /**
     * 按类型查询记录。
     *
     * @param type 类型
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default DictTypeDO selectByType(String type) {
        return selectOne(DictTypeDO::getType, type);
    }

    /**
     * 按名称查询记录。
     *
     * @param name 名称
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default DictTypeDO selectByName(String name) {
        return selectOne(DictTypeDO::getName, name);
    }

    /**
     * 将字典类型标记为已删除并写入删除时间。
     *
     * @param id 字典类型编号
     * @param deletedTime 删除时间
     * @since 1.0.0
     */
    @Update("UPDATE system_dict_type SET deleted = 1, deleted_time = #{deletedTime} WHERE dict_type_id = #{id}")
    void updateToDelete(@Param("id") Long id, @Param("deletedTime") LocalDateTime deletedTime);

}
