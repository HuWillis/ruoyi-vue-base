package com.ruoyi.system.permission.mapper;

import com.ruoyi.framework.mybatis.core.mapper.BaseMapperX;
import com.ruoyi.system.permission.model.entity.TenantMenuDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 租户专属导航菜单，不定义服务端权限的持久化接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Mapper
public interface TenantMenuMapper extends BaseMapperX<TenantMenuDO> {
}
