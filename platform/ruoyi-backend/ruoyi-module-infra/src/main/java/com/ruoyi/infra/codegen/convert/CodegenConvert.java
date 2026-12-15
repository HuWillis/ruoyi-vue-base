package com.ruoyi.infra.codegen.convert;

import com.ruoyi.common.util.collection.CollectionUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.infra.codegen.model.vo.CodegenDetailRespVO;
import com.ruoyi.infra.codegen.model.vo.CodegenPreviewRespVO;
import com.ruoyi.infra.codegen.model.vo.column.CodegenColumnRespVO;
import com.ruoyi.infra.codegen.model.vo.table.CodegenTableRespVO;
import com.ruoyi.infra.codegen.model.entity.CodegenColumnDO;
import com.ruoyi.infra.codegen.model.entity.CodegenTableDO;
import com.baomidou.mybatisplus.generator.config.po.TableField;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import org.apache.ibatis.type.JdbcType;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;

/**
 * 转换代码生成相关的数据对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface CodegenConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    CodegenConvert INSTANCE = Mappers.getMapper(CodegenConvert.class);

    // ========== TableInfo 相关 ==========

    /**
     * 只读取数据库元数据中的表名和表注释，生成选项由业务层初始化。
     *
     * @param bean 目标实例
     * @return 代码生成 table 表定义
     * @since 1.0.0
     */
    @BeanMapping(ignoreByDefault = true)
    @Mappings({
            @Mapping(source = "name", target = "tableName"),
            @Mapping(source = "comment", target = "tableComment"),
    })
    CodegenTableDO convert(TableInfo bean);

    /**
     * 将源数据逐项转换为列表。
     *
     * @param list 数据列表
     * @return 代码生成 column 字段定义列表
     * @since 1.0.0
     */
    List<CodegenColumnDO> convertList(List<TableField> list);

    /**
     * 只映射列元数据，保留生成器对控件和查询条件的默认设置。
     *
     * @param bean 目标实例
     * @return 代码生成 column 字段定义
     * @since 1.0.0
     */
    @BeanMapping(ignoreByDefault = true)
    @Mappings({
            @Mapping(source = "name", target = "columnName"),
            @Mapping(source = "metaInfo.jdbcType", target = "dataType", qualifiedByName = "getDataType"),
            @Mapping(source = "comment", target = "columnComment"),
            @Mapping(source = "metaInfo.nullable", target = "nullable"),
            @Mapping(source = "keyFlag", target = "primaryKey"),
            @Mapping(source = "columnType.type", target = "javaType"),
            @Mapping(source = "propertyName", target = "javaField"),
    })
    CodegenColumnDO convert(TableField bean);

    /**
     * 获取数据类型。
     *
     * @param jdbcType 数据库字段类型
     * @return 数据类型
     * @since 1.0.0
     */
    @Named("getDataType")
    default String getDataType(JdbcType jdbcType) {
        return jdbcType.name();
    }

    // ========== 其它 ==========

    /**
     * 转换源对象并映射目标字段。
     *
     * @param table 代码生成 table 表定义
     * @param columns 列
     * @return 管理端代码生成表和字段的明细
     * @since 1.0.0
     */
    default CodegenDetailRespVO convert(CodegenTableDO table, List<CodegenColumnDO> columns) {
        CodegenDetailRespVO respVO = new CodegenDetailRespVO();
        respVO.setTable(BeanUtils.toBean(table, CodegenTableRespVO.class));
        respVO.setColumns(BeanUtils.toBean(columns, CodegenColumnRespVO.class));
        return respVO;
    }

    /**
     * 转换源对象并映射目标字段。
     *
     * @param codes 编码
     * @return 匹配记录列表
     * @since 1.0.0
     */
    default List<CodegenPreviewRespVO> convert(Map<String, String> codes) {
        return CollectionUtils.convertList(codes.entrySet(),
                entry -> new CodegenPreviewRespVO().setFilePath(entry.getKey()).setCode(entry.getValue()));
    }

}
