package com.ruoyi.framework.web.config;

import com.google.common.collect.ImmutableSet;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 验证 FeatureControllerPrefix 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
class FeatureControllerPrefixTest {

    /**
     * 核对 featureFirstControllersKeepDistinctChannelPrefixes 的实际结果与预期值。
     *
     * @since 1.0.0
     */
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
            assertEquals(ImmutableSet.of("/admin-api/user/profile", "/app-api/user/profile"), paths);
        }
    }
}
