package com.ruoyi.system.ip.controller.app;

import cn.hutool.core.lang.Assert;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.ip.core.Area;
import com.ruoyi.framework.ip.core.utils.AreaUtils;
import com.ruoyi.system.ip.model.vo.AreaNodeRespVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 应用端地区接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "用户 App - 地区")
@RestController("appAreaController")
@RequestMapping("/system/area")
@Validated
public class AppAreaController {

    /**
     * 获取地区树。
     *
     * @return 地区节点 列表
     * @since 1.0.0
     */
    @GetMapping("/tree")
    @Operation(summary = "获得地区树")
    @PermitAll
    public CommonResult<List<AreaNodeRespVO>> getAreaTree() {
        Area area = AreaUtils.getArea(Area.ID_CHINA);
        Assert.notNull(area, "获取不到中国");
        return success(BeanUtils.toBean(area.getChildren(), AreaNodeRespVO.class));
    }

}
