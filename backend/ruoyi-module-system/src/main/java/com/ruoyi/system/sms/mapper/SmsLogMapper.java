package com.ruoyi.system.sms.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.sms.model.vo.log.SmsLogPageReqVO;
import com.ruoyi.system.sms.model.entity.SmsLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护短信日志记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface SmsLogMapper extends BaseMapperX<SmsLogDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端短信日志分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<SmsLogDO> selectPage(SmsLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SmsLogDO>()
                .eqIfPresent(SmsLogDO::getChannelId, reqVO.getChannelId())
                .eqIfPresent(SmsLogDO::getTemplateId, reqVO.getTemplateId())
                .likeIfPresent(SmsLogDO::getMobile, reqVO.getMobile())
                .eqIfPresent(SmsLogDO::getSendStatus, reqVO.getSendStatus())
                .betweenIfPresent(SmsLogDO::getSendTime, reqVO.getSendTime())
                .eqIfPresent(SmsLogDO::getReceiveStatus, reqVO.getReceiveStatus())
                .betweenIfPresent(SmsLogDO::getReceiveTime, reqVO.getReceiveTime())
                .orderByDesc(SmsLogDO::getSmsLogId));
    }

    /**
     * 按供应商接口流水号查询记录。
     *
     * @param apiSerialNo 短信 API 发送返回的序号
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default SmsLogDO selectByApiSerialNo(String apiSerialNo) {
        return selectOne(SmsLogDO::getApiSerialNo, apiSerialNo);
    }

}
