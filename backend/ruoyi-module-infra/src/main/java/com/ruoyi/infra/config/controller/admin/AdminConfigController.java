package com.ruoyi.infra.config.controller.admin;

import com.ruoyi.framework.apilog.core.annotation.ApiAccessLog;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.excel.core.util.ExcelUtils;
import com.ruoyi.infra.config.model.vo.ConfigPageReqVO;
import com.ruoyi.infra.config.model.vo.ConfigRespVO;
import com.ruoyi.infra.config.model.vo.ConfigSaveReqVO;
import com.ruoyi.infra.config.convert.ConfigConvert;
import com.ruoyi.infra.config.model.entity.ConfigDO;
import com.ruoyi.infra.common.constants.ErrorCodeConstants;
import com.ruoyi.infra.config.service.ConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static com.ruoyi.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.model.CommonResult.success;

/**
 * 管理端参数配置接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 参数配置")
@RestController("configController")
@RequestMapping("/infra/config")
@Validated
public class AdminConfigController {

    /**
     * 参数配置服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ConfigService configService;

    /**
     * 创建参数配置。
     *
     * @param createReqVO 管理端参数配置创建/修改
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "创建参数配置")
    @PreAuthorize("@ss.hasPermission('infra:config:create')")
    public CommonResult<Long> createConfig(@Valid @RequestBody ConfigSaveReqVO createReqVO) {
        return success(configService.createConfig(createReqVO));
    }

    /**
     * 修改参数配置。
     *
     * @param updateReqVO 管理端参数配置创建/修改
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "修改参数配置")
    @PreAuthorize("@ss.hasPermission('infra:config:update')")
    public CommonResult<Boolean> updateConfig(@Valid @RequestBody ConfigSaveReqVO updateReqVO) {
        configService.updateConfig(updateReqVO);
        return success(true);
    }

    /**
     * 删除参数配置。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除参数配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('infra:config:delete')")
    public CommonResult<Boolean> deleteConfig(@RequestParam("id") Long id) {
        configService.deleteConfig(id);
        return success(true);
    }

    /**
     * 批量删除参数配置。
     *
     * @param ids 编号列表
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除参数配置")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('infra:config:delete')")
    public CommonResult<Boolean> deleteConfigList(@RequestParam("ids") List<Long> ids) {
        configService.deleteConfigList(ids);
        return success(true);
    }

    /**
     * 获取参数配置。
     *
     * @param id 编号
     * @return 参数配置
     * @since 1.0.0
     */
    @GetMapping(value = "/get")
    @Operation(summary = "获得参数配置")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('infra:config:query')")
    public CommonResult<ConfigRespVO> getConfig(@RequestParam("id") Long id) {
        return success(ConfigConvert.INSTANCE.convert(configService.getConfig(id)));
    }

    /**
     * 根据参数键名查询参数值。
     *
     * @param key 参数键
     * @return 查询结果，未匹配时响应数据为 null
     * @since 1.0.0
     */
    @GetMapping(value = "/get-value-by-key")
    @Operation(summary = "根据参数键名查询参数值", description = "不可见的配置，不允许返回给前端")
    @Parameter(name = "key", description = "参数键", required = true, example = "yunai.biz.username")
    public CommonResult<String> getConfigKey(@RequestParam("key") String key) {
        ConfigDO config = configService.getConfigByKey(key);
        if (config == null) {
            return success(null);
        }
        if (!config.getVisible()) {
            throw exception(ErrorCodeConstants.CONFIG_GET_VALUE_ERROR_IF_VISIBLE);
        }
        return success(config.getValue());
    }

    /**
     * 获取参数配置分页。
     *
     * @param pageReqVO 管理端参数配置分页
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获取参数配置分页")
    @PreAuthorize("@ss.hasPermission('infra:config:query')")
    public CommonResult<PageResult<ConfigRespVO>> getConfigPage(@Valid ConfigPageReqVO pageReqVO) {
        PageResult<ConfigDO> page = configService.getConfigPage(pageReqVO);
        return success(ConfigConvert.INSTANCE.convertPage(page));
    }

    /**
     * 导出参数配置。
     *
     * @param exportReqVO 管理端参数配置分页
     * @param response 用于写入响应头和响应内容的 HTTP 响应
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出参数配置")
    @PreAuthorize("@ss.hasPermission('infra:config:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportConfig(ConfigPageReqVO exportReqVO,
                             HttpServletResponse response) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ConfigDO> list = configService.getConfigPage(exportReqVO).getList();
        // 输出
        ExcelUtils.write(response, "参数配置.xls", "数据", ConfigRespVO.class,
                ConfigConvert.INSTANCE.convertList(list));
    }

}
