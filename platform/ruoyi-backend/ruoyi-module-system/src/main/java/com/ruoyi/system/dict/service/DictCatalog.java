package com.ruoyi.system.dict.service;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.ruoyi.common.dict.DictEnum;
import com.ruoyi.common.dict.DictItem;
import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageParam;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.system.dict.model.entity.DictDataDO;
import com.ruoyi.system.dict.model.entity.DictTypeDO;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Map;
import java.util.TreeMap;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.system.common.constants.ErrorCodeConstants.DICT_CODE_READ_ONLY;

/**
 * 启动时收集已加载模块的字典。只保留标准定义，租户查询始终在独立对象上合并。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
public class DictCatalog {

    /** 新类型与枚举共用命名规则，存量动态类型按原始编码读取。 */
    static final String TYPE_PATTERN = "[a-z][a-z0-9_]{0,99}";

    /** 按类型编码排序，保证各模块加载顺序不影响管理端分页。 */
    private final Map<String, DictEnum> types = new TreeMap<>();
    /** 标准项按原始编码索引，保留枚举声明顺序。 */
    private final Map<String, Map<String, DictDataDO>> entries = new TreeMap<>();

    /**
     * 只扫描显式标记的枚举，模块之间无需互相依赖。
     *
     * @since 1.0.0
     */
    public DictCatalog() {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(DictEnum.class));
        scanner.findCandidateComponents("com.ruoyi").forEach(bean ->
                register(ClassUtils.resolveClassName(bean.getBeanClassName(), getClass().getClassLoader())));
    }

    /** 在启动阶段发现声明冲突，避免运行期间静默替换已有编码。 */
    private void register(Class<?> source) {
        DictEnum definition = source.getAnnotation(DictEnum.class);
        String type = definition.type();
        if (!source.isEnum() || definition.category() == DictEnum.Category.DYNAMIC
                || !type.matches(TYPE_PATTERN) || types.putIfAbsent(type, definition) != null) {
            throw new IllegalStateException("字典定义无效或重复：" + source.getName());
        }
        Map<String, DictDataDO> items = new LinkedHashMap<>();
        entries.put(type, items);
        for (Object constant : source.getEnumConstants()) {
            Enum<?> value = (Enum<?>) constant;
            DictItem item;
            try {
                item = source.getField(value.name()).getAnnotation(DictItem.class);
            } catch (NoSuchFieldException ex) {
                throw new IllegalStateException(source.getName(), ex);
            }
            BeanWrapper bean = PropertyAccessorFactory.forBeanPropertyAccess(value);
            Object code = bean.getPropertyValue(definition.code());
            String label = item != null && !item.label().isEmpty() ? item.label()
                    : (String) bean.getPropertyValue(definition.label());
            add(items, type, code, label, item, item == null || item.selectable());
        }
        for (DictItem history : definition.history()) {
            add(items, type, history.code(), history.label(), history, false);
        }
    }

    /** 退役值与有效值共用编码空间，禁止复用。 */
    private void add(Map<String, DictDataDO> items, String type, Object code, String label, DictItem item, boolean enabled) {
        if (code == null || StrUtil.isBlank(code.toString()) || StrUtil.isBlank(label) || items.containsKey(code.toString())) {
            throw new IllegalStateException("字典编码或标签无效：" + type + "/" + code);
        }
        items.put(code.toString(), new DictDataDO().setDictType(type).setValue(code.toString()).setLabel(label)
                .setSort(item == null || item.sort() < 0 ? items.size() + 1 : item.sort())
                .setColorType(item == null ? "" : item.color()).setCssClass("")
                .setStatus((enabled ? CommonStatusEnum.ENABLE : CommonStatusEnum.DISABLE).getStatus()));
    }

    /**
     * 分类由声明推导，动态类型无需保存来源字段。
     *
     * @param type 字典类型编码
     * @return 未声明枚举的类型归为动态字典
     * @since 1.0.0
     */
    public DictEnum.Category category(String type) {
        DictEnum definition = type == null ? null : types.get(type.trim().toLowerCase(Locale.ROOT));
        return definition == null ? DictEnum.Category.DYNAMIC : definition.category();
    }

    /**
     * 动态字典写入不得占用标准类型，包括数据库忽略大小写的别名。
     *
     * @param type 待维护的字典类型编码
     * @throws com.ruoyi.common.exception.ServiceException 类型为空或属于标准字典
     * @since 1.0.0
     */
    public void requireDynamic(String type) {
        if (StrUtil.isBlank(type) || category(type) != DictEnum.Category.DYNAMIC) {
            throw exception(DICT_CODE_READ_ONLY);
        }
    }

    /** 按实际注册名查询，禁止数据库的宽松匹配让同一编码出现两种读法。 */
    String resolveType(String type) {
        return category(type) == DictEnum.Category.DYNAMIC ? type : type.trim().toLowerCase(Locale.ROOT);
    }

    /** 标准名称由枚举提供，不能只查询当前租户的动态类型表。 */
    boolean hasStandardName(String name) {
        return types.values().stream().anyMatch(type -> type.name().equalsIgnoreCase(StrUtil.trim(name)));
    }

    /** 标准类型没有租户主键。 */
    DictTypeDO type(String type) {
        String key = resolveType(type);
        DictEnum definition = key == null ? null : types.get(key);
        return definition == null ? null : new DictTypeDO().setType(key).setName(definition.name())
                .setCategory(definition.category().name())
                .setStatus(CommonStatusEnum.ENABLE.getStatus());
    }

    /** 升级期间同编码优先采用枚举，防止重复展示。 */
    List<DictTypeDO> mergeTypes(List<DictTypeDO> rows) {
        List<DictTypeDO> result = new ArrayList<>(rows);
        result.removeIf(row -> types.containsKey(row.getType()));
        types.keySet().forEach(key -> result.add(type(key)));
        return result;
    }

    /** 仅返回副本，避免某个租户的展示配置写回标准项。 */
    DictDataDO item(String type, String value) {
        Map<String, DictDataDO> items = entries.get(type);
        DictDataDO source = items == null ? null : items.get(value);
        return source == null ? null : new DictDataDO().setDictType(type).setValue(value)
                .setLabel(source.getLabel()).setSort(source.getSort()).setStatus(source.getStatus())
                .setColorType(source.getColorType()).setCssClass(source.getCssClass());
    }

    /** 一次合并查询范围内的标准项和租户记录。未知的旧编码只允许回显。 */
    List<DictDataDO> merge(String type, List<DictDataDO> rows) {
        if (type != null && !entries.containsKey(type)) {
            return rows;
        }
        Map<String, Map<String, DictDataDO>> groups = new LinkedHashMap<>();
        if (type == null) {
            entries.forEach((key, values) -> groups.put(key, new LinkedHashMap<>(values)));
        } else {
            groups.put(type, new LinkedHashMap<>(entries.get(type)));
        }
        List<DictDataDO> result = new ArrayList<>(rows);
        for (DictDataDO row : rows) {
            Map<String, DictDataDO> group = groups.get(row.getDictType());
            if (group != null) {
                inherit(row, group.remove(row.getValue()));
            }
        }
        groups.forEach((key, values) -> values.keySet().forEach(value -> result.add(item(key, value))));
        return result;
    }

    /** 只合并展示字段。旧的未知编码可回显，不能进入新表单。 */
    static void inherit(DictDataDO row, DictDataDO base) {
        if (base == null) {
            row.setStatus(CommonStatusEnum.DISABLE.getStatus());
            row.setLabel(Objects.toString(row.getLabel(), row.getValue()));
            row.setSort(row.getSort() == null ? Integer.MAX_VALUE : row.getSort());
            return;
        }
        row.setLabel(Objects.toString(row.getLabel(), base.getLabel()));
        row.setSort(row.getSort() == null ? base.getSort() : row.getSort());
        row.setColorType(Objects.toString(row.getColorType(), base.getColorType()));
        row.setCssClass(Objects.toString(row.getCssClass(), base.getCssClass()));
        if (CommonStatusEnum.isDisable(base.getStatus())) {
            row.setStatus(base.getStatus());
        }
    }

    /**
     * 判断编码是否属于已注册的标准定义。
     *
     * @param type 字典类型编码
     * @param value 字典键值
     * @return 已注册的标准项或已登记的历史项返回 true
     * @since 1.0.0
     */
    public boolean isStandardItem(String type, String value) {
        return entries.containsKey(type) && entries.get(type).containsKey(value);
    }

    /**
     * 生成标准项的展示版本。使用生效字段区分同一秒的修改，使用租户记录编号识别恢复后重建。
     *
     * @param row 已合并默认值的标准项
     * @return 供保存和恢复默认时比较的内容摘要，不用于授权
     * @since 1.0.0
     */
    public static String displayVersion(DictDataDO row) {
        return DigestUtil.sha256Hex(JsonUtils.toJsonString(Arrays.asList(row.getDictType(), row.getValue(),
                row.getDictDataId(), row.getStatus(), row.getLabel(), row.getSort(),
                row.getColorType(), row.getCssClass(), row.getRemark())));
    }

    /** 已注册类型用于在数据库端排除展示差异，避免把它们当作动态选项分页。 */
    Set<String> codes() {
        return Collections.unmodifiableSet(types.keySet());
    }

    /**
     * 合并查询时先展示数据库分页结果，再用数量有限的标准定义补足当前页。
     * 动态数据只加载当前页，导出时返回完整结果。
     *
     * @param <T> 类型或字典项
     * @param request 页码和每页条数
     * @param dynamic 动态数据的当前页
     * @param standard 筛选后的全部标准定义
     * @return 合并后的当前页和总数
     * @since 1.0.0
     */
    static <T> PageResult<T> appendStandardPage(PageParam request, PageResult<T> dynamic, List<T> standard) {
        List<T> result = new ArrayList<>(dynamic.getList());
        long total = dynamic.getTotal() + standard.size();
        if (PageParam.PAGE_SIZE_NONE.equals(request.getPageSize())) {
            result.addAll(standard);
        } else {
            int size = request.getPageSize();
            long start = (long) (request.getPageNo() - 1) * size - dynamic.getTotal();
            int from = (int) Math.min(standard.size(), Math.max(0L, start));
            int to = Math.min(standard.size(), from + size - result.size());
            result.addAll(standard.subList(from, to));
        }
        return new PageResult<>(result, total);
    }

}
