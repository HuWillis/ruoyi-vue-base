package com.ruoyi.infra.file.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.infra.file.model.vo.FilePageReqVO;
import com.ruoyi.infra.file.model.entity.FileDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文件操作数据访问接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface FileMapper extends BaseMapperX<FileDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端文件分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<FileDO> selectPage(FilePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FileDO>()
                .likeIfPresent(FileDO::getPath, reqVO.getPath())
                .likeIfPresent(FileDO::getType, reqVO.getType())
                .betweenIfPresent(FileDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FileDO::getFileId));
    }

    /**
     * 按存储配置编号和路径查询最新的文件记录。
     *
     * @param configId 配置编号
     * @param path 路径
     * @return 文件表
     * @since 1.0.0
     */
    default FileDO selectLatestByConfigIdAndPath(Long configId, String path) {
        return selectLastOne(objectReferences(configId, path).orderByAsc(FileDO::getFileId));
    }

    /**
     * 在删除事务内锁定同一对象的所有有效记录，统一加锁顺序。
     *
     * @param configId 存储配置编号
     * @param path 对象路径，按原始字节匹配
     * @return 当前租户仍存在的对象引用
     * @since 1.0.0
     */
    default List<FileDO> selectObjectReferencesForUpdate(Long configId, String path) {
        return selectListForUpdate(objectReferences(configId, path).orderByAsc(FileDO::getFileId));
    }

    /**
     * 先按普通等值条件使用索引，再区分 MySQL 默认排序规则会忽略的大小写差异。
     *
     * @param configId 存储配置编号
     * @param path 完整对象路径
     * @return 读取和加锁共用的路径条件
     * @since 1.0.0
     */
    static LambdaQueryWrapper<FileDO> objectReferences(Long configId, String path) {
        return new LambdaQueryWrapper<FileDO>().eq(FileDO::getConfigId, configId)
                .eq(FileDO::getPath, path).apply("CAST(path AS BINARY) = CAST({0} AS BINARY)", path);
    }

    /**
     * 在当前租户的文件中查找签名所需的原始对象路径。
     *
     * @param url 不带签名参数的地址
     * @return 最近上传的文件，未登记时为空
     * @since 1.0.0
     */
    default FileDO selectLatestByUrl(String url) {
        FileDO file = selectLastOne(new LambdaQueryWrapperX<FileDO>().eq(FileDO::getUrl, url)
                .apply("CAST(url AS BINARY) = CAST({0} AS BINARY)", url).orderByAsc(FileDO::getFileId));
        if (file != null) {
            return file;
        }
        // 旧上传记录可能带临时签名，只允许完整地址后紧跟问号，避免相似路径和通配符误匹配。
        String prefix = url + "?";
        return selectList(new LambdaQueryWrapperX<FileDO>().apply("LOCATE({0}, url) = 1", prefix)
                .orderByDesc(FileDO::getFileId)).stream()
                .filter(row -> row.getUrl().startsWith(prefix)).findFirst().orElse(null);
    }
}
