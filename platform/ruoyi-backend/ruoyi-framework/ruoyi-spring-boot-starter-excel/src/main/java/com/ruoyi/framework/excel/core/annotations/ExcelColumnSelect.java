package com.ruoyi.framework.excel.core.annotations;

import java.lang.annotation.*;

/**
 * 给 Excel 列添加下拉选择数据。
 * <p>
 * 其中 {@link #dictType()} 和 {@link #functionName()} 二选一
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface ExcelColumnSelect {

    /**
     * 指定转换时查询的字典类型。
     *
     * @return 字典类型
     * @since 1.0.0
     */
    String dictType() default "";

    /**
     * 指定调用的函数名称。
     *
     * @return 获取下拉数据源的方法名称
     * @since 1.0.0
     */
    String functionName() default "";

}
