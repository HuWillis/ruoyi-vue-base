package com.ruoyi.system.tenant.convert;

import com.ruoyi.system.tenant.model.vo.TenantSaveReqVO;
import com.ruoyi.system.user.model.vo.UserSaveReqVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 租户对象转换器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface TenantConvert {

    /**
     * 由 MapStruct 创建的共享转换器。
     *
     * @since 1.0.0
     */
    TenantConvert INSTANCE = Mappers.getMapper(TenantConvert.class);

    /**
     * 将输入转换为 UserSaveReqVO。
     *
     * @param bean 管理端租户创建/修改
     * @return 管理端用户创建/修改
     * @since 1.0.0
     */
    default UserSaveReqVO convert02(TenantSaveReqVO bean) {
        UserSaveReqVO reqVO = new UserSaveReqVO();
        reqVO.setUsername(bean.getUsername());
        reqVO.setPassword(bean.getPassword());
        reqVO.setNickname(bean.getContactName()).setMobile(bean.getContactMobile());
        return reqVO;
    }

}
