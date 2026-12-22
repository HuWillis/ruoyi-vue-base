package com.ruoyi.system.dict.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.dict.model.vo.type.DictTypePageReqVO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * 查询和维护字典类型记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface DictTypeMapper extends BaseMapperX<DictTypeDO> {

    /**
     * Java、H2 和 MySQL 共用的名称边界。显式包含 Unicode 分隔符和换行符 U+0085，
     * 避免各引擎对空白字符的默认定义不一致。SQL 使用参数绑定保留正则转义。
     *
     * @since 1.0.0
     */
    String NAME_WHITESPACE = "^[\\s\\p{Z}\\u0085]+|[\\s\\p{Z}\\u0085]+$";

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
     * 按数据库排序规则判重。普通查询限定当前租户，平台查询仅检查标准定义，排除动态模板。
     *
     * @param name 已去除首尾空白的名称
     * @param excludeId 修改时排除自身
     * @param standardOnly 是否只检查平台基线
     * @return 是否已有有效记录占用名称，停用记录仍占用
     * @since 1.0.0
     */
    default boolean existsByName(String name, Long excludeId, boolean standardOnly) {
        return exists(new QueryWrapper<DictTypeDO>()
                .ne(excludeId != null, "dict_type_id", excludeId)
                .in(standardOnly, "category", "SYSTEM", "BUSINESS")
                .apply("LOWER(REGEXP_REPLACE(name, {0}, '')) = LOWER({1})", NAME_WHITESPACE, name));
    }

    /**
     * 启动前按本版枚举检查租户动态定义及平台动态模板。忽略租户时仅返回冲突定位编号。
     *
     * @param codes 非空标准类型编码
     * @param names 同一批标准类型的名称
     * @param whitespace 与保存判重共用的首尾空白表达式
     * @return 至多 20 个租户编号和类型编号组合
     * @since 1.0.0
     */
    @Select({"<script>",
            "SELECT CONCAT(tenant_id, '/', dict_type_id) FROM system_dict_type",
            "WHERE deleted = 0 AND (tenant_id != 0 OR category = 'DYNAMIC')",
            "AND (LOWER(TRIM(type)) IN",
            "<foreach collection='codes' item='code' open='(' separator=',' close=')'>#{code}</foreach>",
            "OR LOWER(REGEXP_REPLACE(name, #{whitespace}, '')) IN",
            "<foreach collection='names' item='name' open='(' separator=',' close=')'>LOWER(#{name})</foreach>)",
            "ORDER BY tenant_id, dict_type_id LIMIT 20",
            "</script>"})
    List<String> findStandardConflicts(@Param("codes") Set<String> codes, @Param("names") List<String> names,
                                       @Param("whitespace") String whitespace);

    /**
     * 将字典类型标记为已删除并写入删除时间。
     *
     * @param id 字典类型编号
     * @param deletedTime 删除时间
     * @return 本次标记为删除的行数
     * @since 1.0.0
     */
    @Update("UPDATE system_dict_type SET deleted = 1, deleted_time = #{deletedTime} WHERE dict_type_id = #{id} AND deleted = 0")
    int updateToDelete(@Param("id") Long id, @Param("deletedTime") LocalDateTime deletedTime);

}
