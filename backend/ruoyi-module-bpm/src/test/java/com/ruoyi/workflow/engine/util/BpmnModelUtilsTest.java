package com.ruoyi.workflow.engine.util;

import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.model.enums.BpmUserTaskRejectHandlerTypeEnum;
import com.ruoyi.workflow.engine.enums.BpmTaskCandidateStrategyEnum;
import org.flowable.bpmn.model.UserTask;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link BpmnModelUtils} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class BpmnModelUtilsTest {

    /**
     * 验证 addCandidateElements 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCandidateElements_success() {
        UserTask userTask = new UserTask();

        BpmnModelUtils.addCandidateElements(BpmTaskCandidateStrategyEnum.USER.getStrategy(), "1,2", userTask);
        assertEquals(BpmTaskCandidateStrategyEnum.USER.getStrategy(),
                BpmnModelUtils.parseCandidateStrategy(userTask));
        assertEquals("1,2", BpmnModelUtils.parseCandidateParam(userTask));
    }

    /**
     * 验证 addCandidateElements 对空集合的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testCandidateElements_empty() {
        UserTask userTask = new UserTask();

        BpmnModelUtils.addCandidateElements(null, null, userTask);
        assertNull(BpmnModelUtils.parseCandidateStrategy(userTask));
        assertNull(BpmnModelUtils.parseCandidateParam(userTask));
    }

    /**
     * 验证 addTaskRejectElements 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testRejectElements_success() {
        UserTask userTask = new UserTask();
        BpmSimpleModelNodeVO.RejectHandler rejectHandler = new BpmSimpleModelNodeVO.RejectHandler()
                .setType(BpmUserTaskRejectHandlerTypeEnum.RETURN_USER_TASK.getType())
                .setReturnNodeId("approve");

        BpmnModelUtils.addTaskRejectElements(rejectHandler, userTask);
        assertEquals(BpmUserTaskRejectHandlerTypeEnum.RETURN_USER_TASK,
                BpmnModelUtils.parseRejectHandlerType(userTask));
        assertEquals("approve", BpmnModelUtils.parseReturnTaskId(userTask));
    }

    /**
     * 验证 addExtensionElement 在 emptyValue_notAdd 场景下的空值结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testExtensionElement_emptyValue_notAdd() {
        UserTask userTask = new UserTask();

        BpmnModelUtils.addExtensionElement(userTask, "remark", (String) null);
        BpmnModelUtils.addExtensionElementJson(userTask, "config", null);
        BpmnModelUtils.addExtensionElement(userTask, "attributes", Collections.emptyMap());
        assertNull(BpmnModelUtils.parseExtensionElement(userTask, "remark"));
        assertNull(BpmnModelUtils.parseExtensionElement(userTask, "config"));
    }

}
