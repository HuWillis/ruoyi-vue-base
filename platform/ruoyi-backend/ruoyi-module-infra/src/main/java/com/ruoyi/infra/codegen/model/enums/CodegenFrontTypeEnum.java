package com.ruoyi.infra.codegen.model.enums;

import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 代码生成的前端类型枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
@DictEnum(type = "infra_codegen_front_type", name = "代码生成的前端类型",
        code = "type")
public enum CodegenFrontTypeEnum {

    /**
     * Vue2 Element UI 标准模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Vue2 Element UI 标准模版", sort = 10)
    VUE2_ELEMENT_UI(10),

    /**
     * Vue3 Element Plus 标准模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Vue3 Element Plus 标准模版", sort = 20)
    VUE3_ELEMENT_PLUS(20),

    /**
     * Vue3 VBEN2 + ANTD + Schema 模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Vben2.0 Ant Design Schema 模版", sort = 30, selectable = false)
    VUE3_VBEN2_ANTD_SCHEMA(30),

    /**
     * Vue3 VBEN5 + ANTD + schema 模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Vben5.0 Ant Design Schema 模版", sort = 40)
    VUE3_VBEN5_ANTD_SCHEMA(40),
    /**
     * Vue3 VBEN5 + ANTD 标准模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Vben5.0 Ant Design 标准模版", sort = 41)
    VUE3_VBEN5_ANTD_GENERAL(41),

    /**
     * Vue3 VBEN5 + Antdv Next + schema 模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Vben5.0 Antdv Next Schema 模版", sort = 42)
    VUE3_VBEN5_ANTDV_NEXT_SCHEMA(42),
    /**
     * Vue3 VBEN5 + Antdv Next 标准模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Vben5.0 Antdv Next 标准模版", sort = 43)
    VUE3_VBEN5_ANTDV_NEXT_GENERAL(43),

    /**
     * Vue3 VBEN5 + EP + schema 模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Vben5.0 Element Plus Schema 模版", sort = 50)
    VUE3_VBEN5_EP_SCHEMA(50),
    /**
     * Vue3 VBEN5 + EP 标准模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Vben5.0 Element Plus 标准模版", sort = 51)
    VUE3_VBEN5_EP_GENERAL(51),

    /**
     * Vue3 Admin + Uniapp + WOT 标准模版。
     *
     * @since 1.0.0
     */
    @DictItem(label = "Admin Uniapp 移动端", sort = 60)
    VUE3_ADMIN_UNIAPP_WOT(60),
    ;

    /**
     * 类型。
     *
     * @since 1.0.0
     */
    private final Integer type;

}
