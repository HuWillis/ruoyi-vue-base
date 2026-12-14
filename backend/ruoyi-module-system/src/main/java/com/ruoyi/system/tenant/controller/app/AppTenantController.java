package com.ruoyi.system.tenant.controller.app;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.tenant.core.aop.TenantIgnore;
import com.ruoyi.system.tenant.model.vo.AppTenantRespVO;
import com.ruoyi.system.tenant.model.entity.TenantDO;
import com.ruoyi.system.tenant.service.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 应用端租户接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "用户 App - 租户")
@ConditionalOnProperty(prefix = "ruoyi.tenant", value = "enable", matchIfMissing = true)
@RestController("appTenantController")
@RequestMapping("/system/tenant")
@Validated
public class AppTenantController {

    /**
     * 租户服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private TenantService tenantService;

    /**
     * 使用域名，获取租户信息。
     *
     * @param website 域名
     * @return 应用端租户 响应数据
     * @since 1.0.0
     */
    @GetMapping("/get-by-website")
    @PermitAll
    @TenantIgnore
    @Operation(summary = "使用域名，获得租户信息", description = "根据用户的域名，获得租户信息")
    @Parameter(name = "website", description = "域名", required = true, example = "www.iocoder.cn")
    public CommonResult<AppTenantRespVO> getTenantByWebsite(
            @RequestParam("website") @Pattern(regexp = "^[a-zA-Z0-9.-]+(:\\d{1,5})?$", message = "网站域名格式不正确") String website) {
        TenantDO tenant = tenantService.getTenantByWebsite(website);
        if (tenant == null || CommonStatusEnum.isDisable(tenant.getStatus())) {
            return success(null);
        }
        return success(BeanUtils.toBean(tenant, AppTenantRespVO.class));
    }

}
