package com.ruoyi.workflow.form.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Assert;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.common.util.object.BeanUtils;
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

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createForm(BpmFormSaveReqVO createReqVO) {
        this.validateFields(createReqVO.getFields());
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
        validateFields(updateReqVO.getFields());
        validateFormExists(updateReqVO.getId());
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
     * @since 1.0.0
     */
    private void validateFormExists(Long id) {
        if (formMapper.selectById(id) == null) {
            throw exception(ErrorCodeConstants.FORM_NOT_EXISTS);
        }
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
     * 校验 Field，避免 field 重复。
     *
     * <p>
     * 表单项是 form-create 的组件规则（JSON）：字段名为 field，标题为 title，布局组件的字段在 children 中，
     * 解析方式与审批时一致，见 {@link FlowableUtils#parseFormFieldRules(JsonNode, java.util.function.BiConsumer)}；
     * 另外，联动规则新增的字段也参与校验，见 {@link #validateFieldRules(JsonNode, Map)}。
     * 子表单（表格表单、子表单）的子字段属于子表单的值，与顶层字段的作用域不同，所以不参与校验
     *
     * @param fields field 数组
     * @since 1.0.0
     */
    private void validateFields(List<String> fields) {
        if (CollUtil.isEmpty(fields)) {
            return;
        }
        // key 是 field，value 是组件规则。已经存在时，说明 field 重复
        Map<String, JsonNode> fieldRules = new HashMap<>();
        for (String field : fields) {
            JsonNode rule = JsonUtils.parseTree(field);
            Assert.notNull(rule);
            validateFieldRules(rule, fieldRules);
        }
    }

    /**
     * 校验组件规则中的字段，与已有的字段不重复。
     *
     * <p>
     * 联动规则 control[].rule 中的组件，由 form-create 插入到当前组件之后（默认）、指定组件的前后（prepend、append）或 children 中（child），
     * 按与当前组件属于同一个作用域校验；第一个元素为字符串时，整组为已有组件的引用（只控制显示、禁用等），不需要校验
     *
     * @param rule 组件规则
     * @param fieldRules 已有的字段规则，key 是 field
     * @since 1.0.0
     */
    private static void validateFieldRules(JsonNode rule, Map<String, JsonNode> fieldRules) {
        FlowableUtils.parseFormFieldRules(rule, (fieldName, fieldRule) -> {
            JsonNode oldRule = fieldRules.putIfAbsent(fieldName, fieldRule);
            if (oldRule != null) {
                throw exception(ErrorCodeConstants.FORM_FIELD_REPEAT, JsonUtils.getText(oldRule, "title"),
                        JsonUtils.getText(fieldRule, "title"), fieldName);
            }
            // 联动规则：只有字段组件，才能按值联动
            JsonNode controls = fieldRule.get("control");
            if (controls == null || !controls.isArray()) {
                return;
            }
            controls.forEach(control -> {
                JsonNode controlRules = control.get("rule");
                if (controlRules != null && controlRules.isArray() && !controlRules.path(0).isTextual()) {
                    controlRules.forEach(controlRule -> validateFieldRules(controlRule, fieldRules));
                }
            });
        });
    }

}
