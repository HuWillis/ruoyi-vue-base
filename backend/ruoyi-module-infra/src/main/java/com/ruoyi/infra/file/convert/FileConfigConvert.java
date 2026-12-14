package com.ruoyi.infra.file.convert;

import com.ruoyi.infra.file.model.vo.config.FileConfigSaveReqVO;
import com.ruoyi.infra.file.model.entity.FileConfigDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 文件配置对象转换器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface FileConfigConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    FileConfigConvert INSTANCE = Mappers.getMapper(FileConfigConvert.class);

    /**
     * 转换源对象并映射目标字段。
     *
     * @param bean 管理端文件配置创建/修改
     * @return 文件配置表
     * @since 1.0.0
     */
    // 服务层按存储类型解析配置，主配置只允许通过专用操作切换。
    @Mapping(target = "master", ignore = true)
    @Mapping(target = "config", ignore = true)
    @Mapping(source = "id", target = "fileConfigId")
    FileConfigDO convert(FileConfigSaveReqVO bean);

}
