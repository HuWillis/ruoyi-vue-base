package com.ruoyi.system.logger.integration.operatelog.core;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.system.user.model.entity.AdminUserDO;
import com.ruoyi.system.user.service.AdminUserService;
import com.mzt.logapi.service.IParseFunction;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 管理员名字的 {@link IParseFunction} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@Component
public class AdminUserParseFunction implements IParseFunction {

    /**
     * 名称。
     *
     * @since 1.0.0
     */
    public static final String NAME = "getAdminUserById";

    /**
     * 后台用户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminUserService adminUserService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String functionName() {
        return NAME;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String apply(Object value) {
        if (StrUtil.isEmptyIfStr(value)) {
            return "";
        }

        // 获取用户信息
        AdminUserDO user = adminUserService.getUser(Convert.toLong(value));
        if (user == null) {
            log.warn("[apply][获取用户{{}}为空", value);
            return "";
        }
        // 返回格式 芋道源码(13888888888)
        String nickname = user.getNickname();
        if (StrUtil.isEmpty(user.getMobile())) {
            return nickname;
        }
        return StrUtil.format("{}({})", nickname, user.getMobile());
    }

}
