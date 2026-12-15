package com.ruoyi.system.sms.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.sms.model.vo.channel.SmsChannelPageReqVO;
import com.ruoyi.system.sms.model.entity.SmsChannelDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护短信渠道记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface SmsChannelMapper extends BaseMapperX<SmsChannelDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端短信渠道分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<SmsChannelDO> selectPage(SmsChannelPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SmsChannelDO>()
                .likeIfPresent(SmsChannelDO::getSignature, reqVO.getSignature())
                .eqIfPresent(SmsChannelDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(SmsChannelDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SmsChannelDO::getSmsChannelId));
    }

    /**
     * 按编码查询记录。
     *
     * @param code 编码
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default SmsChannelDO selectByCode(String code) {
        return selectOne(SmsChannelDO::getCode, code);
    }

}
