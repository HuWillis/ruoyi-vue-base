package com.ruoyi.infra.codegen.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import static cn.hutool.core.util.ArrayUtil.*;

/**
 * 代码生成的场景枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum CodegenSceneEnum {

    /**
     * 管理后台。
     *
     * @since 1.0.0
     */
    ADMIN(1, "管理后台", "admin", ""),
    /**
     * 用户 APP。
     *
     * @since 1.0.0
     */
    APP(2, "用户 APP", "app", "App");

    /**
     * 场景。
     *
     * @since 1.0.0
     */
    private final Integer scene;
    /**
     * 场景名。
     *
     * @since 1.0.0
     */
    private final String name;
    /**
     * 基础包名。
     *
     * @since 1.0.0
     */
    private final String basePackage;
    /**
     * Controller 和 VO 类的前缀。
     *
     * @since 1.0.0
     */
    private final String prefixClass;

    /**
     * 查找与给定值对应的枚举项。
     *
     * @param scene 发送场景
     * @return 代码生成的场景枚举
     * @since 1.0.0
     */
    public static CodegenSceneEnum valueOf(Integer scene) {
        return firstMatch(sceneEnum -> sceneEnum.getScene().equals(scene), values());
    }

}
