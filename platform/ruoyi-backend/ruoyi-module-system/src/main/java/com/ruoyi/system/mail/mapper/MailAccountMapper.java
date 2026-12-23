package com.ruoyi.system.mail.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.mail.model.vo.account.MailAccountPageReqVO;
import com.ruoyi.system.mail.model.entity.MailAccountDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护邮件账号记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface MailAccountMapper extends BaseMapperX<MailAccountDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param pageReqVO 管理端邮箱账号分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<MailAccountDO> selectPage(MailAccountPageReqVO pageReqVO) {
        return selectPage(pageReqVO, new LambdaQueryWrapperX<MailAccountDO>()
                .likeIfPresent(MailAccountDO::getMail, pageReqVO.getMail())
                .likeIfPresent(MailAccountDO::getUsername, pageReqVO.getUsername())
                .betweenIfPresent(MailAccountDO::getCreateTime, pageReqVO.getCreateTime())
                .orderByDesc(MailAccountDO::getMailAccountId));
    }

}
