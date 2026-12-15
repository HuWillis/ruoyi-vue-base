package com.ruoyi.workflow.message.convert;

import com.ruoyi.system.notify.api.dto.NotifySendSingleToUserReqDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.Map;

/**
 * 转换流程消息相关的数据对象。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface BpmMessageConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    BpmMessageConvert INSTANCE = Mappers.getMapper(BpmMessageConvert.class);

    /**
     * 转换源对象并映射目标字段。
     *
     * @param userId 用户编号
     * @param templateCode 模板编码
     * @param templateParams 模板参数
     * @return 站内信发送给 Admin 或者 Member 用户
     * @since 1.0.0
     */
    @Mapping(source = "userId", target = "userId")
    @Mapping(source = "templateCode", target = "templateCode")
    @Mapping(source = "templateParams", target = "templateParams")
    NotifySendSingleToUserReqDTO convert(Long userId, String templateCode, Map<String, Object> templateParams);

}
