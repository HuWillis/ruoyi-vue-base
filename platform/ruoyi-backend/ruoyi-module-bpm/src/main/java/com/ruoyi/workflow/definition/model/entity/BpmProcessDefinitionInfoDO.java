package com.ruoyi.workflow.definition.model.entity;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.workflow.category.model.entity.BpmCategoryDO;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;

import com.ruoyi.framework.tenant.core.db.TenantBaseDO;
import com.ruoyi.framework.mybatis.core.type.LongListTypeHandler;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import com.ruoyi.workflow.model.enums.BpmAutoApproveTypeEnum;
import com.ruoyi.workflow.model.enums.BpmModelFormTypeEnum;
import com.ruoyi.workflow.model.enums.BpmModelTypeEnum;
import com.ruoyi.system.user.api.dto.AdminUserRespDTO;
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
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ProcessDefinition;

import java.util.List;

/**
 * BPM 流程定义的扩展信息，映射表 {@code bpm_process_definition_info}。
 * <p>
 * 主要解决 Flowable {@link org.flowable.engine.repository.ProcessDefinition} 不支持拓展字段，所以新建该表
 *
 * @author HuWillis
 * @since 1.0.0
 */
@TableName(value = "bpm_process_definition_info", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BpmProcessDefinitionInfoDO extends TenantBaseDO {

    /**
     * 编号。
     *
     * @since 1.0.0
     */
    @TableId(value = "process_definition_info_id", type = IdType.ASSIGN_ID)
    @Alias("id")
    @JsonProperty("id")
    private Long processDefinitionInfoId;
    /**
     * 流程定义的编号。
     * <p>
     * 关联 {@link ProcessDefinition#getId()} 属性
     *
     * @since 1.0.0
     */
    private String processDefinitionId;
    /**
     * 流程模型的编号。
     * <p>
     * 关联 {@link Model#getId()} 属性
     *
     * @since 1.0.0
     */
    private String modelId;
    /**
     * 流程模型的类型。
     * <p>
     * 枚举 {@link BpmModelTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer modelType;

    /**
     * 流程分类的编码。
     * <p>
     * 关联 {@link BpmCategoryDO#getCode()}
     * <p>
     * 为什么要存储？原因是，{@link ProcessDefinition#getCategory()} 无法设置
     *
     * @since 1.0.0
     */
    private String category;
    /**
     * 图标。
     *
     * @since 1.0.0
     */
    private String icon;
    /**
     * 描述。
     *
     * @since 1.0.0
     */
    private String description;

    /**
     * 表单类型。
     * <p>
     * 枚举 {@link BpmModelFormTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer formType;
    /**
     * 动态表单编号。
     * <p>
     * 在表单类型为 {@link BpmModelFormTypeEnum#NORMAL} 时
     * <p>
     * 关联 {@link BpmFormDO#getFormId()}
     *
     * @since 1.0.0
     */
    private Long formId;
    /**
     * 表单的配置。
     * <p>
     * 在表单类型为 {@link BpmModelFormTypeEnum#NORMAL} 时
     * <p>
     * 冗余 {@link BpmFormDO#getConf()}
     *
     * @since 1.0.0
     */
    private String formConf;
    /**
     * 表单项的数组。
     * <p>
     * 在表单类型为 {@link BpmModelFormTypeEnum#NORMAL} 时
     * <p>
     * 冗余 {@link BpmFormDO#getFields()}
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> formFields;
    /**
     * 自定义表单的提交路径，使用 Vue 的路由地址。
     * <p>
     * 在表单类型为 {@link BpmModelFormTypeEnum#CUSTOM} 时
     *
     * @since 1.0.0
     */
    private String formCustomCreatePath;
    /**
     * 自定义表单的查看路径，使用 Vue 的路由地址。
     * <p>
     * 在表单类型为 {@link BpmModelFormTypeEnum#CUSTOM} 时
     *
     * @since 1.0.0
     */
    private String formCustomViewPath;

    /**
     * SIMPLE 设计器模型数据 json 格式。
     * <p>
     * 目的：当使用仿钉钉设计器时。流程模型发布的时候，需要保存流程模型设计器的快照数据。
     *
     * @since 1.0.0
     */
    private String simpleModel;
    /**
     * 是否可见。
     * <p>
     * 目的：如果 false 不可见，则不展示在“发起流程”的列表里
     *
     * @since 1.0.0
     */
    private Boolean visible;
    /**
     * 排序值。
     *
     * @since 1.0.0
     */
    private Long sort;

    /**
     * 可发起用户编号数组。
     * <p>
     * 关联 {@link AdminUserRespDTO#getId()} 字段的数组
     * <p>
     * 如果为空，则表示“全部可以发起”！
     * <p>
     * 它和 {@link #visible} 的区别在于：
     * 1. {@link #visible} 只是决定是否可见。即使不可见，还是可以发起
     * 2. startUserIds 决定某个用户是否可以发起。如果该用户不可发起，则他也是不可见的
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = LongListTypeHandler.class) // 为了可以使用 find_in_set 进行过滤
    private List<Long> startUserIds;

    /**
     * 可发起部门编号数组。
     * <p>
     * 关联 {@link AdminUserRespDTO#getDeptId()} 字段的数组
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> startDeptIds;

    /**
     * 可管理用户编号数组。
     * <p>
     * 关联 {@link AdminUserRespDTO#getId()} 字段的数组
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = LongListTypeHandler.class) // 为了可以使用 find_in_set 进行过滤
    private List<Long> managerUserIds;

    /**
     * 是否允许撤销审批中的申请。
     *
     * @since 1.0.0
     */
    private Boolean allowCancelRunningProcess;

    /**
     * 是否允许审批人撤回任务。
     *
     * @since 1.0.0
     */
    private Boolean allowWithdrawTask;

    /**
     * 流程 ID 规则。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private BpmModelMetaInfoVO.ProcessIdRule processIdRule;

    /**
     * 自动去重类型。
     * <p>
     * 枚举 {@link BpmAutoApproveTypeEnum}
     *
     * @since 1.0.0
     */
    private Integer autoApprovalType;

    /**
     * 标题设置。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private BpmModelMetaInfoVO.TitleSetting titleSetting;
    /**
     * 摘要设置。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private BpmModelMetaInfoVO.SummarySetting summarySetting;

    /**
     * 流程前置通知设置。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private BpmModelMetaInfoVO.HttpRequestSetting processBeforeTriggerSetting;
    /**
     * 流程后置通知设置。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private BpmModelMetaInfoVO.HttpRequestSetting processAfterTriggerSetting;

    /**
     * 任务前置通知设置。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private BpmModelMetaInfoVO.HttpRequestSetting taskBeforeTriggerSetting;

    /**
     * 任务后置通知设置。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private BpmModelMetaInfoVO.HttpRequestSetting taskAfterTriggerSetting;

    /**
     * 自定义打印模板设置。
     *
     * @since 1.0.0
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private BpmModelMetaInfoVO.PrintTemplateSetting printTemplateSetting;

}
