package com.ruoyi.workflow.expression.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.framework.test.core.util.AssertUtils;
import com.ruoyi.framework.test.core.util.RandomUtils;
import com.ruoyi.workflow.expression.model.vo.BpmProcessExpressionPageReqVO;
import com.ruoyi.workflow.expression.model.vo.BpmProcessExpressionSaveReqVO;
import com.ruoyi.workflow.expression.model.entity.BpmProcessExpressionDO;
import com.ruoyi.workflow.expression.mapper.BpmProcessExpressionMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_EXPRESSION_NOT_EXISTS;

/**
 * {@link BpmProcessExpressionServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(BpmProcessExpressionServiceImpl.class)
public class BpmProcessExpressionServiceImplTest extends BaseDbUnitTest {

    /**
     * 流程表达式服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessExpressionServiceImpl processExpressionService;
    /**
     * BPM 流程表达式数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessExpressionMapper processExpressionMapper;

    /**
     * 验证 createProcessExpression 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessExpression_success() {
        BpmProcessExpressionSaveReqVO reqVO = RandomUtils.randomPojo(BpmProcessExpressionSaveReqVO.class)
                .setId(null);

        Long expressionId = processExpressionService.createProcessExpression(reqVO);
        Assertions.assertNotNull(expressionId);
        AssertUtils.assertPojoEquals(reqVO, processExpressionMapper.selectById(expressionId), "id");
    }

    /**
     * 验证 updateProcessExpression 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateProcessExpression_success() {
        BpmProcessExpressionDO dbExpression = RandomUtils.randomPojo(BpmProcessExpressionDO.class);
        processExpressionMapper.insert(dbExpression);
        BpmProcessExpressionSaveReqVO reqVO = RandomUtils.randomPojo(BpmProcessExpressionSaveReqVO.class)
                .setId(dbExpression.getProcessExpressionId());

        processExpressionService.updateProcessExpression(reqVO);
        AssertUtils.assertPojoEquals(reqVO, processExpressionMapper.selectById(dbExpression.getProcessExpressionId()));
    }

    /**
     * 验证 updateProcessExpression 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateProcessExpression_notExists() {
        BpmProcessExpressionSaveReqVO reqVO = RandomUtils.randomPojo(BpmProcessExpressionSaveReqVO.class);

        AssertUtils.assertServiceException(() -> processExpressionService.updateProcessExpression(reqVO),
                PROCESS_EXPRESSION_NOT_EXISTS);
    }

    /**
     * 验证 deleteProcessExpression 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteProcessExpression_success() {
        BpmProcessExpressionDO dbExpression = RandomUtils.randomPojo(BpmProcessExpressionDO.class);
        processExpressionMapper.insert(dbExpression);

        processExpressionService.deleteProcessExpression(dbExpression.getProcessExpressionId());
        Assertions.assertNull(processExpressionMapper.selectById(dbExpression.getProcessExpressionId()));
    }

    /**
     * 验证 deleteProcessExpression 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteProcessExpression_notExists() {
        Long id = RandomUtils.randomLongId();

        AssertUtils.assertServiceException(() -> processExpressionService.deleteProcessExpression(id),
                PROCESS_EXPRESSION_NOT_EXISTS);
    }

    /**
     * 逐项核对 getProcessExpressionPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetProcessExpressionPage() {
        BpmProcessExpressionDO dbExpression = RandomUtils.randomPojo(BpmProcessExpressionDO.class, o -> {
            o.setName("请假审批");
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setCreateTime(buildTime(2023, 2, 2));
        });
        processExpressionMapper.insert(dbExpression);
        processExpressionMapper.insert(cloneIgnoreId(dbExpression, o -> o.setName("报销审批")));
        processExpressionMapper.insert(cloneIgnoreId(dbExpression, o -> o.setStatus(CommonStatusEnum.DISABLE.getStatus())));
        processExpressionMapper.insert(cloneIgnoreId(dbExpression, o -> o.setCreateTime(buildTime(2024, 2, 2))));
        BpmProcessExpressionPageReqVO reqVO = new BpmProcessExpressionPageReqVO();
        reqVO.setName("请假");
        reqVO.setStatus(CommonStatusEnum.ENABLE.getStatus());
        reqVO.setCreateTime(buildBetweenTime(2023, 2, 1, 2023, 2, 28));

        PageResult<BpmProcessExpressionDO> pageResult = processExpressionService.getProcessExpressionPage(reqVO);
        Assertions.assertEquals(1, pageResult.getTotal());
        AssertUtils.assertPojoEquals(dbExpression, pageResult.getList().get(0));
    }

}
