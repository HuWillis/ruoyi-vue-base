package com.ruoyi.system.dict.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.dict.model.vo.data.DictDataPageReqVO;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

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
     * 动态字典数据按数据库字段筛选，标准项在合并展示差异后分页。
     *
     * @param reqVO 管理端分页筛选条件
     * @param standardTypes 标准类型，排除数据库中的展示差异
     * @return 当前页动态字典项及匹配总数
     * @since 1.0.0
     */
    default PageResult<DictDataDO> selectDynamicPage(DictDataPageReqVO reqVO, Set<String> standardTypes) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DictDataDO>()
                .likeIfPresent(DictDataDO::getLabel, reqVO.getLabel())
                .eqIfPresent(DictDataDO::getDictType, reqVO.getDictType())
                .eqIfPresent(DictDataDO::getStatus, reqVO.getStatus())
                .notIn(!standardTypes.isEmpty(), DictDataDO::getDictType, standardTypes)
                .orderByDesc(Arrays.asList(DictDataDO::getDictType, DictDataDO::getSort, DictDataDO::getDictDataId)));
    }

    /**
     * 一次读取当前租户的记录，标准项合并后再筛选状态。
     *
     * @param dictType 类型编码，为空时加载当前租户的全部类型
     * @return 租户动态项和展示差异
     * @since 1.0.0
     */
    default List<DictDataDO> selectListByType(String dictType) {
        return selectList(new LambdaQueryWrapperX<DictDataDO>().eqIfPresent(DictDataDO::getDictType, dictType));
    }

    /**
     * 逻辑删除的动态编码仍可能被历史数据引用，按当前租户保留编码。
     *
     * @param type 动态字典类型
     * @param value 待新增键值
     * @return 历史及当前所有同编码记录数
     * @since 1.0.0
     */
    @Select("SELECT COUNT(*) FROM system_dict_data WHERE dict_type = #{type} AND `value` = #{value}")
    long countUsedCode(@Param("type") String type, @Param("value") String value);

    /**
     * 仅供平台启动时检查非空的新增编码清单。包含逻辑删除记录，不返回租户身份或展示内容。
     *
     * @param additions 待加入标准基线的类型和编码
     * @return 首个已占用的类型及编码，无冲突时返回 null
     * @since 1.0.0
     */
    @Select({"<script>",
            "SELECT CONCAT(dict_type, '/', `value`) FROM system_dict_data",
            "WHERE tenant_id != 0 AND (dict_type, `value`) IN",
            "<foreach collection='additions' item='row' open='(' separator=',' close=')'>",
            "(#{row.dictType}, #{row.value})",
            "</foreach> LIMIT 1",
            "</script>"})
    String findOccupiedStandardCode(@Param("additions") List<DictDataDO> additions);

}
