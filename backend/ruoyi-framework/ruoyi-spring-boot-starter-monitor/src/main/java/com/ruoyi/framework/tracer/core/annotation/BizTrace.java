package com.ruoyi.framework.tracer.core.annotation;

import java.lang.annotation.*;

/**
 * 打印业务编号 / 业务类型注解。
 * <p>
 * 使用时，需要设置 SkyWalking OAP Server 的 application.yaml 配置文件，修改 SW_SEARCHABLE_TAG_KEYS 配置项，
 * 增加 biz.type 和 biz.id 两值，然后重启 SkyWalking OAP Server 服务器。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface BizTrace {

    /**
     * 业务编号 tag 名。
     *
     * @since 1.0.0
     */
    String ID_TAG = "biz.id";
    /**
     * 业务类型 tag 名。
     *
     * @since 1.0.0
     */
    String TYPE_TAG = "biz.type";

    /**
     * 指定链路中记录的操作名称。
     *
     * @return 操作名
     * @since 1.0.0
     */
    String operationName() default "";

    /**
     * 指定标识值。
     *
     * @return 业务编号
     * @since 1.0.0
     */
    String id();

    /**
     * 指定处理类型。
     *
     * @return 业务类型
     * @since 1.0.0
     */
    String type();

}
