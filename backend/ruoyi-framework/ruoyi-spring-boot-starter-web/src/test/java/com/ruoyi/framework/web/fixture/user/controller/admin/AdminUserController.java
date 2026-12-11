package com.ruoyi.framework.web.fixture.user.controller.admin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("adminUserController")
public class AdminUserController {

    @GetMapping("/user/profile")
    public String profile() {
        return "admin";
    }
}
