package com.ruoyi.system.dict.controller.app;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.dict.model.vo.AppDictDataRespVO;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.service.DictDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

import static com.ruoyi.common.model.CommonResult.success;

/**
 * 应用端字典数据接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "用户 App - 字典数据")
@RestController("appDictDataController")
@RequestMapping("/system/dict-data")
@Validated
public class AppDictDataController {

    /**
     * 字典数据服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private DictDataService dictDataService;

    /**
     * 根据字典类型查询字典数据信息。
     *
     * @param type 字典类型
     * @return 应用端字典数据信息 列表
     * @since 1.0.0
     */
    @GetMapping("/type")
    @Operation(summary = "根据字典类型查询字典数据信息")
    @Parameter(name = "type", description = "字典类型", required = true, example = "common_status")
    @PermitAll
    public CommonResult<List<AppDictDataRespVO>> getDictDataListByType(@RequestParam("type") String type) {
        List<DictDataDO> list = dictDataService.getDictDataList(
                CommonStatusEnum.ENABLE.getStatus(), type);
        return success(BeanUtils.toBean(list, AppDictDataRespVO.class));
    }

}
