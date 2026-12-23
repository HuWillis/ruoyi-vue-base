package com.ruoyi.framework.dict.core;

import com.ruoyi.framework.dict.spi.DictDataValidator;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 单次保存的字典变更。先逐行逐字段扣除原值，再合并同类型的校验请求。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public final class DictChanges {

    /** 类型和编码保留提交顺序，错误提示稳定。 */
    private final Map<String, Set<String>> changes = new LinkedHashMap<>();

    /**
     * 仅同一记录的相同字段可以沿用历史编码。重复追加的历史项按新值检查。
     *
     * @param type 字典类型
     * @param current 新的标量或集合，空值交给必填校验
     * @param previous 当前租户下读出的字段值，新增时传 null
     * @since 1.0.0
     */
    public void add(String type, Object current, Object previous) {
        Set<String> added = addedCodes(current, previous);
        if (!added.isEmpty()) {
            changes.computeIfAbsent(type, key -> new LinkedHashSet<>()).addAll(added);
        }
    }

    /**
     * 旧值的每次出现只能抵扣一次，抵扣后才去重，避免多选重复追加已停用项。
     *
     * @param current 当前字段值
     * @param previous 同一字段的历史值
     * @return 按提交顺序排列的待校验编码
     * @since 1.0.0
     */
    public static Set<String> addedCodes(Object current, Object previous) {
        if (current == null || Objects.equals(current, previous)) {
            return Collections.emptySet();
        }
        Set<String> added = new LinkedHashSet<>();
        Map<Object, Integer> retained = new HashMap<>();
        for (Object old : elements(previous)) {
            retained.merge(old, 1, Integer::sum);
        }
        for (Object value : elements(current)) {
            int count = retained.getOrDefault(value, 0);
            if (count > 0) {
                retained.put(value, count - 1);
            } else {
                added.add(value == null ? null : value.toString());
            }
        }
        return added;
    }

    /** 单选与多选使用同一套精确比较规则。 */
    private static Collection<?> elements(Object value) {
        if (value == null) {
            return Collections.emptyList();
        }
        return value instanceof Collection ? (Collection<?>) value : Collections.singleton(value);
    }

    /**
     * 写入前逐类型校验，失败时将业务异常交给调用方。
     *
     * @param validator 当前租户的字典校验服务
     * @since 1.0.0
     */
    public void validate(DictDataValidator validator) {
        changes.forEach(validator::validateDictDataList);
    }
}
