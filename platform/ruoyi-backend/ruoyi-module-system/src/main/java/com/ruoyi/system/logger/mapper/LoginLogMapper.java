package com.ruoyi.system.logger.mapper;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.ruoyi.system.logger.model.vo.loginlog.LoginLogPageReqVO;
import com.ruoyi.system.logger.model.entity.LoginLogDO;
import com.ruoyi.system.logger.model.enums.LoginResultEnum;
import org.apache.ibatis.annotations.Mapper;

/**
 * 查询和维护登录日志记录。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface LoginLogMapper extends BaseMapperX<LoginLogDO> {

    /**
     * 按查询条件分页读取记录。
     *
     * @param reqVO 管理端登录日志分页列表
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    default PageResult<LoginLogDO> selectPage(LoginLogPageReqVO reqVO) {
        LambdaQueryWrapperX<LoginLogDO> query = new LambdaQueryWrapperX<LoginLogDO>()
                .eqIfPresent(LoginLogDO::getTraceId, reqVO.getTraceId())
                .likeIfPresent(LoginLogDO::getUserIp, reqVO.getUserIp())
                .likeIfPresent(LoginLogDO::getUsername, reqVO.getUsername())
                .betweenIfPresent(LoginLogDO::getCreateTime, reqVO.getCreateTime());
        if (Boolean.TRUE.equals(reqVO.getStatus())) {
            query.eq(LoginLogDO::getResult, LoginResultEnum.SUCCESS.getResult());
        } else if (Boolean.FALSE.equals(reqVO.getStatus())) {
            query.gt(LoginLogDO::getResult, LoginResultEnum.SUCCESS.getResult());
        }
        query.orderByDesc(LoginLogDO::getLoginLogId); // 降序
        return selectPage(reqVO, query);
    }

}
