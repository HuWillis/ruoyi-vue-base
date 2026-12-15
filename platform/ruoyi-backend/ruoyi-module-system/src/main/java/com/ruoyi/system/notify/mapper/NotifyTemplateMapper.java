package com.ruoyi.system.notify.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.notify.model.vo.template.NotifyTemplatePageReqVO;
import com.ruoyi.system.notify.model.entity.NotifyTemplateDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 查询和维护站内信模板记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface NotifyTemplateMapper extends BaseMapperX<NotifyTemplateDO> {

    /**
     * 按编码查询记录。
     *
     * @param code 编码
     * @return 匹配的记录，未找到时为 null
     * @since 1.0.0
     */
    default NotifyTemplateDO selectByCode(String code) {
        return selectOne(NotifyTemplateDO::getCode, code);
    }

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端站内信模版分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<NotifyTemplateDO> selectPage(NotifyTemplatePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<NotifyTemplateDO>()
                .likeIfPresent(NotifyTemplateDO::getCode, reqVO.getCode())
                .likeIfPresent(NotifyTemplateDO::getName, reqVO.getName())
                .eqIfPresent(NotifyTemplateDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(NotifyTemplateDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(NotifyTemplateDO::getNotifyTemplateId));
    }

    /**
     * 按状态查询记录列表。
     *
     * @param status 状态
     * @return 站内信模版列表
     * @since 1.0.0
     */
    default List<NotifyTemplateDO> selectListByStatus(Integer status) {
        return selectList(NotifyTemplateDO::getStatus, status);
    }

}
