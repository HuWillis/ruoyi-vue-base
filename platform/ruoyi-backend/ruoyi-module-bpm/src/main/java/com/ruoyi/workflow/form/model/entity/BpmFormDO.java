package com.ruoyi.workflow.form.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * BPM 工作流的表单定义，映射表 {@code bpm_form}。
 * <p>
 * 用于工作流的申请表单，需要动态配置的场景
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "bpm_form", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmFormDO extends TenantBaseDO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "form_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long formId;
    /**
     * 表单名。
     *
     * @since 1.0.0
     */
    private String name;
    /**
     * 状态。
     *
     * @since 1.0.0
     */
    private Integer status;
    /**
     * 表单的配置。
     *
     * @since 1.0.0
     */
    private String conf;
    /**
     * 表单项的数组。
     * <p>
     * 目前直接将 <a href="https://github.com/JakHuang/form-generator">JakHuang/form-generator</a> 生成的 JSON 串，直接保存
     * 定义：<a href="https://github.com/JakHuang/form-generator/issues/46">JakHuang/form-generator #46</a>
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> fields;
    /**
     * 备注。
     *
     * @since 1.0.0
     */
    private String remark;

}
