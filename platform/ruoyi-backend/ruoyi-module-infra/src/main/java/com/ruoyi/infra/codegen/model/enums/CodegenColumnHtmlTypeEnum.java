package com.ruoyi.infra.codegen.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 代码生成器的字段 HTML 展示枚举。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@AllArgsConstructor
@Getter
public enum CodegenColumnHtmlTypeEnum {

    /**
     * 文本框。
     *
     * @since 1.0.0
     */
    INPUT("input"),
    /**
     * 文本域。
     *
     * @since 1.0.0
     */
    TEXTAREA("textarea"),
    /**
     * 下拉框。
     *
     * @since 1.0.0
     */
    SELECT("select"),
    /**
     * 单选框。
     *
     * @since 1.0.0
     */
    RADIO("radio"),
    /**
     * 复选框。
     *
     * @since 1.0.0
     */
    CHECKBOX("checkbox"),
    /**
     * 日期控件。
     *
     * @since 1.0.0
     */
    DATETIME("datetime"),
    /**
     * 上传图片。
     *
     * @since 1.0.0
     */
    IMAGE_UPLOAD("imageUpload"),
    /**
     * 上传文件。
     *
     * @since 1.0.0
     */
    FILE_UPLOAD("fileUpload"),
    /**
     * 富文本控件。
     *
     * @since 1.0.0
     */
    EDITOR("editor"),
    ;

    /**
     * 条件。
     *
     * @since 1.0.0
     */
    private final String type;

}
