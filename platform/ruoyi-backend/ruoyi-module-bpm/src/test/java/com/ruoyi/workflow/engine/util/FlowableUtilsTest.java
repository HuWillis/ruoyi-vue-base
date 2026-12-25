package com.ruoyi.workflow.engine.util;

import com.ruoyi.common.core.KeyValue;
import com.ruoyi.workflow.model.vo.BpmModelMetaInfoVO;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.model.enums.BpmModelFormTypeEnum;
import com.ruoyi.workflow.engine.enums.BpmnVariableConstants;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * {@link FlowableUtils} 的单元测试。
 *
 * @author HuWillis
 * @since 1.0.0
 */
class FlowableUtilsTest {

    /**
     * 核对 getProcessInstanceStartUserId 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetProcessInstanceStartUserId() {
        Map<String, Object> processVariables = new HashMap<>();
        processVariables.put(BpmnVariableConstants.PROCESS_INSTANCE_VARIABLE_START_USER_ID, "1");

        Long startUserId = FlowableUtils.getProcessInstanceStartUserId(processVariables);

        assertEquals(1L, startUserId);
    }

    /**
     * 验证 getProcessInstanceStartUserId 对空集合的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetProcessInstanceStartUserId_empty() {
        Map<String, Object> processVariables = new HashMap<>();

        // 调用 & 断言
        assertNull(FlowableUtils.getProcessInstanceStartUserId(processVariables));
        assertNull(FlowableUtils.getProcessInstanceStartUserId(null));
    }

    /**
     * 核对 getSummary 在 customSummary_parseDbFormFields 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSummary_customSummary_parseDbFormFields() {
        // 准备参数：模拟 DB 中 form_fields 字段，列表里每个元素都是一个 form-create 字段 JSON。
        BpmProcessDefinitionInfoDO processDefinitionInfo = processDefinitionInfo(dbFormFields(),
                summarySetting(true, "reason", "days", "notExists", "startTime"));
        Map<String, Object> processVariables = processVariables();

        List<KeyValue<String, String>> summary = FlowableUtils.getSummary(processDefinitionInfo, processVariables);

        assertEquals(Arrays.asList(
                new KeyValue<>("请假原因", "事假"),
                new KeyValue<>("请假天数", "3"),
                new KeyValue<>("开始时间", "2026-05-31 09:00:00")),
                summary);
    }

    /**
     * 自定义摘要按配置保留空字段。显式清空和未填写的值都展示为空字符串。
     *
     * @since 1.0.0
     */
    @Test
    void customSummaryKeepsNullAndMissingFields() {
        BpmProcessDefinitionInfoDO definition = processDefinitionInfo(dbFormFields(),
                summarySetting(true, "reason", "days", "remark"));
        Map<String, Object> variables = new HashMap<>();
        variables.put("reason", null);
        variables.put("days", 0);

        assertEquals(Arrays.asList(new KeyValue<>("请假原因", ""), new KeyValue<>("请假天数", "0"),
                new KeyValue<>("备注", "")), FlowableUtils.getSummary(definition, variables));
    }

    /**
     * 核对 getSummary 在 defaultSummary_parseFirstThreeFieldsByFormOrder 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSummary_defaultSummary_parseFirstThreeFieldsByFormOrder() {
        // 准备参数：未开启自定义摘要时，默认取表单配置顺序里的前三个真实字段。
        BpmProcessDefinitionInfoDO processDefinitionInfo = processDefinitionInfo(dbFormFields(), null);
        Map<String, Object> processVariables = processVariables();

        List<KeyValue<String, String>> summary = FlowableUtils.getSummary(processDefinitionInfo, processVariables);

        assertEquals(Arrays.asList(
                new KeyValue<>("请假原因", "事假"),
                new KeyValue<>("开始时间", "2026-05-31 09:00:00"),
                new KeyValue<>("请假天数", "3")),
                summary);
    }

    /**
     * 核对 getSummary 在 summaryDisabled_useDefaultSummary 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSummary_summaryDisabled_useDefaultSummary() {
        // 准备参数：摘要设置存在但未启用时，仍走默认摘要逻辑。
        BpmProcessDefinitionInfoDO processDefinitionInfo = processDefinitionInfo(dbFormFields(),
                summarySetting(false, "remark"));
        Map<String, Object> processVariables = processVariables();

        List<KeyValue<String, String>> summary = FlowableUtils.getSummary(processDefinitionInfo, processVariables);

        assertEquals(Arrays.asList(
                new KeyValue<>("请假原因", "事假"),
                new KeyValue<>("开始时间", "2026-05-31 09:00:00"),
                new KeyValue<>("请假天数", "3")),
                summary);
    }

    /**
     * 核对 getSummary 在 displayComponentsOnly_returnEmpty 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSummary_displayComponentsOnly_returnEmpty() {
        // 准备参数：分割线、标签、文字等展示组件的 children 是字符串数组，不是表单字段对象。
        BpmProcessDefinitionInfoDO processDefinitionInfo = processDefinitionInfo(Arrays.asList(
                DIVIDER_FIELD,
                TEXT_FIELD,
                TAG_FIELD), null);

        List<KeyValue<String, String>> summary = FlowableUtils.getSummary(processDefinitionInfo,
                Collections.emptyMap());

        assertEquals(Collections.emptyList(), summary);
    }

    /**
     * 验证 getSummary 在 notNormalForm_returnNull 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetSummary_notNormalForm_returnNull() {
        BpmProcessDefinitionInfoDO processDefinitionInfo = BpmProcessDefinitionInfoDO.builder()
                .formType(BpmModelFormTypeEnum.CUSTOM.getType())
                .build();

        // 调用 & 断言
        assertNull(FlowableUtils.getSummary(null, Collections.emptyMap()));
        assertNull(FlowableUtils.getSummary(processDefinitionInfo, Collections.emptyMap()));
    }

    /**
     * 处理定义信息。
     *
     * @param formFields 表单项的数组
     * @param summarySetting 摘要设置
     * @return BPM 流程定义的扩展信息
     * @since 1.0.0
     */
    private static BpmProcessDefinitionInfoDO processDefinitionInfo(List<String> formFields,
                                                                    BpmModelMetaInfoVO.SummarySetting summarySetting) {
        return BpmProcessDefinitionInfoDO.builder()
                .formType(BpmModelFormTypeEnum.NORMAL.getType())
                .formFields(formFields)
                .summarySetting(summarySetting)
                .build();
    }

