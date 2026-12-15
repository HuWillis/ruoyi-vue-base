package com.ruoyi.system.dict.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.dict.model.vo.data.DictDataPageReqVO;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * 查询和维护字典数据记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface DictDataMapper extends BaseMapperX<DictDataDO> {

    /**
     * 按字典类型和值查询记录。
     *
     * @param dictType 字典类型
     * @param value 值
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default DictDataDO selectByDictTypeAndValue(String dictType, String value) {
        return selectOne(DictDataDO::getDictType, dictType, DictDataDO::getValue, value);
    }

    /**
     * 按字典类型和显示名称查询记录。
     *
     * @param dictType 字典类型
     * @param label 显示名称
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default DictDataDO selectByDictTypeAndLabel(String dictType, String label) {
        return selectOne(DictDataDO::getDictType, dictType, DictDataDO::getLabel, label);
    }

    /**
     * 按字典类型和值集合查询记录。
     *
     * @param dictType 字典类型
     * @param values 值集合
     * @return 字典数据表列表
     * @since 1.0.0
     */
    default List<DictDataDO> selectByDictTypeAndValues(String dictType, Collection<String> values) {
        return selectList(new LambdaQueryWrapper<DictDataDO>().eq(DictDataDO::getDictType, dictType)
                .in(DictDataDO::getValue, values));
    }

    /**
     * 按字典类型统计记录数。
     *
     * @param dictType 字典类型
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    default long selectCountByDictType(String dictType) {
        return selectCount(DictDataDO::getDictType, dictType);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端字典类型分页列表
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<DictDataDO> selectPage(DictDataPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DictDataDO>()
                .likeIfPresent(DictDataDO::getLabel, reqVO.getLabel())
                .eqIfPresent(DictDataDO::getDictType, reqVO.getDictType())
                .eqIfPresent(DictDataDO::getStatus, reqVO.getStatus())
                .orderByDesc(Arrays.asList(DictDataDO::getDictType, DictDataDO::getSort)));
    }

    /**
     * 按状态和字典类型查询记录列表。
     *
     * @param status 状态
     * @param dictType 字典类型
     * @return 字典数据表列表
     * @since 1.0.0
     */
    default List<DictDataDO> selectListByStatusAndDictType(Integer status, String dictType) {
        return selectList(new LambdaQueryWrapperX<DictDataDO>()
                .eqIfPresent(DictDataDO::getStatus, status)
                .eqIfPresent(DictDataDO::getDictType, dictType));
    }

}
