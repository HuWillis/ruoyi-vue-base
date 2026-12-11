package com.ruoyi.framework.web.fixture.user.controller.app;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("appUserController")
public class AppUserController {

    @GetMapping("/user/profile")
    public String profile() {
        return "app";
    }
}
