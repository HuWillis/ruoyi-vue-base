package com.ruoyi.system.mail.mapper;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.framework.mybatis.core.util.MyBatisUtils;
import com.ruoyi.system.mail.model.vo.log.MailLogPageReqVO;
import com.ruoyi.system.mail.model.entity.MailLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护邮件日志记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface MailLogMapper extends BaseMapperX<MailLogDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端邮箱日志分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<MailLogDO> selectPage(MailLogPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MailLogDO>()
                .eqIfPresent(MailLogDO::getUserId, reqVO.getUserId())
                .eqIfPresent(MailLogDO::getUserType, reqVO.getUserType())
                .eqIfPresent(MailLogDO::getAccountId, reqVO.getAccountId())
                .eqIfPresent(MailLogDO::getTemplateId, reqVO.getTemplateId())
                .eqIfPresent(MailLogDO::getSendStatus, reqVO.getSendStatus())
                .betweenIfPresent(MailLogDO::getSendTime, reqVO.getSendTime())
                .apply(StrUtil.isNotBlank(reqVO.getToMail()),
                        MyBatisUtils.findInSet("to_mails"), reqVO.getToMail())
                .orderByDesc(MailLogDO::getMailLogId));
    }

}
