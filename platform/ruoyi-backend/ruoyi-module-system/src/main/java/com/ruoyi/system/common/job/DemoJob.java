package com.ruoyi.system.common.job;

import com.ruoyi.framework.quartz.core.handler.JobHandler;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.job.TenantJob;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.user.mapper.AdminUserMapper;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 示例定时任务。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
public class DemoJob implements JobHandler {

    /**
     * 后台用户数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserMapper adminUserMapper;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @TenantJob // 标记多租户
    public String execute(String param) {
        System.out.println("当前租户：" + TenantContextHolder.getTenantId());
        List<AdminUserDO> users = adminUserMapper.selectList();
        return "用户数量：" + users.size();
    }

}
