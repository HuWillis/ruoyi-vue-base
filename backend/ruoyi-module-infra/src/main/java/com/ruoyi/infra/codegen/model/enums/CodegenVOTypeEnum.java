package com.ruoyi.infra.codegen.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 代码生成的 VO 类型枚举。
 * <p>
 * 目前的作用：Controller 新增、修改、响应时，使用 VO 还是 DO
 * 注意：不包括 Controller 的分页参数！
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum CodegenVOTypeEnum {

    /**
     * 视图对象。
     *
     * @since 1.0.0
     */
    VO(10, "VO"),
    /**
     * 数据对象。
     *
     * @since 1.0.0
     */
    DO(20, "DO");

    /**
     * 场景。
     *
     * @since 1.0.0
     */
    private final Integer type;
    /**
     * 场景名。
     *
     * @since 1.0.0
     */
    private final String name;

}
