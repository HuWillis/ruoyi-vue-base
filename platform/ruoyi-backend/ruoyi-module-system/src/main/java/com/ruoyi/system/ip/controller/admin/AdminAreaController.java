package com.ruoyi.system.ip.controller.admin;

import cn.hutool.core.lang.Assert;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.ip.core.Area;
import com.ruoyi.framework.ip.core.utils.AreaUtils;
import com.ruoyi.framework.ip.core.utils.IPUtils;
import com.ruoyi.system.ip.model.vo.AreaNodeRespVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端地区接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 地区")
@RestController("areaController")
@RequestMapping("/system/area")
@Validated
public class AdminAreaController {

    /**
     * 获取地区树。
     *
     * @return 地区节点 列表
     * @since 1.0.0
     */
    @GetMapping("/tree")
    @Operation(summary = "获得地区树")
    public CommonResult<List<AreaNodeRespVO>> getAreaTree() {
        Area area = AreaUtils.getArea(Area.ID_CHINA);
        Assert.notNull(area, "获取不到中国");
        return success(BeanUtils.toBean(area.getChildren(), AreaNodeRespVO.class));
    }

    /**
     * 获取 IP 对应的地区名。
     *
     * @param ip IP
     * @return IP 对应的地区名
     * @since 1.0.0
     */
    @GetMapping("/get-by-ip")
    @Operation(summary = "获得 IP 对应的地区名")
    @Parameter(name = "ip", description = "IP", required = true)
    public CommonResult<String> getAreaByIp(@RequestParam("ip") String ip) {
        // 获得城市
        Area area = IPUtils.getArea(ip);
        if (area == null) {
            return success("未知");
        }
        // 格式化返回
        return success(AreaUtils.format(area.getId()));
    }

}
