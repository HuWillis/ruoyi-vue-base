package com.ruoyi.workflow.form.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.workflow.form.model.vo.BpmFormPageReqVO;
import com.ruoyi.workflow.form.model.vo.BpmFormSaveReqVO;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import com.ruoyi.workflow.form.mapper.BpmFormMapper;
import com.ruoyi.workflow.common.constants.ErrorCodeConstants;
import com.ruoyi.workflow.engine.util.FlowableUtils;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.*;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;

/**
 * 动态表单服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class BpmFormServiceImpl implements BpmFormService {

    /**
     * 动态表单数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmFormMapper formMapper;

    /** 校验新增的主表、子表及联动字典绑定。 */
    @Resource
    private DictDataApi dictDataApi;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createForm(BpmFormSaveReqVO createReqVO) {
        validateFields(createReqVO.getFields(), null);
        BpmFormDO form = BeanUtils.toBean(createReqVO, BpmFormDO.class);
        formMapper.insert(form.setFormId(null));
        return form.getFormId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateForm(BpmFormSaveReqVO updateReqVO) {
        BpmFormDO previous = validateFormExists(updateReqVO.getId());
        validateFields(updateReqVO.getFields(), previous.getFields());
        BpmFormDO updateObj = BeanUtils.toBean(updateReqVO, BpmFormDO.class);
        formMapper.updateById(updateObj);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteForm(Long id) {
        this.validateFormExists(id);
        formMapper.deleteById(id);
    }

    /**
     * 校验表单是否存在。
     *
     * @param id 编号
     * @return 当前租户的原表单
     * @since 1.0.0
     */
    private BpmFormDO validateFormExists(Long id) {
        BpmFormDO form = formMapper.selectById(id);
        if (form == null) {
            throw exception(ErrorCodeConstants.FORM_NOT_EXISTS);
        }
        return form;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public BpmFormDO getForm(Long id) {
        return formMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<BpmFormDO> getFormList() {
        return formMapper.selectList();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public List<BpmFormDO> getFormList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return formMapper.selectByIds(ids);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<BpmFormDO> getFormPage(BpmFormPageReqVO pageReqVO) {
        return formMapper.selectPage(pageReqVO);
    }

    /**
     * 表单保存只校验新增的字典绑定。原有类型停用后，其他字段仍可修改。
     *
     * @param fields 新表单的字段规则
     * @param previous 原表单的字段规则，新增时为空
     * @since 1.0.0
     */
    private void validateFields(List<String> fields, List<String> previous) {
        Map<String, Set<List<String>>> bindings = readBindings(fields, true);
        if (bindings.isEmpty()) {
            return;
        }
        Map<String, Set<List<String>>> original = readBindings(previous, false);
        bindings.forEach((type, paths) -> {
            if (!original.getOrDefault(type, Collections.emptySet()).containsAll(paths)) {
                dictDataApi.validateDictTypeEnabled(type);
            }
        });
    }

    /**
     * 每个类型记录所有绑定路径。联动新增的字段与触发字段同属一个作用域，
     * 子表字段不参与顶层表单的重名检查。
     *
     * @param fields 表单字段规则
     * @param checkDuplicates 仅对本次提交执行顶层字段重名检查
     * @return 按字典类型聚合的绑定路径
     * @since 1.0.0
     */
    private static Map<String, Set<List<String>>> readBindings(List<String> fields, boolean checkDuplicates) {
        if (CollUtil.isEmpty(fields)) {
            return Collections.emptyMap();
        }
        Map<String, Set<List<String>>> bindings = new LinkedHashMap<>();
        Map<String, JsonNode> fieldRules = new HashMap<>();
        for (String field : fields) {
            JsonNode rule = JsonUtils.parseTree(field);
            Assert.notNull(rule);
            BpmFormDictValidator.visitFields(rule, (name, child) -> {
                if (checkDuplicates) {
                    JsonNode oldRule = fieldRules.putIfAbsent(name, child);
                    if (oldRule != null) {
                        throw exception(ErrorCodeConstants.FORM_FIELD_REPEAT, JsonUtils.getText(oldRule, "title"),
                                JsonUtils.getText(child, "title"), name);
                    }
                }
                collectBindings(bindings, Collections.singletonList(name), child);
            });
        }
        return bindings;
    }

    /** 使用完整字段路径区分主表与不同子表的同名绑定，避免字段名中含点时发生碰撞。 */
    private static void collectBindings(Map<String, Set<List<String>>> bindings, List<String> path, JsonNode rule) {
        if ("DictSelect".equalsIgnoreCase(rule.path("type").asText())) {
            String type = rule.path("dictType").asText(rule.path("props").path("dictType").asText());
            bindings.computeIfAbsent(type, key -> new LinkedHashSet<>()).add(path);
            return;
        }
        Iterable<JsonNode> children = "subForm".equalsIgnoreCase(rule.path("type").asText())
                ? rule.path("props").path("rule") : FlowableUtils.getSubFormFieldRules(rule);
        if (children == null) {
            return;
        }
        for (JsonNode child : children) {
            FlowableUtils.parseFormFieldRulesWithControls(child, (key, nested) -> {
                List<String> nestedPath = new ArrayList<>(path);
                nestedPath.add(key);
                collectBindings(bindings, nestedPath, nested);
            });
        }
    }

}
