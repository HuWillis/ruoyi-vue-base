package com.ruoyi.infra.file.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.infra.file.model.vo.config.FileConfigPageReqVO;
import com.ruoyi.infra.file.model.entity.FileConfigDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护文件配置记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface FileConfigMapper extends BaseMapperX<FileConfigDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端文件配置分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<FileConfigDO> selectPage(FileConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<FileConfigDO>()
                .likeIfPresent(FileConfigDO::getName, reqVO.getName())
                .eqIfPresent(FileConfigDO::getStorage, reqVO.getStorage())
                .betweenIfPresent(FileConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(FileConfigDO::getFileConfigId));
    }

    /**
     * 按主表查询记录。
     *
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default FileConfigDO selectByMaster() {
        return selectOne(FileConfigDO::getMaster, true);
    }

}
