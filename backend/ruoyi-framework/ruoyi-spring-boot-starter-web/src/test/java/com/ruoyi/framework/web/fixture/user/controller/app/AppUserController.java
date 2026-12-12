package com.ruoyi.framework.web.fixture.user.controller.app;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 供 AppUserController 验证应用用户控制器行为的测试类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@RestController("appUserController")
public class AppUserController {

    /**
     * 读取个人资料。
     *
     * @return 处理后的字符串
     * @since 1.0.0
     */
    @GetMapping("/user/profile")
    public String profile() {
        return "app";
    }
}
