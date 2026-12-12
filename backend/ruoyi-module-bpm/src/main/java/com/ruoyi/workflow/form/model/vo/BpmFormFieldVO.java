package com.ruoyi.workflow.form.model.vo;

import lombok.Data;

import java.util.List;

/**
 * 流程表单字段 VO。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Data
public class BpmFormFieldVO {

    /**
     * 字段类型。
     *
     * @since 1.0.0
     */
    private String type;
    /**
     * 字段标识。
     *
     * @since 1.0.0
     */
    private String field;
    /**
     * 字段标题。
     *
     * @since 1.0.0
     */
    private String title;
    /**
     * 子表单字段（处理布局组件）
     *
     * @since 1.0.0
     */
    private List<BpmFormFieldVO> children;

}
