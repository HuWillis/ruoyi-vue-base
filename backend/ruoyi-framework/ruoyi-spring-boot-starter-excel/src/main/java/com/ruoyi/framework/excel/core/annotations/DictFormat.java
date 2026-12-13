package com.ruoyi.framework.excel.core.annotations;

import java.lang.annotation.*;

/**
 * 字典格式化。
 * <p>
 * 实现将字典数据的值，格式化成字典数据的标签
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface DictFormat {

    /**
     * 例如，SysDictTypeConstants、InfDictTypeConstants。
     *
     * @return 字典类型
     * @since 1.0.0
     */
    String value();

}
