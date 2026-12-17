package com.ruoyi.framework.apilog.core.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 操作日志的操作类型。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
@DictEnum(type = "infra_operate_type", name = "操作类型",
        code = "type")
public enum OperateTypeEnum {

    /**
     * 查询。
     *
     * @since 1.0.0
     */
    @DictItem(label = "查询", color = "info", sort = 1)
    GET(1),
    /**
     * 新增。
     *
     * @since 1.0.0
     */
    @DictItem(label = "新增", color = "primary", sort = 2)
    CREATE(2),
    /**
     * 修改。
     *
     * @since 1.0.0
     */
    @DictItem(label = "修改", color = "warning", sort = 3)
    UPDATE(3),
    /**
     * 删除。
     *
     * @since 1.0.0
     */
    @DictItem(label = "删除", color = "danger", sort = 4)
    DELETE(4),
    /**
     * 导出。
     *
     * @since 1.0.0
     */
    @DictItem(label = "导出", color = "default", sort = 5)
    EXPORT(5),
    /**
     * 导入。
     *
     * @since 1.0.0
     */
    @DictItem(label = "导入", color = "default", sort = 6)
    IMPORT(6),
    /**
     * 其它。
     * <p>
     * 在无法归类时，可以选择使用其它。因为还有操作名可以进一步标识
     *
     * @since 1.0.0
     */
    @DictItem(label = "其它", color = "default", sort = 0)
    OTHER(0);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
