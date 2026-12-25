package com.ruoyi.workflow.form.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.dict.core.DictChanges;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.workflow.definition.model.entity.BpmProcessDefinitionInfoDO;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.ruoyi.workflow.model.enums.BpmModelFormTypeEnum;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.invalidParamException;

/**
 * 按服务端的表单定义校验本次提交的字典值，同一字典类型只查询一次。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public final class BpmFormDictValidator {

    /** Web 端 Number.MAX_SAFE_INTEGER，超出此范围的编号应使用字符串。 */
    private static final long MAX_SAFE_INTEGER = 9_007_199_254_740_991L;

    /** 无实例状态。 */
    private BpmFormDictValidator() {
    }

    /**
     * 仅校验已发布的动态表单，自定义业务表单沿用所属模块的写入校验。
     *
     * @param api 当前租户的字典接口
     * @param definition 流程定义快照
     * @param submitted 本次提交的变量
     * @param previous 修改前的变量，发起时为空
     * @throws ServiceException 字典配置或提交值格式不符，或新增编码无效、已停用。未变更的历史编码可保留
     * @since 1.0.0
     */
    public static void validate(DictDataApi api, BpmProcessDefinitionInfoDO definition,
                                Map<String, Object> submitted, Map<String, Object> previous) {
        if (definition != null && BpmModelFormTypeEnum.NORMAL.getType().equals(definition.getFormType())) {
            validateFields(api, definition.getFormFields(), submitted, previous);
        }
    }

    /**
     * 从流程或节点表单的布局中取出控件，兼容旧设计器使用 key 的字段。
     *
     * @param api 当前租户的字典接口
     * @param fields 服务端表单字段定义
     * @param submitted 提交的字段
     * @param previous 已保存的字段
     * @throws ServiceException 字典配置或提交值格式不符，或新增编码无效、已停用。未变更的历史编码可保留
     * @since 1.0.0
     */
    public static void validateFields(DictDataApi api, List<String> fields, Map<String, Object> submitted,
                                      Map<String, Object> previous) {
        if (CollUtil.isEmpty(fields) || CollUtil.isEmpty(submitted)) {
            return;
        }
        Map<String, Set<String>> changes = new LinkedHashMap<>();
        for (String raw : fields) {
            visitFields(JsonUtils.parseTree(raw), (field, child) -> collect(changes, child, submitted.get(field),
                    previous == null ? null : previous.get(field)));
        }
        changes.forEach((type, values) -> api.validateDictDataList(type, values));
    }

    /**
     * 表单保存和流程提交共用字段解析，旧设计器在顶层使用 key 代替 field。
     *
     * @param rule 顶层规则
     * @param consumer 字段名称与对应的控件
     * @since 1.0.0
     */
    static void visitFields(JsonNode rule, BiConsumer<String, JsonNode> consumer) {
        if (rule == null || !rule.isObject()) {
            return;
        }
        // 普通布局的 key 仅标识组件，不能占用子字段的流程变量名。
        boolean layout = rule.path("children").size() > 0 && rule.path("control").size() == 0
                && !"DictSelect".equalsIgnoreCase(rule.path("type").asText());
        if (!layout && !rule.hasNonNull("field") && rule.hasNonNull("key")) {
            ObjectNode legacy = rule.deepCopy();
            legacy.put("field", rule.path("key").asText());
            rule = legacy;
        }
        FlowableUtils.parseFormFieldRulesWithControls(rule, consumer);
    }

    /** 只提交新增编码，未变更的历史值可继续回显。 */
    private static void collect(Map<String, Set<String>> changes, JsonNode rule, Object value, Object previous) {
        if (value == null || value.equals(previous) || "".equals(value)) {
            return;
        }
        if (!"DictSelect".equalsIgnoreCase(rule.path("type").asText())) {
            if ("subForm".equalsIgnoreCase(rule.path("type").asText())) {
                collectObject(changes, rule.path("props").path("rule"), value, previous);
                return;
            }
            List<JsonNode> children = FlowableUtils.getSubFormFieldRules(rule);
            if (CollUtil.isNotEmpty(children) && rule.findValuesAsText("type").stream()
                    .anyMatch("DictSelect"::equalsIgnoreCase)) {
                // 先展开同一行的联动字段，避免逐行重复解析布局。
                List<JsonNode> columns = new ArrayList<>();
                children.forEach(child -> FlowableUtils.parseFormFieldRulesWithControls(child,
                        (name, field) -> columns.add(field)));
                collectRows(changes, columns, rule.path("props").path("field").asText(), value, previous);
            }
            return;
        }
        JsonNode props = rule.path("props");
        String mode = rule.path("selectType").asText(props.path("selectType").asText("select"));
        boolean multiple = "checkbox".equals(mode) || ("select".equals(mode)
                && rule.path("multiple").asBoolean(props.path("multiple").asBoolean()));
        if (multiple != (value instanceof Collection<?>)) {
            throw invalidParamException("流程表单的字典值与单选、多选配置不一致");
        }
        String type = rule.path("dictType").asText(props.path("dictType").asText());
        if (StrUtil.isBlank(type)) {
            throw invalidParamException("流程表单的字典选择器未配置字典类型");
        }
        Set<String> added = DictChanges.addedCodes(codes(value), previous == null ? null : codes(previous));
        if (!added.isEmpty()) {
            String valueType = rule.path("valueType").asText(props.path("valueType").asText());
            validateValueType(valueType, added);
            changes.computeIfAbsent(type, key -> new LinkedHashSet<>()).addAll(added);
        }
    }

    /** 设计器的分组保存一个对象，同名字段只能沿用本组旧值。列表型子表单仍按行匹配。 */
    private static void collectObject(Map<String, Set<String>> changes, JsonNode fields, Object value, Object previous) {
        if (!fields.isArray() || fields.findValuesAsText("type").stream().noneMatch("DictSelect"::equalsIgnoreCase)) {
            return;
        }
        if (!(value instanceof Map<?, ?>)) {
            throw invalidParamException("流程表单分组应提交对象");
        }
        Map<?, ?> submitted = (Map<?, ?>) value;
        Map<?, ?> original = previous instanceof Map<?, ?> ? (Map<?, ?>) previous : Collections.emptyMap();
        fields.forEach(field -> FlowableUtils.parseFormFieldRulesWithControls(field, (name, child) ->
                collect(changes, child, submitted.get(name), original.get(name))));
    }

    /** 只检查新增项，避免旧表单配置调整后无法保存未修改的历史编码。 */
    private static void validateValueType(String valueType, Set<String> codes) {
        if ("int".equals(valueType) && !codes.stream().allMatch(BpmFormDictValidator::isSafeInteger)) {
            throw invalidParamException("字典编码无法无损转换为安全整数，请核对选项或改用字符串类型");
        }
        if ("bool".equals(valueType) && !codes.stream().allMatch(code -> "true".equals(code) || "false".equals(code))) {
            throw invalidParamException("布尔字典编码只能是 true 或 false");
        }
    }

    /** 与管理端按十进制文本往返比较，排除前导零、符号别名和精度损失。 */
    private static boolean isSafeInteger(String code) {
        try {
            long number = Long.parseLong(code);
            return number >= -MAX_SAFE_INTEGER && number <= MAX_SAFE_INTEGER && Long.toString(number).equals(code);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** 与退回修改保持相同的行边界。配置 props.field 的子表单直接传递该列的值。 */
    private static void collectRows(Map<String, Set<String>> changes, List<JsonNode> children, String column,
                                    Object value, Object previous) {
        if (!(value instanceof List<?>)) {
            throw invalidParamException("流程子表单应提交行列表");
        }
        List<?> rows = (List<?>) value;
        List<?> oldRows = previous instanceof List<?> ? (List<?>) previous : Collections.emptyList();
        Object[] originals = matchRows(rows, oldRows);
        for (int i = 0; i < rows.size(); i++) {
            Object row = rows.get(i);
            Object old = originals[i];
            for (JsonNode child : children) {
                String field = child.path("field").asText();
                if (StrUtil.isNotBlank(column)) {
                    if (column.equals(field)) {
                        collect(changes, child, row, old);
                    }
                } else if (row instanceof Map<?, ?>) {
                    Object original = old instanceof Map<?, ?> ? ((Map<?, ?>) old).get(field) : null;
                    collect(changes, child, ((Map<?, ?>) row).get(field), original);
                } else if (row != null) {
                    throw invalidParamException("流程子表单的行格式不正确");
                }
            }
        }
    }

    /** 先匹配已有行号或完整行，再处理没有行号的原位编辑。每条旧记录只允许使用一次。 */
    private static Object[] matchRows(List<?> rows, List<?> oldRows) {
        Map<Object, Deque<Integer>> positions = new HashMap<>();
        for (int i = 0; i < oldRows.size(); i++) {
            positions.computeIfAbsent(rowKey(oldRows.get(i)), key -> new ArrayDeque<>()).add(i);
        }
        Object[] originals = new Object[rows.size()];
        boolean[] used = new boolean[oldRows.size()];
        for (int i = 0; i < rows.size(); i++) {
            Deque<Integer> matches = positions.get(rowKey(rows.get(i)));
            if (matches != null && !matches.isEmpty()) {
                int index = matches.removeFirst();
                originals[i] = oldRows.get(index);
                used[index] = true;
            }
        }
        // 旧表单没有行号，修改备注等其他列时仍允许保留同行未变化的字典值。
        for (int i = 0; i < Math.min(rows.size(), oldRows.size()); i++) {
            if (!used[i] && originals[i] == null && rowId(rows.get(i)) == null && rowId(oldRows.get(i)) == null) {
                originals[i] = oldRows.get(i);
            }
        }
        return originals;
    }

    /** 行号与单列子表单的标量分开匹配，避免两种结构意外相等。 */
    private static Object rowKey(Object row) {
        Object id = rowId(row);
        return id == null ? row : Collections.singletonMap("id", id);
    }

    /** 只使用表单已有的非空编号，不给旧表单补字段。 */
    private static Object rowId(Object row) {
        Object id = row instanceof Map<?, ?> ? ((Map<?, ?>) row).get("id") : null;
        return id instanceof Number || (id instanceof String && StrUtil.isNotBlank((String) id)) ? id : null;
    }

    /** 数字、布尔值按其文本编码校验，字符串不去空白、不拆逗号。 */
    private static List<String> codes(Object value) {
        Collection<?> values = value instanceof Collection<?> ? (Collection<?>) value : Collections.singleton(value);
        List<String> result = new ArrayList<>(values.size());
        for (Object item : values) {
            if (!(item instanceof String || item instanceof Number || item instanceof Boolean)) {
                throw invalidParamException("流程表单的字典值格式不正确");
            }
            result.add(item.toString());
        }
        return result;
    }

}
