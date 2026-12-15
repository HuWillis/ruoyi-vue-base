package com.ruoyi.infra.config.convert;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.infra.config.model.vo.ConfigRespVO;
import com.ruoyi.infra.config.model.vo.ConfigSaveReqVO;
import com.ruoyi.infra.config.model.entity.ConfigDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 转换配置相关的数据对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface ConfigConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    ConfigConvert INSTANCE = Mappers.getMapper(ConfigConvert.class);

    /**
     * 转换当前页记录并保留分页总数。
     *
     * @param page 分页信息
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    PageResult<ConfigRespVO> convertPage(PageResult<ConfigDO> page);

    /**
     * 将源数据逐项转换为列表。
     *
     * @param list 数据列表
     * @return 管理端参数配置信息列表
     * @since 1.0.0
     */
    List<ConfigRespVO> convertList(List<ConfigDO> list);

    /**
     * 转换源对象并映射目标字段。
     *
     * @param bean 参数配置表
     * @return 管理端参数配置信息
     * @since 1.0.0
     */
    @Mapping(source = "configKey", target = "key")
    @Mapping(source = "configId", target = "id")
    ConfigRespVO convert(ConfigDO bean);

    /**
     * 转换源对象并映射目标字段。
     *
     * @param bean 管理端参数配置创建/修改
     * @return 参数配置表
     * @since 1.0.0
     */
    // 审计字段由持久层填充，配置类型由服务端决定。
    @Mapping(source = "key", target = "configKey")
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "createTime", ignore = true)
    @Mapping(target = "updateTime", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "updater", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "transMap", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(source = "id", target = "configId")
    ConfigDO convert(ConfigSaveReqVO bean);

}
