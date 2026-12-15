package com.ruoyi.workflow.listener.service;

import com.ruoyi.workflow.listener.model.vo.BpmProcessListenerPageReqVO;
import com.ruoyi.workflow.listener.model.vo.BpmProcessListenerSaveReqVO;
import jakarta.validation.*;
import com.ruoyi.workflow.listener.model.entity.BpmProcessListenerDO;
import com.ruoyi.common.model.PageResult;

/**
 * BPM 流程监听器服务接口。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public interface BpmProcessListenerService {

    /**
     * 创建流程监听器。
     *
     * @param createReqVO 创建信息
     * @return 编号
     * @since 1.0.0
     */
    Long createProcessListener(@Valid BpmProcessListenerSaveReqVO createReqVO);

    /**
     * 更新流程监听器。
     *
     * @param updateReqVO 更新信息
     * @since 1.0.0
     */
    void updateProcessListener(@Valid BpmProcessListenerSaveReqVO updateReqVO);

    /**
     * 删除流程监听器。
     *
     * @param id 编号
     * @since 1.0.0
     */
    void deleteProcessListener(Long id);

    /**
     * 获取流程监听器。
     *
     * @param id 编号
     * @return 流程监听器
     * @since 1.0.0
     */
    BpmProcessListenerDO getProcessListener(Long id);

    /**
     * 获取流程监听器分页。
     *
     * @param pageReqVO 分页查询
     * @return 流程监听器分页
     * @since 1.0.0
     */
    PageResult<BpmProcessListenerDO> getProcessListenerPage(BpmProcessListenerPageReqVO pageReqVO);

}