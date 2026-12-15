package com.ruoyi.system.mail.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.mail.model.vo.template.MailTemplatePageReqVO;
import com.ruoyi.system.mail.model.entity.MailTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护邮件模板记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface MailTemplateMapper extends BaseMapperX<MailTemplateDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param pageReqVO 管理端邮件模版分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<MailTemplateDO> selectPage(MailTemplatePageReqVO pageReqVO){
        return selectPage(pageReqVO , new LambdaQueryWrapperX<MailTemplateDO>()
                .eqIfPresent(MailTemplateDO::getStatus, pageReqVO.getStatus())
                .likeIfPresent(MailTemplateDO::getCode, pageReqVO.getCode())
                .likeIfPresent(MailTemplateDO::getName, pageReqVO.getName())
                .eqIfPresent(MailTemplateDO::getAccountId, pageReqVO.getAccountId())
                .betweenIfPresent(MailTemplateDO::getCreateTime, pageReqVO.getCreateTime())
                .orderByDesc(MailTemplateDO::getMailTemplateId));
    }

    /**
     * 按账号编号统计记录数。
     *
     * @param accountId 邮箱账号编号
     * @return 满足条件的记录数
     * @since 1.0.0
     */
    default Long selectCountByAccountId(Long accountId) {
        return selectCount(MailTemplateDO::getAccountId, accountId);
    }

    /**
     * 按编码查询记录。
     *
     * @param code 编码
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default MailTemplateDO selectByCode(String code) {
        return selectOne(MailTemplateDO::getCode, code);
    }

    /**
     * 按状态查询记录列表。
     *
     * @param status 状态
     * @return 邮件模版列表
     * @since 1.0.0
     */
    default List<MailTemplateDO> selectListByStatus(Integer status) {
        return selectList(MailTemplateDO::getStatus, status);
    }

}
