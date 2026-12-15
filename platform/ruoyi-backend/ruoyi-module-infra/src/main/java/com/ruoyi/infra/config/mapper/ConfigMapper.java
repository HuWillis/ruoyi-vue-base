package com.ruoyi.infra.config.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.infra.config.model.vo.ConfigPageReqVO;
import com.ruoyi.infra.config.model.entity.ConfigDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护配置记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface ConfigMapper extends BaseMapperX<ConfigDO> {

    /**
     * 按键查询记录。
     *
     * @param key 键
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default ConfigDO selectByKey(String key) {
        return selectOne(ConfigDO::getConfigKey, key);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端参数配置分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<ConfigDO> selectPage(ConfigPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ConfigDO>()
                .likeIfPresent(ConfigDO::getName, reqVO.getName())
                .likeIfPresent(ConfigDO::getConfigKey, reqVO.getKey())
                .eqIfPresent(ConfigDO::getType, reqVO.getType())
                .betweenIfPresent(ConfigDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(ConfigDO::getConfigId));
    }

}
