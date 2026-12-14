package com.ruoyi.workflow.listener.service;

import com.ruoyi.common.enums.CommonStatusEnum;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.framework.test.core.util.AssertUtils;
import com.ruoyi.framework.test.core.util.RandomUtils;
import com.ruoyi.workflow.listener.model.vo.BpmProcessListenerSaveReqVO;
import com.ruoyi.workflow.listener.mapper.BpmProcessListenerMapper;
import com.ruoyi.workflow.listener.model.enums.BpmProcessListenerTypeEnum;
import com.ruoyi.workflow.listener.model.enums.BpmProcessListenerValueTypeEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_LISTENER_CLASS_IMPLEMENTS_ERROR;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_LISTENER_CLASS_NOT_FOUND;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_LISTENER_EXPRESSION_INVALID;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_LISTENER_NOT_EXISTS;

/**
 * {@link BpmProcessListenerServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(BpmProcessListenerServiceImpl.class)
public class BpmProcessListenerServiceImplTest extends BaseDbUnitTest {

    /**
     * 流程监听器服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessListenerServiceImpl processListenerService;
    /**
     * BPM 流程监听器数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessListenerMapper processListenerMapper;

    /**
     * 逐项核对 createProcessListener 在 class_success 场景下处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessListener_class_success() {
        BpmProcessListenerSaveReqVO reqVO = randomRequest()
                .setType(BpmProcessListenerTypeEnum.EXECUTION.getType())
                .setValueType(BpmProcessListenerValueTypeEnum.CLASS.getType())
                .setValue("com.ruoyi.workflow.engine.listener.demo.exection.DemoDelegateClassExecutionListener");

        Long listenerId = processListenerService.createProcessListener(reqVO);
        Assertions.assertNotNull(listenerId);
        Assertions.assertTrue(listenerId > 9_007_199_254_740_991L);
        Assertions.assertNotEquals(reqVO.getId(), listenerId);
        AssertUtils.assertPojoEquals(reqVO.setId(listenerId), processListenerMapper.selectById(listenerId));
    }

    /**
     * 验证 createProcessListener 在 expression_success 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessListener_expression_success() {
        BpmProcessListenerSaveReqVO reqVO = randomRequest()
                .setValueType(BpmProcessListenerValueTypeEnum.EXPRESSION.getType()).setValue("${listener.handle}");

        Long listenerId = processListenerService.createProcessListener(reqVO);
        Assertions.assertNotNull(listenerId);
    }

    /**
     * 验证 createProcessListener 在 classNotFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessListener_classNotFound() {
        BpmProcessListenerSaveReqVO reqVO = randomRequest().setValueType(BpmProcessListenerValueTypeEnum.CLASS.getType())
                .setValue("com.ruoyi.workflow.NotExistsListener");

        AssertUtils.assertServiceException(() -> processListenerService.createProcessListener(reqVO),
                PROCESS_LISTENER_CLASS_NOT_FOUND, reqVO.getValue());
    }

    /**
     * 验证 createProcessListener 在 classNotImplements 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessListener_classNotImplements() {
        BpmProcessListenerSaveReqVO reqVO = randomRequest().setValueType(BpmProcessListenerValueTypeEnum.CLASS.getType())
                .setValue(String.class.getName());

        AssertUtils.assertServiceException(() -> processListenerService.createProcessListener(reqVO),
                PROCESS_LISTENER_CLASS_IMPLEMENTS_ERROR, reqVO.getValue(),
                org.flowable.engine.delegate.TaskListener.class.getName());
    }

    /**
     * 验证 createProcessListener 在 expressionInvalid 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateProcessListener_expressionInvalid() {
        BpmProcessListenerSaveReqVO reqVO = randomRequest().setValueType(BpmProcessListenerValueTypeEnum.EXPRESSION.getType())
                .setValue("listener.handle");

        AssertUtils.assertServiceException(() -> processListenerService.createProcessListener(reqVO),
                PROCESS_LISTENER_EXPRESSION_INVALID, reqVO.getValue());
    }

    /**
     * 验证 deleteProcessListener 目标不存在时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testDeleteProcessListener_notExists() {
        Long id = RandomUtils.randomLongId();

        AssertUtils.assertServiceException(() -> processListenerService.deleteProcessListener(id),
                PROCESS_LISTENER_NOT_EXISTS);
    }

    /**
     * 为测试构造请求对象。
     *
     * @return 管理端BPM 流程监听器新增/修改
     * @since 1.0.0
     */
    private static BpmProcessListenerSaveReqVO randomRequest() {
        return RandomUtils.randomPojo(BpmProcessListenerSaveReqVO.class, o -> {
            o.setStatus(CommonStatusEnum.ENABLE.getStatus());
            o.setType(BpmProcessListenerTypeEnum.TASK.getType());
            o.setEvent("create");
        });
    }

}
