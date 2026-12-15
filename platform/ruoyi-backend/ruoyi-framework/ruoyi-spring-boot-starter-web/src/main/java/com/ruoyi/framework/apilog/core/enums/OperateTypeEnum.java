package com.ruoyi.framework.apilog.core.enums;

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
public enum OperateTypeEnum {

    /**
     * 查询。
     *
     * @since 1.0.0
     */
    GET(1),
    /**
     * 新增。
     *
     * @since 1.0.0
     */
    CREATE(2),
    /**
     * 修改。
     *
     * @since 1.0.0
     */
    UPDATE(3),
    /**
     * 删除。
     *
     * @since 1.0.0
     */
    DELETE(4),
    /**
     * 导出。
     *
     * @since 1.0.0
     */
    EXPORT(5),
    /**
     * 导入。
     *
     * @since 1.0.0
     */
    IMPORT(6),
    /**
     * 其它。
     * <p>
     * 在无法归类时，可以选择使用其它。因为还有操作名可以进一步标识
     *
     * @since 1.0.0
     */
    OTHER(0);

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
