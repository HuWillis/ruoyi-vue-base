package com.ruoyi.workflow.instance.service;

import com.ruoyi.workflow.instance.api.BpmProcessInstanceApi;

import com.ruoyi.workflow.instance.api.dto.BpmProcessInstanceCreateReqDTO;
import com.ruoyi.workflow.instance.model.vo.BpmProcessInstanceCancelReqVO;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Map;

/**
 * Flowable 流程实例 接口实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class BpmProcessInstanceApiImpl implements BpmProcessInstanceApi {

    /**
     * 流程实例变更服务。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessInstanceUpdateService processInstanceUpdateService;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String createProcessInstance(Long userId, @Valid BpmProcessInstanceCreateReqDTO reqDTO) {
        return processInstanceUpdateService.createProcessInstance(userId, reqDTO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void cancelProcessInstanceByStartUser(Long userId, String processInstanceId, String reason) {
        processInstanceUpdateService.cancelProcessInstanceByStartUser(userId,
                new BpmProcessInstanceCancelReqVO().setId(processInstanceId).setReason(reason));
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateProcessInstanceVariables(String processInstanceId, Map<String, Object> variables) {
        processInstanceUpdateService.updateProcessInstanceVariables(processInstanceId, variables);
    }

}
