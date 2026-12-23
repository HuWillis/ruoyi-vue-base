package com.ruoyi.workflow.form.service;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.framework.test.core.ut.BaseMockitoUnitTest;
import com.ruoyi.system.dict.api.DictDataApi;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * 核对流程字典控件的提交边界。
 *
 * @author HuWillis
 * @since 1.0.0
 */
class BpmFormDictValidatorTest extends BaseMockitoUnitTest {

    /** 仅隔离跨模块的字典查询。 */
    @Mock
    private DictDataApi api;

    /** 普通控件的结构留给表单自身校验，字典校验不能阻断旧表单更新。 */
    @Test
    void leaveNonDictionarySubFormsAlone() {
        String rule = "{\"type\":\"group\",\"field\":\"group\",\"props\":{\"rule\":[{\"type\":\"input\",\"field\":\"name\"}]}}";
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("group", Collections.singletonMap("name", "备注")), null);
        verifyNoInteractions(api);
    }

    /** 分组修改备注时可保留旧值，新增值不能借用顶层同名字段的历史编码。 */
    @Test
    void validateChangesInGroupedDictionary() {
        String rule = "{\"type\":\"subForm\",\"field\":\"section\",\"props\":{\"rule\":["
                + "{\"type\":\"row\",\"children\":[{\"type\":\"DictSelect\",\"field\":\"priority\","
                + "\"props\":{\"dictType\":\"level\"}}]}]}}";
        Map<String, Object> previous = new HashMap<>();
        previous.put("priority", "other");
        previous.put("section", Collections.singletonMap("priority", "old"));
        Map<String, String> group = new HashMap<>();
        group.put("note", "修改备注");
        group.put("priority", "old");
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("section", group), previous);
        verifyNoInteractions(api);

        group.put("priority", "other");
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("section", group), previous);
        verify(api).validateDictDataList("level", Collections.singleton("other"));
        assertThrows(ServiceException.class, () -> BpmFormDictValidator.validateFields(api,
                Collections.singletonList(rule), Collections.singletonMap("section", Collections.singletonList(group)),
                previous));
    }

    /** 单选不能通过提交列表把旧编码伪装成未变更的值。 */
    @Test
    void rejectListForSingleSelect() {
        String rule = "{\"type\":\"DictSelect\",\"field\":\"priority\",\"props\":{\"dictType\":\"level\"}}";
        assertThrows(ServiceException.class, () -> BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("priority", Collections.singletonList("old")),
                Collections.singletonMap("priority", "old")));
    }

    /** 旧设计器的顶层 key 也能触发内联控件。 */
    @Test
    void validateLinkedDictionaryOnLegacyTrigger() {
        String rule = "{\"type\":\"switch\",\"key\":\"flag\",\"control\":[{\"value\":true,\"rule\":["
                + "{\"type\":\"DictSelect\",\"field\":\"priority\",\"props\":{\"dictType\":\"level\"}}]}]}";
        Map<String, Object> input = new HashMap<>();
        input.put("flag", true);
        input.put("priority", "old");
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule), input, null);
        verify(api).validateDictDataList("level", Collections.singleton("old"));
    }

    /** 多选重排、删除旧值不重新校验，额外追加的副本必须重新检查。 */
    @Test
    void validateOnlyExcessCopiesOfHistoricalCodes() {
        String rule = "{\"type\":\"DictSelect\",\"field\":\"area\",\"props\":{\"dictType\":\"region\",\"multiple\":true}}";
        Map<String, Object> old = Collections.singletonMap("area", Arrays.asList(1, 1, 2));
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("area", Arrays.asList("2", "1", "1")), old);
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("area", Arrays.asList(2, 1)), old);
        verifyNoInteractions(api);
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("area", Arrays.asList(1, 1, 2, "1")), old);
        verify(api).validateDictDataList("region", Collections.singleton("1"));
    }

    /** 多选保留自身的历史编码，新增项按原始文本去重后批量校验。 */
    @Test
    void validateNewOptionsOnly() {
        String rule = "{\"type\":\"DictSelect\",\"field\":\"area\",\"props\":{\"dictType\":\"region\",\"selectType\":\"checkbox\"}}";
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("area", Arrays.asList("old", "001", "001")),
                Collections.singletonMap("area", Collections.singletonList("old")));
        verify(api).validateDictDataList("region", Collections.singleton("001"));
    }


    /** 联动新增的字典随所在行校验，字符串引用已有组件时不重复收集。 */
    @Test
    void validateLinkedFieldsInLayoutAndSubForm() {
        String rule = "{\"type\":\"radio\",\"field\":\"flag\",\"control\":[{\"rule\":[\"priority\"]},"
                + "{\"value\":\"yes\",\"rule\":[{\"type\":\"row\",\"children\":[{\"type\":\"DictSelect\","
                + "\"field\":\"priority\",\"props\":{\"dictType\":\"level\"}}]}]}]}";
        String group = "{\"type\":\"group\",\"field\":\"lines\",\"props\":{\"rule\":[" + rule + "]}}";
        Map<String, Object> input = new HashMap<>();
        input.put("flag", "yes");
        input.put("priority", "first");
        Map<String, Object> row = new HashMap<>(input);
        row.put("priority", "second");
        input.put("lines", Collections.singletonList(row));
        BpmFormDictValidator.validateFields(api, Arrays.asList(rule, group), input, null);
        verify(api).validateDictDataList("level", new HashSet<>(Arrays.asList("first", "second")));
    }

    /** 删除前一行和重排不影响保留的历史项，追加的副本仍是新增值。 */
    @Test
    void matchHistoricalRowsOnlyOnceAfterDeletionAndReordering() {
        String rule = "{\"type\":\"group\",\"field\":\"lines\",\"props\":{\"rule\":["
                + "{\"type\":\"DictSelect\",\"field\":\"area\",\"props\":{\"dictType\":\"region\"}}]}}";
        Map<String, String> first = Collections.singletonMap("area", "first");
        Map<String, String> second = Collections.singletonMap("area", "old");
        Map<String, String> third = Collections.singletonMap("area", "third");
        Map<String, Object> previous = Collections.singletonMap("lines", Arrays.asList(first, second, third));
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("lines", Arrays.asList(third, second)), previous);
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("lines", Collections.singletonList(second)), previous);
        verifyNoInteractions(api);

        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("lines", Arrays.asList(second, second)), previous);
        verify(api).validateDictDataList("region", Collections.singleton("old"));
    }

    /** 编号相同的记录可以移动并修改备注，换了编号的行不能沿用原位置的失效值。 */
    @Test
    void distinguishNewRowFromMovedRowById() {
        String rule = "{\"type\":\"tableForm\",\"field\":\"lines\",\"props\":{\"columns\":[{\"rule\":["
                + "{\"type\":\"DictSelect\",\"field\":\"area\",\"props\":{\"dictType\":\"region\"}}]}]}}";
        Map<String, Object> original = new HashMap<>();
        original.put("id", "9007199254740993");
        original.put("area", "old");
        Map<String, Object> other = new HashMap<>(original);
        other.put("id", "9007199254740994");
        Map<String, Object> moved = new HashMap<>(original);
        moved.put("note", "修改备注");
        Map<String, Object> first = new HashMap<>(other);
        first.put("area", "normal");
        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("lines", Collections.singletonList(moved)),
                Collections.singletonMap("lines", Arrays.asList(first, original)));
        verifyNoInteractions(api);

        BpmFormDictValidator.validateFields(api, Collections.singletonList(rule),
                Collections.singletonMap("lines", Collections.singletonList(other)),
                Collections.singletonMap("lines", Collections.singletonList(original)));
        verify(api).validateDictDataList("region", Collections.singleton("old"));
    }

    /** 已发布表单声明的数字和布尔编码必须能在浏览器端无损回显，旧值未改时仍可保留。 */
    @Test
    void validateNewCodesAgainstConfiguredValueType() {
        String number = "{\"field\":\"area\",\"type\":\"DictSelect\","
                + "\"props\":{\"dictType\":\"region\",\"valueType\":\"int\"}}";
        String flag = number.replace("\"int\"", "\"bool\"");
        for (String code : Arrays.asList("001", "1.0", "9007199254740992", "bad")) {
            assertThrows(ServiceException.class, () -> BpmFormDictValidator.validateFields(api,
                    Collections.singletonList(number), Collections.singletonMap("area", code), null));
        }
        assertThrows(ServiceException.class, () -> BpmFormDictValidator.validateFields(api,
                Collections.singletonList(flag), Collections.singletonMap("area", 1), null));
        BpmFormDictValidator.validateFields(api, Collections.singletonList(number),
                Collections.singletonMap("area", "001"), Collections.singletonMap("area", "001"));
        verifyNoInteractions(api);

        BpmFormDictValidator.validateFields(api, Collections.singletonList(number),
                Collections.singletonMap("area", 9007199254740991L), null);
        BpmFormDictValidator.validateFields(api, Collections.singletonList(flag),
                Collections.singletonMap("area", false), null);
        verify(api).validateDictDataList("region", Collections.singleton("9007199254740991"));
        verify(api).validateDictDataList("region", Collections.singleton("false"));
    }
}
