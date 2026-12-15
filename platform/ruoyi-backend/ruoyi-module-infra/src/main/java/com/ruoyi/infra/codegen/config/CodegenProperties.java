package com.ruoyi.infra.codegen.config;

import com.ruoyi.infra.codegen.model.enums.CodegenFrontTypeEnum;
import com.ruoyi.infra.codegen.model.enums.CodegenVOTypeEnum;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.Collection;

/**
 * 配置生成代码的包名与默认生成选项，绑定配置前缀 {@code ruoyi.codegen}。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "ruoyi.codegen")
@Validated
@Data
public class CodegenProperties {

    /**
     * 生成的 Java 代码的基础包。
     *
     * @since 1.0.0
     */
    @NotNull(message = "Java 代码的基础包不能为空")
    private String basePackage;

    /**
     * 数据库名数组。
     *
     * @since 1.0.0
     */
    @NotEmpty(message = "数据库不能为空")
    private Collection<String> dbSchemas;

    /**
     * 代码生成的前端类型（默认）
     * <p>
     * 枚举 {@link CodegenFrontTypeEnum#getType()}
     *
     * @since 1.0.0
     */
    @NotNull(message = "代码生成的前端类型不能为空")
    private Integer frontType;

    /**
     * 代码生成的 VO 类型。
     * <p>
     * 枚举 {@link CodegenVOTypeEnum#getType()}
     *
     * @since 1.0.0
     */
    @NotNull(message = "代码生成的 VO 类型不能为空")
    private Integer voType;

    /**
     * 是否生成批量删除接口。
     *
     * @since 1.0.0
     */
    @NotNull(message = "是否生成批量删除接口不能为空")
    private Boolean deleteBatchEnable;

    /**
     * 是否生成单元测试。
     *
     * @since 1.0.0
     */
    @NotNull(message = "是否生成单元测试不能为空")
    private Boolean unitTestEnable;

    /**
     * 是否生成 Excel 导入接口。
     *
     * @since 1.0.0
     */
    @NotNull(message = "是否生成 Excel 导入接口不能为空")
    private Boolean importEnable;

}
