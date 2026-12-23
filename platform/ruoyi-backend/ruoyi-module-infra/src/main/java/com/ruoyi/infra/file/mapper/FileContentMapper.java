package com.ruoyi.infra.file.mapper;

import com.ruoyi.infra.file.model.entity.FileContentDO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护文件内容记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface FileContentMapper extends BaseMapper<FileContentDO> {

    /**
     * 按配置编号和路径删除记录。
     *
     * @param configId 配置编号
     * @param path 路径
     * @since 1.0.0
     */
    default void deleteByConfigIdAndPath(Long configId, String path) {
        this.delete(new LambdaQueryWrapper<FileContentDO>()
                .eq(FileContentDO::getConfigId, configId)
                .eq(FileContentDO::getPath, path)
                .apply("CAST(path AS BINARY) = CAST({0} AS BINARY)", path));
    }

    /**
     * 按配置编号和路径查询记录列表。
     *
     * @param configId 配置编号
     * @param path 路径
     * @return 文件内容表列表
     * @since 1.0.0
     */
    default List<FileContentDO> selectListByConfigIdAndPath(Long configId, String path) {
        return selectList(new LambdaQueryWrapper<FileContentDO>()
                .eq(FileContentDO::getConfigId, configId)
                .eq(FileContentDO::getPath, path)
                .apply("CAST(path AS BINARY) = CAST({0} AS BINARY)", path));
    }

}
