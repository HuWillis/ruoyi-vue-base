package com.ruoyi.framework.datasource.core.enums;

/**
 * 对应于多数据源中不同数据源配置。
 * <p>
 * 通过在方法上，使用 {@link com.baomidou.dynamic.datasource.annotation.DS} 注解，设置使用的数据源。
 * 注意，默认是 {@link #MASTER} 数据源
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface DataSourceEnum {

    /**
     * 主库，推荐使用 {@link com.baomidou.dynamic.datasource.annotation.Master} 注解。
     *
     * @since 1.0.0
     */
    String MASTER = "master";
    /**
     * 从库，推荐使用 {@link com.baomidou.dynamic.datasource.annotation.Slave} 注解。
     *
     * @since 1.0.0
     */
    String SLAVE = "slave";

}
