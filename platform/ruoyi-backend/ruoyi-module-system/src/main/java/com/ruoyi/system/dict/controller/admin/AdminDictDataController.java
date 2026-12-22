package com.ruoyi.system.dict.controller.admin;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.framework.apilog.core.annotation.ApiAccessLog;
import com.ruoyi.framework.excel.core.util.ExcelUtils;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.vo.data.DictDataPageReqVO;
import com.ruoyi.system.dict.model.vo.data.DictDataRespVO;
import com.ruoyi.system.dict.model.vo.data.DictDataSaveReqVO;
import com.ruoyi.system.dict.model.vo.data.DictDataSimpleRespVO;
import com.ruoyi.system.dict.service.DictCatalog;
import com.ruoyi.system.dict.service.DictDataService;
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

import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.common.util.collection.CollectionUtils.convertList;
import static com.ruoyi.framework.apilog.core.enums.OperateTypeEnum.EXPORT;

/**
 * 管理端字典数据接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - 字典数据")
@RestController("dictDataController")
@RequestMapping("/system/dict-data")
@Validated
public class AdminDictDataController {

    /**
     * 字典数据服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataService dictDataService;
    /** 用于区分标准编码和仅供回显的历史编码。 */
    @Resource
    private DictCatalog catalog;

    /**
     * 新增字典数据。
     *
     * @param createReqVO 管理端字典数据创建/修改
     * @return 包含新记录编号的成功响应
     * @since 1.0.0
     */
    @PostMapping("/create")
    @Operation(summary = "新增字典数据")
    @PreAuthorize("@ss.hasPermission('system:dict:create')")
    public CommonResult<Long> createDictData(@Valid @RequestBody DictDataSaveReqVO createReqVO) {
        Long dictDataId = dictDataService.createDictData(createReqVO);
        return success(dictDataId);
    }

    /**
     * 修改字典数据。
     *
     * @param updateReqVO 管理端字典数据创建/修改
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @PutMapping("/update")
    @Operation(summary = "修改字典数据")
    @PreAuthorize("@ss.hasPermission('system:dict:update')")
    public CommonResult<Boolean> updateDictData(@Valid @RequestBody DictDataSaveReqVO updateReqVO) {
        dictDataService.updateDictData(updateReqVO);
        return success(true);
    }

    /**
     * 删除字典数据。
     *
     * @param id 编号
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除字典数据")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:dict:delete')")
    public CommonResult<Boolean> deleteDictData(@RequestParam("id") Long id) {
        dictDataService.deleteDictData(id);
        return success(true);
    }

    /**
     * 批量删除字典数据。
     *
     * @param ids 编号列表
     * @return 操作完成时返回包含 true 的成功响应
     * @since 1.0.0
     */
    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除字典数据")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('system:dict:delete')")
    public CommonResult<Boolean> deleteDictDataList(@RequestParam("ids") List<Long> ids) {
        dictDataService.deleteDictDataList(ids);
        return success(true);
    }

    /**
     * 获取全部字典数据列表。
     *
     * @param includeDisabled 是否包括仅供回显的停用项，默认不包括
     * @param dictType 按类型读取，省略时加载当前租户全部字典
     * @return 管理端数据字典精简列表
     * @since 1.0.0
     */
    @GetMapping(value = {"/list-all-simple", "simple-list"})
    @Operation(summary = "获得全部字典数据列表", description = "一般用于管理后台缓存字典数据在本地")
    // 无需添加权限认证，因为前端全局都需要
    public CommonResult<List<DictDataSimpleRespVO>> getSimpleDictDataList(
            @RequestParam(value = "includeDisabled", defaultValue = "false") boolean includeDisabled,
            @RequestParam(value = "dictType", required = false) String dictType) {
        List<DictDataDO> list = dictDataService.getDictDataList(
                includeDisabled ? null : CommonStatusEnum.ENABLE.getStatus(), dictType);
        return success(BeanUtils.toBean(list, DictDataSimpleRespVO.class));
    }

    /**
     * 获取字典项分页，标准项同时返回当前展示版本。
     *
     * @param pageReqVO 管理端字典项筛选及分页条件
     * @return 当前页记录及满足条件的总记录数
     * @since 1.0.0
     */
    @GetMapping("/page")
    @Operation(summary = "获得字典项分页")
    @PreAuthorize("@ss.hasPermission('system:dict:query')")
    public CommonResult<PageResult<DictDataRespVO>> getDictTypePage(@Valid DictDataPageReqVO pageReqVO) {
        PageResult<DictDataDO> pageResult = dictDataService.getDictDataPage(pageReqVO);
        return success(new PageResult<>(convertList(pageResult.getList(), this::toResponse), pageResult.getTotal()));
    }

    /**
     * 查询字典数据详情。
     *
     * @param id 编号
     * @return 管理端字典数据信息
     * @since 1.0.0
     */
    @GetMapping(value = "/get")
    @Operation(summary = "查询字典数据详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('system:dict:query')")
    public CommonResult<DictDataRespVO> getDictData(@RequestParam("id") Long id) {
        DictDataDO dictData = dictDataService.getDictData(id);
        return success(toResponse(dictData));
    }

    /** 分页和详情按同一份标准定义识别编码，查不到租户记录时仍返回空详情。 */
    private DictDataRespVO toResponse(DictDataDO row) {
        if (row == null) {
            return null;
        }
        DictDataRespVO response = BeanUtils.toBean(row, DictDataRespVO.class);
        response.setStandard(catalog.isStandardItem(row.getDictType(), row.getValue()));
        if (response.getStandard()) {
            response.setDisplayVersion(DictCatalog.displayVersion(row));
        }
        return response;
    }

    /**
     * 导出字典数据。
     *
     * @param response 用于写入响应头和响应内容的 HTTP 响应
     * @param exportReqVO 管理端字典类型分页列表
     * @throws IOException 读写数据失败时抛出
     * @since 1.0.0
     */
    @GetMapping("/export-excel")
    @Operation(summary = "导出字典数据")
    @PreAuthorize("@ss.hasPermission('system:dict:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void export(HttpServletResponse response, @Valid DictDataPageReqVO exportReqVO) throws IOException {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DictDataDO> list = dictDataService.getDictDataPage(exportReqVO).getList();
        // 输出
        ExcelUtils.write(response, "字典数据.xls", "数据", DictDataRespVO.class,
                BeanUtils.toBean(list, DictDataRespVO.class));
    }

    /**
     * 按类型和编码保存当前租户的标准项展示差异。
     *
     * @param request 标准编码、完整展示配置及查询时的展示版本
     * @return 保存成功返回 true
     *
     * @since 1.0.0
     */
    @PutMapping("/display")
    @Operation(summary = "保存标准字典展示")
    @PreAuthorize("@ss.hasPermission('system:dict:update')")
    public CommonResult<Boolean> saveDisplay(@Valid @RequestBody DictDataSaveReqVO request) {
        dictDataService.saveDisplay(request);
        return success(true);
    }

    /**
     * 删除当前租户的展示差异，恢复枚举默认值。
     *
     * @param dictType 标准字典类型
     * @param value 标准编码
     * @param displayVersion 页面读取的展示版本，旧调用方可省略
     * @return 操作成功或已使用默认值时返回 true
     *
     * @since 1.0.0
     */
    @DeleteMapping("/display")
    @Operation(summary = "恢复标准字典展示")
    @PreAuthorize("@ss.hasPermission('system:dict:update')")
    public CommonResult<Boolean> resetDisplay(
            @RequestParam("dictType") String dictType, @RequestParam("value") String value,
            @RequestParam(value = "displayVersion", required = false) String displayVersion) {
        dictDataService.resetDisplay(dictType, value, displayVersion);
        return success(true);
    }

}
