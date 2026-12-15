package com.ruoyi.workflow.task.service;

import com.ruoyi.workflow.task.api.BpmProcessTaskApi;

import com.ruoyi.workflow.task.service.BpmTaskUpdateService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 流程任务 接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class BpmProcessTaskApiImpl implements BpmProcessTaskApi {

    /**
     * 流程任务实例变更服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmTaskUpdateService taskUpdateService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void triggerTask(String processInstanceId, String taskDefineKey) {
        taskUpdateService.triggerTask(processInstanceId, taskDefineKey);
    }

}
