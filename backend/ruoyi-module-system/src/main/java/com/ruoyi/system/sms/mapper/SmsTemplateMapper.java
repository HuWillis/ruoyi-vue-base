package com.ruoyi.system.sms.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.sms.model.vo.template.SmsTemplatePageReqVO;
import com.ruoyi.system.sms.model.entity.SmsTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护短信模板记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface SmsTemplateMapper extends BaseMapperX<SmsTemplateDO> {

    /**
     * 按编码查询记录。
     *
     * @param code 编码
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default SmsTemplateDO selectByCode(String code) {
        return selectOne(SmsTemplateDO::getCode, code);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端短信模板分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<SmsTemplateDO> selectPage(SmsTemplatePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SmsTemplateDO>()
                .eqIfPresent(SmsTemplateDO::getType, reqVO.getType())
                .eqIfPresent(SmsTemplateDO::getStatus, reqVO.getStatus())
                .likeIfPresent(SmsTemplateDO::getCode, reqVO.getCode())
                .likeIfPresent(SmsTemplateDO::getContent, reqVO.getContent())
                .likeIfPresent(SmsTemplateDO::getApiTemplateId, reqVO.getApiTemplateId())
                .eqIfPresent(SmsTemplateDO::getChannelId, reqVO.getChannelId())
                .betweenIfPresent(SmsTemplateDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SmsTemplateDO::getSmsTemplateId));
    }

    /**
     * 按渠道编号统计记录数。
     *
     * @param channelId 渠道编号
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    default Long selectCountByChannelId(Long channelId) {
        return selectCount(SmsTemplateDO::getChannelId, channelId);
    }

    /**
     * 按状态查询记录列表。
     *
     * @param status 状态
     * @return 短信模板列表
     * @since 1.0.0
     */
    default List<SmsTemplateDO> selectListByStatus(Integer status) {
        return selectList(SmsTemplateDO::getStatus, status);
    }

}