    /**
     * 构造流程摘要配置。
     *
     * @param enable 启用开关
     * @param fields 字段列表
     * @return BPM 流程 MetaInfo Response DTO
     * @since 1.0.0
     */
    private static BpmModelMetaInfoVO.SummarySetting summarySetting(Boolean enable, String... fields) {
        BpmModelMetaInfoVO.SummarySetting summarySetting = new BpmModelMetaInfoVO.SummarySetting();
        summarySetting.setEnable(enable);
        summarySetting.setSummary(Arrays.asList(fields));
        return summarySetting;
    }

    /**
     * 构造数据库中保存的表单字段。
     *
     * @return 匹配记录列表
     * @since 1.0.0
     */
    private static List<String> dbFormFields() {
        return Arrays.asList(
                DIVIDER_FIELD,
                "{\"type\":\"input\",\"field\":\"reason\",\"title\":\"请假原因\",\"value\":\"\","
                        + "\"props\":{\"type\":\"textarea\",\"placeholder\":\"请输入请假原因\"},"
                        + "\"$required\":\"请输入请假原因\",\"_fc_id\":\"id_F1\",\"_fc_drag_tag\":\"input\","
                        + "\"hidden\":false,\"display\":true}",
                TEXT_FIELD,
                "{\"type\":\"elRow\",\"title\":\"栅格布局\",\"children\":["
                        + "{\"type\":\"elCol\",\"props\":{\"span\":12},\"children\":["
                        + "{\"type\":\"DatePicker\",\"field\":\"startTime\",\"title\":\"开始时间\","
                        + "\"props\":{\"type\":\"datetime\",\"placeholder\":\"请选择开始时间\"},"
                        + "\"_fc_id\":\"id_F2\",\"_fc_drag_tag\":\"datePicker\"}]},"
                        + "\"字段说明\","
                        + "{\"type\":\"elCol\",\"props\":{\"span\":12},\"children\":["
                        + "{\"type\":\"inputNumber\",\"field\":\"days\",\"title\":\"请假天数\","
                        + "\"props\":{\"min\":0,\"precision\":1},\"_fc_id\":\"id_F3\","
                        + "\"_fc_drag_tag\":\"inputNumber\"}]}],\"_fc_id\":\"id_LAYOUT\","
                        + "\"_fc_drag_tag\":\"row\"}",
                TAG_FIELD,
                "{\"type\":\"input\",\"field\":\"remark\",\"title\":\"备注\",\"value\":\"\","
                        + "\"props\":{\"placeholder\":\"请输入备注\"},\"_fc_id\":\"id_F4\","
                        + "\"_fc_drag_tag\":\"input\",\"hidden\":false,\"display\":true}");
    }

    /**
     * 处理流程变量。
     *
     * @return 匹配记录的键值映射
     * @since 1.0.0
     */
    private static Map<String, Object> processVariables() {
        Map<String, Object> processVariables = new HashMap<>();
        processVariables.put("reason", "事假");
        processVariables.put("startTime", "2026-05-31 09:00:00");
        processVariables.put("days", 3);
        processVariables.put("remark", "下午到家");
        return processVariables;
    }

    /**
     * DIVIDER字段。
     *
     * @since 1.0.0
     */
    private static final String DIVIDER_FIELD = "{\"type\":\"elDivider\",\"children\":[\"基础信息\"],"
            + "\"props\":{\"contentPosition\":\"left\"},\"_fc_id\":\"id_DIVIDER\","
            + "\"_fc_drag_tag\":\"elDivider\"}";

    /**
     * 文本字段。
     *
     * @since 1.0.0
     */
    private static final String TEXT_FIELD = "{\"type\":\"div\",\"children\":[\"请按实际情况填写\"],"
            + "\"props\":{\"style\":{\"color\":\"#909399\"}},\"_fc_id\":\"id_TEXT\","
            + "\"_fc_drag_tag\":\"text\"}";

    /**
     * 标签字段名称。
     *
     * @since 1.0.0
     */
    private static final String TAG_FIELD = "{\"type\":\"elTag\",\"children\":[\"重要\"],"
            + "\"props\":{\"type\":\"warning\"},\"_fc_id\":\"id_TAG\",\"_fc_drag_tag\":\"elTag\"}";

}
