package com.ruoyi.system.common.job;

import com.ruoyi.framework.quartz.core.handler.JobHandler;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.job.TenantJob;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.user.mapper.AdminUserMapper;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;

@Component
public class DemoJob implements JobHandler {

    @Resource
    private AdminUserMapper adminUserMapper;

    @Override
    @TenantJob // 标记多租户
    public String execute(String param) {
        System.out.println("当前租户：" + TenantContextHolder.getTenantId());
        List<AdminUserDO> users = adminUserMapper.selectList();
        return "用户数量：" + users.size();
    }

}
