package com.ruoyi.workflow.form.service;

import cn.hutool.core.util.RandomUtil;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.system.dict.api.DictDataApi;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.workflow.form.model.vo.BpmFormSaveReqVO;
import com.ruoyi.workflow.form.model.vo.BpmFormPageReqVO;
import com.ruoyi.workflow.form.model.entity.BpmFormDO;
import com.ruoyi.workflow.form.mapper.BpmFormMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomLongId;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.FORM_FIELD_REPEAT;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.FORM_NOT_EXISTS;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * {@link BpmFormServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(BpmFormServiceImpl.class)
public class BpmFormServiceTest extends BaseDbUnitTest {

    /**
     * 表单服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmFormServiceImpl formService;
    /**
     * 动态表单数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmFormMapper formMapper;

    /** 表单服务只负责识别新绑定，启停状态由系统模块判定。 */
    @MockitoBean
    private DictDataApi dictDataApi;

    /** 旧表单保留原绑定，新增联动字段时仍须检查字典类型。 */
    @Test
    void checkLinkedBindingOnLegacyTrigger() {
        String legacy = "{\"type\":\"switch\",\"key\":\"flag\",\"control\":[{\"value\":true,\"rule\":["
                + "{\"type\":\"DictSelect\",\"field\":\"priority\",\"props\":{\"dictType\":\"old\"}}]}]}";
        BpmFormDO original = randomPojo(BpmFormDO.class, row -> row.setFields(ImmutableList.of(legacy)));
        formMapper.insert(original);
        doThrow(new IllegalArgumentException("停用")).when(dictDataApi).validateDictTypeEnabled("old");
        formService.updateForm(buildFormSaveReqVO(legacy.replace("\"key\"", "\"field\"")).setId(original.getFormId()));
        String layout = "{\"type\":\"fcRow\",\"key\":\"note\",\"children\":[{\"field\":\"note\"}]}";
        formService.updateForm(buildFormSaveReqVO(legacy, layout).setId(original.getFormId()));
        verifyNoInteractions(dictDataApi);
        assertThrows(IllegalArgumentException.class, () -> formService.createForm(buildFormSaveReqVO(legacy)));
    }

    /** 新绑定要校验，原字段绑定停用后仍能维护表单的其他内容。 */
    @Test
    void checkNewLinkedBindingsByFieldPath() {
        String priority = "{\"type\":\"DictSelect\",\"field\":\"priority\",\"props\":{\"dictType\":\"old\"}}";
        String linked = "{\"type\":\"group\",\"field\":\"items\",\"props\":{\"rule\":["
                + "{\"field\":\"flag\",\"control\":[{\"rule\":[" + priority + "]}]}]}}";
        BpmFormDO original = randomPojo(BpmFormDO.class, row -> row.setFields(ImmutableList.of(priority)));
        formMapper.insert(original);
        doThrow(new IllegalArgumentException("停用")).when(dictDataApi).validateDictTypeEnabled("old");
        String legacy = priority.replace("\"field\"", "\"key\"");
        formService.updateForm(buildFormSaveReqVO(legacy).setId(original.getFormId()));
        formService.updateForm(buildFormSaveReqVO(priority).setId(original.getFormId()));
        verifyNoInteractions(dictDataApi);
        assertThrows(IllegalArgumentException.class, () -> formService.createForm(buildFormSaveReqVO(legacy)));
        assertThrows(IllegalArgumentException.class, () -> formService.createForm(buildFormSaveReqVO(linked)));
        assertThrows(IllegalArgumentException.class, () -> formService.updateForm(
                buildFormSaveReqVO(priority, linked).setId(original.getFormId())));
        assertEquals(ImmutableList.of(priority), formMapper.selectById(original.getFormId()).getFields());
    }

    /**
     * 验证 createForm 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateForm_success() {
        BpmFormSaveReqVO reqVO = randomPojo(BpmFormSaveReqVO.class, o -> {
            o.setConf("{}");
            o.setFields(randomFields());
        });

        Long formId = formService.createForm(reqVO);
        assertNotNull(formId);
        BpmFormDO form = formMapper.selectById(formId);
        assertTrue(formId > 9_007_199_254_740_991L);
        assertNotEquals(reqVO.getId(), formId);
        assertPojoEquals(reqVO.setId(formId), form);
    }

    /**
     * 核对 createForm 在 fieldRepeat 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateForm_fieldRepeat() {
        // 调用，并断言异常：顶层字段重复
        assertServiceException(() -> formService.createForm(buildFormSaveReqVO(
                        "{\"type\":\"input\",\"field\":\"amount\",\"title\":\"金额\"}",
                        "{\"type\":\"inputNumber\",\"field\":\"amount\",\"title\":\"数量\"}")),
                FORM_FIELD_REPEAT, "金额", "数量", "amount");
        // 新旧设计器中同名字段共享一个流程变量。
        assertServiceException(() -> formService.createForm(buildFormSaveReqVO(
                        "{\"type\":\"input\",\"key\":\"amount\",\"title\":\"金额\"}",
                        "{\"type\":\"inputNumber\",\"field\":\"amount\",\"title\":\"数量\"}")),
                FORM_FIELD_REPEAT, "金额", "数量", "amount");
        // 调用，并断言异常：布局组件 children 中的字段，与顶层字段重复
        assertServiceException(() -> formService.createForm(buildFormSaveReqVO(
                        "{\"type\":\"input\",\"field\":\"amount\",\"title\":\"金额\"}",
                        "{\"type\":\"fcRow\",\"children\":[{\"type\":\"col\",\"children\":"
                                + "[{\"type\":\"input\",\"field\":\"amount\",\"title\":\"行内金额\"}]}]}")),
                FORM_FIELD_REPEAT, "金额", "行内金额", "amount");
        // 调用，并断言异常：同一个布局组件 children 中的字段重复
        assertServiceException(() -> formService.createForm(buildFormSaveReqVO(
                        "{\"type\":\"fcRow\",\"children\":[{\"type\":\"input\",\"field\":\"remark\",\"title\":\"备注 1\"},"
                                + "{\"type\":\"input\",\"field\":\"remark\",\"title\":\"备注 2\"}]}")),
                FORM_FIELD_REPEAT, "备注 1", "备注 2", "remark");
        assertEquals(0L, formMapper.selectCount());
    }

    /**
     * 逐项核对 createForm 在 fieldScope 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateForm_fieldScope() {
        // 准备参数：布局组件没有 field
        BpmFormSaveReqVO layoutReqVO = buildFormSaveReqVO("{\"field\":\"a\"}",
                "{\"type\":\"fcRow\",\"children\":[{\"field\":\"b\"}]}");
        // 准备参数：表格表单、子表单的子字段与顶层字段同名，属于不同的作用域
        BpmFormSaveReqVO subFormReqVO = buildFormSaveReqVO("{\"field\":\"a\"}",
                "{\"type\":\"tableForm\",\"field\":\"t\",\"props\":{\"columns\":[{\"rule\":[{\"field\":\"a\"}]}]}}",
                "{\"type\":\"group\",\"field\":\"g\",\"props\":{\"rule\":[{\"field\":\"a\"}]}}");

        Long layoutFormId = formService.createForm(layoutReqVO);
        Long subFormId = formService.createForm(subFormReqVO);
        assertTrue(layoutFormId > 9_007_199_254_740_991L);
        assertNotEquals(layoutReqVO.getId(), layoutFormId);
        assertPojoEquals(layoutReqVO.setId(layoutFormId), formMapper.selectById(layoutFormId));
        assertTrue(subFormId > 9_007_199_254_740_991L);
        assertNotEquals(subFormReqVO.getId(), subFormId);
        assertPojoEquals(subFormReqVO.setId(subFormId), formMapper.selectById(subFormId));
    }

    /**
     * 核对 createForm 在 controlFieldRepeat 场景下的返回值。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateForm_controlFieldRepeat() {
        // 调用，并断言异常：联动规则新增的字段，与顶层字段重复
        assertServiceException(() -> formService.createForm(buildFormSaveReqVO(
                        "{\"type\":\"input\",\"field\":\"amount\",\"title\":\"金额\"}",
                        "{\"type\":\"switch\",\"field\":\"enable\",\"title\":\"启用\",\"control\":[{\"value\":true,\"rule\":"
                                + "[{\"type\":\"input\",\"field\":\"amount\",\"title\":\"联动金额\"}]}]}")),
                FORM_FIELD_REPEAT, "金额", "联动金额", "amount");
        // 调用，并断言异常：联动规则新增的布局组件（插入到 children 中），其中的字段与顶层字段重复
        assertServiceException(() -> formService.createForm(buildFormSaveReqVO(
                        "{\"type\":\"input\",\"field\":\"amount\",\"title\":\"金额\"}",
                        "{\"type\":\"switch\",\"field\":\"enable\",\"title\":\"启用\",\"control\":[{\"value\":true,\"child\":true,\"rule\":"
                                + "[{\"type\":\"fcRow\",\"children\":[{\"type\":\"input\",\"field\":\"amount\",\"title\":\"行内金额\"}]}]}]}")),
                FORM_FIELD_REPEAT, "金额", "行内金额", "amount");
        assertEquals(0L, formMapper.selectCount());
    }

    /**
     * 逐项核对 createForm 在 controlFieldScope 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateForm_controlFieldScope() {
        // 准备参数：联动规则为字符串时，是已有字段的引用
        BpmFormSaveReqVO refReqVO = buildFormSaveReqVO("{\"field\":\"a\"}",
                "{\"field\":\"s\",\"control\":[{\"value\":1,\"rule\":[\"a\"]}]}");
        // 准备参数：联动规则新增的字段，与表格表单的子字段同名，属于不同的作用域
        BpmFormSaveReqVO subFormReqVO = buildFormSaveReqVO(
                "{\"field\":\"s\",\"control\":[{\"value\":1,\"rule\":[{\"field\":\"b\"}]}]}",
                "{\"type\":\"tableForm\",\"field\":\"t\",\"props\":{\"columns\":[{\"rule\":[{\"field\":\"b\"}]}]}}");

        Long refFormId = formService.createForm(refReqVO);
        Long subFormId = formService.createForm(subFormReqVO);
        assertTrue(refFormId > 9_007_199_254_740_991L);
        assertNotEquals(refReqVO.getId(), refFormId);
        assertPojoEquals(refReqVO.setId(refFormId), formMapper.selectById(refFormId));
        assertTrue(subFormId > 9_007_199_254_740_991L);
        assertNotEquals(subFormReqVO.getId(), subFormId);
        assertPojoEquals(subFormReqVO.setId(subFormId), formMapper.selectById(subFormId));
    }

    /**
     * 验证 updateForm 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateForm_success() {
        BpmFormDO dbForm = randomPojo(BpmFormDO.class, o -> {
            o.setConf("{}");
            o.setFields(randomFields());
        });
        formMapper.insert(dbForm);// @Sql: 先插入出一条存在的数据
        BpmFormSaveReqVO reqVO = randomPojo(BpmFormSaveReqVO.class, o -> {
            o.setId(dbForm.getFormId()); // 设置更新的 ID
            o.setConf("{'ruoyi': 'yuanma'}");
            o.setFields(randomFields());
        });

        formService.updateForm(reqVO);
        BpmFormDO form = formMapper.selectById(reqVO.getId()); // 获取最新的
        assertPojoEquals(reqVO, form);
    }

    /**
     * 验证 updateForm 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateForm_notExists() {
        BpmFormSaveReqVO reqVO = randomPojo(BpmFormSaveReqVO.class, o -> {
            o.setConf("{'ruoyi': 'yuanma'}");
            o.setFields(randomFields());
        });

        assertServiceException(() -> formService.updateForm(reqVO), FORM_NOT_EXISTS);
    }

    /**
     * 验证 deleteForm 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteForm_success() {
        BpmFormDO dbForm = randomPojo(BpmFormDO.class);
        formMapper.insert(dbForm);// @Sql: 先插入出一条存在的数据
        Long id = dbForm.getFormId();

        formService.deleteForm(id);
        assertNull(formMapper.selectById(id));
    }

    /**
     * 验证 deleteForm 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteForm_notExists() {
        Long id = randomLongId();

        assertServiceException(() -> formService.deleteForm(id), FORM_NOT_EXISTS);
    }

    /**
     * 逐项核对 getFormPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetFormPage() {
        BpmFormDO dbForm = randomPojo(BpmFormDO.class, o -> { // 等会查询到
            o.setName("芋道源码");
        });
        formMapper.insert(dbForm);
        // 测试 name 不匹配
        formMapper.insert(cloneIgnoreId(dbForm, o -> o.setName("源码")));
        BpmFormPageReqVO reqVO = new BpmFormPageReqVO();
        reqVO.setName("芋道");

        PageResult<BpmFormDO> pageResult = formService.getFormPage(reqVO);
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(dbForm, pageResult.getList().get(0));
    }

    /**
     * 随机 form-create 的表单项，field 不重复。
     *
     * @return 匹配记录列表
     * @since 1.0.0
     */
    private List<String> randomFields() {
        int size = RandomUtil.randomInt(1, 3);
        return Stream.iterate(0, i -> i + 1).limit(size)
                .map(i -> JsonUtils.toJsonString(ImmutableMap.of("type", "input", "field", "field" + i,
                        "title", RandomUtil.randomString(4))))
                .collect(Collectors.toList());
    }

    /**
     * 构建表单保存请求参数。
     *
     * @param fields 字段列表
     * @return 表单保存请求参数
     * @since 1.0.0
     */
    private static BpmFormSaveReqVO buildFormSaveReqVO(String... fields) {
        BpmFormSaveReqVO reqVO = randomPojo(BpmFormSaveReqVO.class, o -> o.setConf("{}"));
        reqVO.setFields(ImmutableList.copyOf(fields));
        return reqVO;
    }

}
