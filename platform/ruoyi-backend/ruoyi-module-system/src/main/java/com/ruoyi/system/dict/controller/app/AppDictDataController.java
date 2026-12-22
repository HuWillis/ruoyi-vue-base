package com.ruoyi.system.dict.controller.app;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.vo.AppDictDataRespVO;
import com.ruoyi.system.dict.service.DictDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

import static com.ruoyi.common.exception.enums.GlobalErrorCodeConstants.UNAUTHORIZED;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.invalidParamException;
import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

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

    /** 仅精确匹配配置的类型。默认空集合，匿名用户不可查询。 */
    @Value("${ruoyi.dict.anonymous-types:}")
    private Set<String> anonymousTypes;

    /**
     * 仅返回指定类型的启用项，匿名访问需要显式开放。
     *
     * @param type 字典类型
     * @return 应用端字典数据信息 列表
     * @since 1.0.0
     */
    @GetMapping("/type")
    @Operation(summary = "按类型查询启用的字典项", description = "默认要求登录，匿名查询仅限配置的类型")
    @Parameter(name = "type", description = "字典类型", required = true, example = "common_status")
    @PermitAll // 允许请求进入方法，按类型检查匿名访问范围。
    public CommonResult<List<AppDictDataRespVO>> getDictDataListByType(@RequestParam("type") String type) {
        // 与字典服务共用空白判定，防止按类型查询退化成全量列表。
        if (StrUtil.isBlank(type)) {
            throw invalidParamException("字典类型不能为空");
        }
        boolean anonymous = getLoginUserId() == null;
        if (anonymous && !anonymousTypes.contains(type)) {
            throw exception(UNAUTHORIZED);
        }
        List<DictDataDO> list = dictDataService.getDictDataList(
                CommonStatusEnum.ENABLE.getStatus(), type);
        // 数据库排序规则可能忽略大小写或重音，匿名响应仍按实际编码精确匹配。
        if (anonymous) {
            list.removeIf(row -> !type.equals(row.getDictType()));
        }
        return success(BeanUtils.toBean(list, AppDictDataRespVO.class));
    }

}
