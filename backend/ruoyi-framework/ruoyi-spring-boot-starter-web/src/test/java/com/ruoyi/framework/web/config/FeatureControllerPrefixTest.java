package com.ruoyi.framework.web.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FeatureControllerPrefixTest {

    @Test
    void featureFirstControllersKeepDistinctChannelPrefixes() {
        try (AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext()) {
            context.setServletContext(new MockServletContext());
            context.scan("com.ruoyi.framework.web.fixture.user.controller");
            context.refresh();
            assertEquals(com.ruoyi.framework.web.fixture.user.controller.admin.AdminUserController.class,
                    context.getBean("adminUserController").getClass());
            assertEquals(com.ruoyi.framework.web.fixture.user.controller.app.AppUserController.class,
                    context.getBean("appUserController").getClass());
            RequestMappingHandlerMapping mapping = new RuoyiWebAutoConfiguration()
                    .webMvcRegistrations(new WebProperties()).getRequestMappingHandlerMapping();
            mapping.setApplicationContext(context);
            mapping.afterPropertiesSet();

            Set<String> paths = mapping.getHandlerMethods().keySet().stream()
                    .flatMap(info -> info.getPatternValues().stream()).collect(Collectors.toSet());
            assertEquals(Set.of("/admin-api/user/profile", "/app-api/user/profile"), paths);
        }
    }
}
