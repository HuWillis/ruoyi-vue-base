package com.ruoyi.workflow.form.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Bpm 表单的 Field 表单项 Response DTO。
 * <p>
 * 字段的定义，可见 <a href="https://github.com/JakHuang/form-generator/issues/46">JakHuang/form-generator #46</a> 文档
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class BpmFormFieldRespDTO {

    /**
     * 表单标题。
     *
     * @since 1.0.0
     */
    private String label;
    /**
     * 表单字段的属性名，可自定义。
     *
     * @since 1.0.0
     */
    @JsonProperty(value = "vModel")
    private String vModel;

}
