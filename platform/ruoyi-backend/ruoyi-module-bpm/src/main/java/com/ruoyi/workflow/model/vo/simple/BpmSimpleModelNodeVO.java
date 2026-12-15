package com.ruoyi.workflow.model.vo.simple;

import com.ruoyi.common.core.KeyValue;
import com.ruoyi.common.validation.InEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskTimeoutHandlerTypeEnum;
import com.ruoyi.workflow.model.enums.BpmChildProcessStartUserEmptyTypeEnum;
import com.ruoyi.workflow.model.enums.BpmChildProcessMultiInstanceSourceTypeEnum;
import com.ruoyi.workflow.model.enums.BpmSimpleModelNodeTypeEnum;
import com.ruoyi.workflow.model.enums.BpmReturnApproveModeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskRejectHandlerTypeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskAssignEmptyHandlerTypeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskApproveTypeEnum;
import com.ruoyi.workflow.model.enums.BpmOperationButtonTypeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskAssignStartUserHandlerTypeEnum;
import com.ruoyi.workflow.model.enums.BpmChildProcessStartUserTypeEnum;
import com.ruoyi.workflow.model.enums.BpmSimpleModeConditionTypeEnum;
import com.ruoyi.workflow.model.enums.BpmHttpRequestParamTypeEnum;
import com.ruoyi.workflow.model.enums.BpmDelayTimerTypeEnum;
import com.ruoyi.workflow.model.enums.BpmUserTaskApproveMethodEnum;
import com.ruoyi.workflow.model.enums.BpmTriggerTypeEnum;
import com.ruoyi.workflow.engine.enums.BpmTaskCandidateStrategyEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.flowable.bpmn.model.IOParameter;
import org.hibernate.validator.constraints.URL;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 管理端仿钉钉流程设计模型节点。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Schema(description = "管理后台 - 仿钉钉流程设计模型节点 VO")
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BpmSimpleModelNodeVO {

    /**
     * 模型节点编号。
     *
     * @since 1.0.0
     */
    @Schema(description = "模型节点编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "StartEvent_1")
    @NotEmpty(message = "模型节点编号不能为空")
    private String id;

    /**
     * 模型节点类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "模型节点类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "模型节点类型不能为空")
    @InEnum(BpmSimpleModelNodeTypeEnum.class)
    private Integer type;

    /**
     * 模型节点名称。
     *
     * @since 1.0.0
     */
    @Schema(description = "模型节点名称", example = "领导审批")
    private String name;

    /**
     * 节点展示内容。
     *
     * @since 1.0.0
     */
    @Schema(description = "节点展示内容", example = "指定成员: 芋道源码")
    private String showText;

    /**
     * 子节点。
     *
     * @since 1.0.0
     */
    @Schema(description = "子节点")
    private BpmSimpleModelNodeVO childNode; // 补充说明：在该模型下，子节点有且仅有一个，不会有多个

    /**
     * 候选人策略。
     *
     * @since 1.0.0
     */
    @Schema(description = "候选人策略", example = "30")
    @InEnum(BpmTaskCandidateStrategyEnum.class)
    private Integer candidateStrategy; // 用于审批，抄送节点

    /**
     * 候选人参数。
     *
     * @since 1.0.0
     */
    @Schema(description = "候选人参数")
    private String candidateParam; // 用于审批，抄送节点

    /**
     * 审批节点类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "审批节点类型", example = "1")
    @InEnum(BpmUserTaskApproveTypeEnum.class)
    private Integer approveType; // 用于审批节点

    /**
     * 多人审批方式。
     *
     * @since 1.0.0
     */
    @Schema(description = "多人审批方式", example = "1")
    @InEnum(BpmUserTaskApproveMethodEnum.class)
    private Integer approveMethod; // 用于审批节点

    /**
     * 审批通过比例。
     *
     * @since 1.0.0
     */
    @Schema(description = "通过比例", example = "100")
    private Integer approveRatio; // 通过比例，当多人审批方式为：多人会签(按通过比例) 需要设置

    /**
     * 表单权限。
     *
     * @since 1.0.0
     */
    @Schema(description = "表单权限", example = "[]")
    private List<Map<String, String>> fieldsPermission;

    /**
     * 操作按钮设置。
     *
     * @since 1.0.0
     */
    @Schema(description = "操作按钮设置", example = "[]")
    @Valid // 补充说明：子节点 childNode 等未级联校验，保存时由 BpmModelServiceImpl 遍历所有节点的按钮校验
    private List<OperationButtonSetting> buttonsSetting;  // 用于审批节点

    /**
     * 是否需要签名。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否需要签名", example = "false")
    private Boolean signEnable;

    /**
     * 是否填写审批意见。
     *
     * @since 1.0.0
     */
    @Schema(description = "是否填写审批意见", example = "false")
    private Boolean reasonRequire;

    /**
     * 跳过表达式。
     *
     * @since 1.0.0
     */
    @Schema(description = "跳过表达式", example = "{true}")
    private String skipExpression;  // 用于审批节点

    /**
     * 审批节点拒绝处理。
     *
     * @since 1.0.0
     */
    private RejectHandler rejectHandler;

    /**
     * 退回后的审批方式。
     *
     * @since 1.0.0
     */
    @Schema(description = "退回后的审批方式", example = "1") // 用于审批节点，参见 BpmReturnApproveModeEnum 枚举
    @InEnum(BpmReturnApproveModeEnum.class)
    private Integer returnApproveMode;

    /**
     * 审批节点超时处理。
     *
     * @since 1.0.0
     */
    private TimeoutHandler timeoutHandler;

    /**
     * 审批节点的审批人与发起人相同时，对应的处理类型。
     *
     * @since 1.0.0
     */
    @Schema(description = "审批节点的审批人与发起人相同时，对应的处理类型", example = "1")
    @InEnum(BpmUserTaskAssignStartUserHandlerTypeEnum.class)
    private Integer assignStartUserHandlerType;

    /**
     * 空处理策略。
     *
     * @since 1.0.0
     */
    private AssignEmptyHandler assignEmptyHandler;

    /**
     * 创建任务监听器。
     *
     * @since 1.0.0
     */
    private ListenerHandler taskCreateListener;
    /**
     * 指派任务监听器。
     *
     * @since 1.0.0
     */
    private ListenerHandler taskAssignListener;
    /**
     * 完成任务监听器。
     *
     * @since 1.0.0
     */
    private ListenerHandler taskCompleteListener;

    /**
     * 延迟器设置。
     *
     * @since 1.0.0
     */
    @Schema(description = "延迟器设置", example = "{}")
    private DelaySetting delaySetting;

    /**
     * 条件节点。
     *
     * @since 1.0.0
     */
    @Schema(description = "条件节点")
    private List<BpmSimpleModelNodeVO> conditionNodes; // 补充说明：有且仅有条件、并行、包容分支会使用

    /**
     * 条件节点设置。
     *
     * @since 1.0.0
     */
    private ConditionSetting conditionSetting; // 仅用于条件节点 BpmSimpleModelNodeTypeEnum.CONDITION_NODE

    /**
     * 路由分支组。
     *
     * @since 1.0.0
     */
    @Schema(description = "路由分支组", example = "[]")
    private List<RouterSetting> routerGroups;

    /**
     * 路由分支默认分支 ID。
     *
     * @since 1.0.0
     */
    @Schema(description = "路由分支默认分支 ID", example = "Flow_xxx", hidden = true) // 由后端生成（不从前端传递），所以 hidden = true
    @JsonIgnore
    private String routerDefaultFlowId; // 仅用于路由分支节点 BpmSimpleModelNodeType.ROUTER_BRANCH_NODE

    /**
     * 触发器节点设置。
     *
     * @since 1.0.0
     */
    private TriggerSetting triggerSetting;

    /**
     * 附加节点 Id。
     *
     * @since 1.0.0
     */
    @Schema(description = "附加节点 Id", example = "UserTask_xxx", hidden = true) // 由后端生成（不从前端传递），所以 hidden = true
    @JsonIgnore
    private String attachNodeId; // 目前用于触发器节点（HTTP 回调）。需要 UserTask 和 ReceiveTask（附加节点) 来完成

    /**
     * 子流程设置。
     *
     * @since 1.0.0
     */
    private ChildProcessSetting childProcessSetting;

    /**
     * 任务监听器。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "任务监听器")
    @Valid
    @Data
    public static class ListenerHandler {

        /**
         * 启用开关。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否开启任务监听器", example = "false")
        @NotNull(message = "是否开启任务监听器不能为空")
        private Boolean enable;

        /**
         * 路径。
         *
         * @since 1.0.0
         */
        @Schema(description = "请求路径", example = "http://xxxxx")
        private String path;

        /**
         * 请求头。
         *
         * @since 1.0.0
         */
        @Schema(description = "请求头", example = "[]")
        private List<HttpRequestParam> header;

        /**
         * 请求体。
         *
         * @since 1.0.0
         */
        @Schema(description = "请求体", example = "[]")
        private List<HttpRequestParam> body;

    }

    /**
     * HTTP 请求参数设置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "HTTP 请求参数设置")
    @Data
    public static class HttpRequestParam {

        /**
         * 值类型。
         *
         * @since 1.0.0
         */
        @Schema(description = "值类型", example = "1")
        @InEnum(BpmHttpRequestParamTypeEnum.class)
        @NotNull(message = "值类型不能为空")
        private Integer type;

        /**
         * 键。
         *
         * @since 1.0.0
         */
        @Schema(description = "键", example = "xxx")
        @NotEmpty(message = "键不能为空")
        private String key;

        /**
         * 值。
         *
         * @since 1.0.0
         */
        @Schema(description = "值", example = "xxx")
        @NotEmpty(message = "值不能为空")
        private String value;

    }

    /**
     * 审批节点拒绝处理策略。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "审批节点拒绝处理策略")
    @Data
    public static class RejectHandler {

        /**
         * 拒绝处理类型。
         *
         * @since 1.0.0
         */
        @Schema(description = "拒绝处理类型", example = "1")
        @InEnum(BpmUserTaskRejectHandlerTypeEnum.class)
        private Integer type;

        /**
         * 任务拒绝后驳回的节点 Id。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务拒绝后驳回的节点 Id", example = "Activity_1")
        private String returnNodeId;
    }

    /**
     * 审批节点超时处理策略。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "审批节点超时处理策略")
    @Valid
    @Data
    public static class TimeoutHandler {

        /**
         * 启用开关。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否开启超时处理", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
        @NotNull(message = "是否开启超时处理不能为空")
        private Boolean enable;

        /**
         * 任务超时未处理的行为。
         *
         * @since 1.0.0
         */
        @Schema(description = "任务超时未处理的行为", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "任务超时未处理的行为不能为空")
        @InEnum(BpmUserTaskTimeoutHandlerTypeEnum.class)
        private Integer type;

        /**
         * 超时时间。
         *
         * @since 1.0.0
         */
        @Schema(description = "超时时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "PT6H")
        @NotEmpty(message = "超时时间不能为空")
        private String timeDuration;

        /**
         * 最大提醒次数。
         *
         * @since 1.0.0
         */
        @Schema(description = "最大提醒次数", example = "1")
        private Integer maxRemindCount;

        /**
         * 目标跳转节点编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "超时自动跳转的目标节点 Id。执行动作是自动跳转时，必填", example = "Activity_2")
        private String jumpNodeId;
    }

    /**
     * 空处理策略。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "空处理策略")
    @Data
    @Valid
    public static class AssignEmptyHandler {

        /**
         * 空处理类型。
         *
         * @since 1.0.0
         */
        @Schema(description = "空处理类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
        @NotNull(message = "空处理类型不能为空")
        @InEnum(BpmUserTaskAssignEmptyHandlerTypeEnum.class)
        private Integer type;

        /**
         * 用户编号集合。
         *
         * @since 1.0.0
         */
        @Schema(description = "指定人员审批的用户编号数组", example = "1")
        private List<Long> userIds;
    }

    /**
     * 操作按钮设置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "操作按钮设置")
    @Data
    @Valid
    public static class OperationButtonSetting {

        /**
         * 按钮类型编号，不是数据库的自增编号。
         *
         * <p>
         * 取值与前端的 OperationButtonType 枚举一致，见 {@link BpmOperationButtonTypeEnum}。
         * 已经持久化在 SIMPLE 模型的 JSON、流程图的 buttonsSetting 扩展元素中，所以保持属性名不变
         *
         * @since 1.0.0
         */
        @Schema(description = "按钮类型编号", example = "1")
        @InEnum(BpmOperationButtonTypeEnum.class)
        private Integer id;

        /**
         * 显示名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "显示名称", example = "审批")
        private String displayName;

        /**
         * 启用开关。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否启用", example = "true")
        private Boolean enable;
    }

    /**
     * 条件设置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "条件设置")
    @Data
    @Valid
    // 仅用于条件节点 BpmSimpleModelNodeTypeEnum.CONDITION_NODE
    public static class ConditionSetting {

        /**
         * 条件类型。
         *
         * @since 1.0.0
         */
        @Schema(description = "条件类型", example = "1")
        @InEnum(BpmSimpleModeConditionTypeEnum.class)
        private Integer conditionType;

        /**
         * 条件表达式。
         *
         * @since 1.0.0
         */
        @Schema(description = "条件表达式", example = "${day>3}")
        private String conditionExpression;

        /**
         * 是否默认条件。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否默认条件", example = "true")
        private Boolean defaultFlow;

        /**
         * 条件组。
         *
         * @since 1.0.0
         */
        private ConditionGroups conditionGroups;
    }

    /**
     * 条件组。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "条件组")
    @Data
    @Valid
    public static class ConditionGroups {

        /**
         * 条件组下的条件关系是否为与关系。
         *
         * @since 1.0.0
         */
        @Schema(description = "条件组下的条件关系是否为与关系", example = "true")
        @NotNull(message = "条件关系不能为空")
        private Boolean and;

        /**
         * 条件组下的条件。
         *
         * @since 1.0.0
         */
        @Schema(description = "条件组下的条件", example = "[]")
        @NotEmpty(message = "条件不能为空")
        private List<Condition> conditions;
    }

    /**
     * 条件。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "条件")
    @Data
    @Valid
    public static class Condition {

        /**
         * 条件下的规则关系是否为与关系。
         *
         * @since 1.0.0
         */
        @Schema(description = "条件下的规则关系是否为与关系", example = "true")
        @NotNull(message = "规则关系不能为空")
        private Boolean and;

        /**
         * 条件下的规则。
         *
         * @since 1.0.0
         */
        @Schema(description = "条件下的规则", example = "[]")
        @NotEmpty(message = "规则不能为空")
        private List<ConditionRule> rules;
    }

    /**
     * 条件规则。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "条件规则")
    @Data
    @Valid
    public static class ConditionRule {

        /**
         * 运行符号。
         *
         * @since 1.0.0
         */
        @Schema(description = "运行符号", example = "==")
        @NotEmpty(message = "运行符号不能为空")
        private String opCode;

        /**
         * 运算符左边的值,例如某个流程变量。
         *
         * @since 1.0.0
         */
        @Schema(description = "运算符左边的值,例如某个流程变量", example = "startUserId")
        @NotEmpty(message = "运算符左边的值不能为空")
        private String leftSide;

        /**
         * 运算符右边的值。
         *
         * @since 1.0.0
         */
        @Schema(description = "运算符右边的值", example = "1")
        @NotEmpty(message = "运算符右边的值不能为空")
        private String rightSide;
    }

    /**
     * 延迟器。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "延迟器")
    @Data
    @Valid
    public static class DelaySetting {

        /**
         * 延迟时间类型。
         *
         * @since 1.0.0
         */
        @Schema(description = "延迟时间类型", example = "1")
        @NotNull(message = "延迟时间类型不能为空")
        @InEnum(BpmDelayTimerTypeEnum.class)
        private Integer delayType;

        /**
         * 延迟时间表达式。
         *
         * @since 1.0.0
         */
        @Schema(description = "延迟时间表达式", example = "PT1H,2025-01-01T00:00:00")
        @NotEmpty(message = "延迟时间表达式不能为空")
        private String delayTime;
    }

    /**
     * 路由分支。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "路由分支")
    @Data
    @Valid
    public static class RouterSetting {

        /**
         * 节点编号。
         *
         * @since 1.0.0
         */
        @Schema(description = "节点 Id", example = "Activity_xxx") // 跳转到该节点
        @NotEmpty(message = "节点 Id 不能为空")
        private String nodeId;

        /**
         * 条件类型。
         *
         * @since 1.0.0
         */
        @Schema(description = "条件类型", example = "1")
        @InEnum(BpmSimpleModeConditionTypeEnum.class)
        @NotNull(message = "条件类型不能为空")
        private Integer conditionType;

        /**
         * 条件表达式。
         *
         * @since 1.0.0
         */
        @Schema(description = "条件表达式", example = "${day>3}")
        private String conditionExpression;

        /**
         * 条件组。
         *
         * @since 1.0.0
         */
        @Schema(description = "条件组", example = "{}")
        private ConditionGroups conditionGroups;
    }

    /**
     * 触发器节点配置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "触发器节点配置")
    @Data
    @Valid
    public static class TriggerSetting {

        /**
         * 触发器类型。
         *
         * @since 1.0.0
         */
        @Schema(description = "触发器类型", example = "1")
        @InEnum(BpmTriggerTypeEnum.class)
        @NotNull(message = "触发器类型不能为空")
        private Integer type;

        /**
         * http 请求触发器设置。
         *
         * @since 1.0.0
         */
        @Valid
        private HttpRequestTriggerSetting httpRequestSetting;

        /**
         * 流程表单触发器设置。
         *
         * @since 1.0.0
         */
        private List<FormTriggerSetting> formSettings;

        /**
         * http 请求触发器设置。
         *
         * @author HuWillis
         * @since 1.0.0
         */
        @Schema(description = "http 请求触发器设置", example = "{}")
        @Data
        public static class HttpRequestTriggerSetting {

            /**
             * 访问地址。
             *
             * @since 1.0.0
             */
            @Schema(description = "请求路径", example = "http://127.0.0.1")
            @NotEmpty(message = "请求 URL 不能为空")
            @URL(message = "请求 URL 格式不正确")
            private String url;

            /**
             * 请求头。
             *
             * @since 1.0.0
             */
            @Schema(description = "请求头参数设置", example = "[]")
            @Valid
            private List<HttpRequestParam> header;

            /**
             * 请求体。
             *
             * @since 1.0.0
             */
            @Schema(description = "请求头参数设置", example = "[]")
            @Valid
            private List<HttpRequestParam> body;

            /**
             * 请求返回处理设置，用于修改流程表单值。
             *
             * <p>
             * key：表示要修改的流程表单字段名(name)
             * value：接口返回的字段名
             *
             * @since 1.0.0
             */
            @Schema(description = "请求返回处理设置", example = "[]")
            private List<KeyValue<String, String>> response;

            /**
             * Http 回调请求，需要指定回调任务 Key，用于回调执行。
             *
             * @since 1.0.0
             */
            @Schema(description = "回调任务 Key", example = "xxx", hidden = true)
            private String callbackTaskDefineKey;

        }

        /**
         * 流程表单触发器设置。
         *
         * @author HuWillis
         * @since 1.0.0
         */
        @Schema(description = "流程表单触发器设置", example = "{}")
        @Data
        public static class FormTriggerSetting {

            /**
             * 条件类型。
             *
             * @since 1.0.0
             */
            @Schema(description = "条件类型", example = "1")
            @InEnum(BpmSimpleModeConditionTypeEnum.class)
            private Integer conditionType;

            /**
             * 条件表达式。
             *
             * @since 1.0.0
             */
            @Schema(description = "条件表达式", example = "${day>3}")
            private String conditionExpression;

            /**
             * 条件组。
             *
             * @since 1.0.0
             */
            @Schema(description = "条件组", example = "{}")
            private ConditionGroups conditionGroups;

            /**
             * 修改的表单字段。
             *
             * @since 1.0.0
             */
            @Schema(description = "修改的表单字段", example = "{}")
            private Map<String, Object> updateFormFields;

            /**
             * 删除表单字段。
             *
             * @since 1.0.0
             */
            @Schema(description = "删除表单字段", example = "[]")
            private Set<String> deleteFields;
        }
    }

    /**
     * 子流程节点配置。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Schema(description = "子流程节点配置")
    @Data
    @Valid
    public static class ChildProcessSetting {

        /**
         * 被调用流程。
         *
         * @since 1.0.0
         */
        @Schema(description = "被调用流程", requiredMode = Schema.RequiredMode.REQUIRED, example = "xxx")
        @NotEmpty(message = "被调用流程不能为空")
        private String calledProcessDefinitionKey;

        /**
         * 被调用流程名称。
         *
         * @since 1.0.0
         */
        @Schema(description = "被调用流程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "xxx")
        @NotEmpty(message = "被调用流程名称不能为空")
        private String calledProcessDefinitionName;

        /**
         * 是否异步。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否异步", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
        @NotNull(message = "是否异步不能为空")
        private Boolean async;

        /**
         * 输入参数(主->子)。
         *
         * @since 1.0.0
         */
        @Schema(description = "输入参数(主->子)", example = "[]")
        private List<IOParameter> inVariables;

        /**
         * 输出参数(子->主)。
         *
         * @since 1.0.0
         */
        @Schema(description = "输出参数(子->主)", example = "[]")
        private List<IOParameter> outVariables;

        /**
         * 是否自动跳过子流程发起节点。
         *
         * @since 1.0.0
         */
        @Schema(description = "是否自动跳过子流程发起节点", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
        @NotNull(message = "是否自动跳过子流程发起节点不能为空")
        private Boolean skipStartUserNode;

        /**
         * 子流程发起人配置。
         *
         * @since 1.0.0
         */
        @Schema(description = "子流程发起人配置", requiredMode = Schema.RequiredMode.REQUIRED, example = "{}")
        @NotNull(message = "子流程发起人配置不能为空")
        private StartUserSetting startUserSetting;

        /**
         * 超时设置。
         *
         * @since 1.0.0
         */
        @Schema(description = "超时设置", requiredMode = Schema.RequiredMode.REQUIRED, example = "{}")
        private TimeoutSetting timeoutSetting;

        /**
         * 多实例设置。
         *
         * @since 1.0.0
         */
        @Schema(description = "多实例设置", requiredMode = Schema.RequiredMode.REQUIRED, example = "{}")
        private MultiInstanceSetting multiInstanceSetting;

        /**
         * 子流程发起人配置。
         *
         * @author HuWillis
         * @since 1.0.0
         */
        @Schema(description = "子流程发起人配置")
        @Data
        @Valid
        public static class StartUserSetting {

            /**
             * 子流程发起人类型。
             *
             * @since 1.0.0
             */
            @Schema(description = "子流程发起人类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
            @NotNull(message = "子流程发起人类型")
            @InEnum(BpmChildProcessStartUserTypeEnum.class)
            private Integer type;

            /**
             * 表单。
             *
             * @since 1.0.0
             */
            @Schema(description = "表单", example = "xxx")
            private String formField;

            /**
             * 当子流程发起人为空时类型。
             *
             * @since 1.0.0
             */
            @Schema(description = "当子流程发起人为空时类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
            @NotNull(message = "当子流程发起人为空时类型不能为空")
            @InEnum(BpmChildProcessStartUserEmptyTypeEnum.class)
            private Integer emptyType;

        }

        /**
         * 超时设置。
         *
         * @author HuWillis
         * @since 1.0.0
         */
        @Schema(description = "超时设置")
        @Data
        @Valid
        public static class TimeoutSetting {

            /**
             * 启用开关。
             *
             * @since 1.0.0
             */
            @Schema(description = "是否开启超时设置", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
            @NotNull(message = "是否开启超时设置不能为空")
            private Boolean enable;

            /**
             * 时间类型。
             *
             * @since 1.0.0
             */
            @Schema(description = "时间类型", example = "1")
            @InEnum(BpmDelayTimerTypeEnum.class)
            private Integer type;

            /**
             * 时间表达式。
             *
             * @since 1.0.0
             */
            @Schema(description = "时间表达式", example = "PT1H,2025-01-01T00:00:00")
            private String timeExpression;

        }

        /**
         * 多实例设置。
         *
         * @author HuWillis
         * @since 1.0.0
         */
        @Schema(description = "多实例设置")
        @Data
        @Valid
        public static class MultiInstanceSetting {

            /**
             * 启用开关。
             *
             * @since 1.0.0
             */
            @Schema(description = "是否开启多实例", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
            @NotNull(message = "是否开启多实例不能为空")
            private Boolean enable;

            /**
             * 是否串行。
             *
             * @since 1.0.0
             */
            @Schema(description = "是否串行", requiredMode = Schema.RequiredMode.REQUIRED, example = "false")
            @NotNull(message = "是否串行不能为空")
            private Boolean sequential;

            /**
             * 审批通过比例。
             *
             * @since 1.0.0
             */
            @Schema(description = "完成比例", requiredMode = Schema.RequiredMode.REQUIRED, example = "100")
            @NotNull(message = "完成比例不能为空")
            private Integer approveRatio;

            /**
             * 多实例来源类型。
             *
             * @since 1.0.0
             */
            @Schema(description = "多实例来源类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
            @NotNull(message = "多实例来源类型不能为空")
            @InEnum(BpmChildProcessMultiInstanceSourceTypeEnum.class)
            private Integer sourceType;

            /**
             * 源数据。
             *
             * @since 1.0.0
             */
            @Schema(description = "多实例来源", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
            @NotNull(message = "多实例来源不能为空")
            private String source;

        }

    }
}
