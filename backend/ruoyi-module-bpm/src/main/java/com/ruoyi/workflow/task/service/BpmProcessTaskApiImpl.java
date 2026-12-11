package com.ruoyi.workflow.task.service;

import com.ruoyi.workflow.task.api.BpmProcessTaskApi;

import com.ruoyi.workflow.task.service.BpmTaskUpdateService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

/**
 * 流程任务 Api 实现类
 *
 * @author jason
 */
@Service
@Validated
public class BpmProcessTaskApiImpl implements BpmProcessTaskApi {

    @Resource
    private BpmTaskUpdateService taskUpdateService;

    @Override
    public void triggerTask(String processInstanceId, String taskDefineKey) {
        taskUpdateService.triggerTask(processInstanceId, taskDefineKey);
    }

}
