package com.ruoyi.workflow.listener.service;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.workflow.listener.model.vo.BpmProcessListenerPageReqVO;
import com.ruoyi.workflow.listener.model.vo.BpmProcessListenerSaveReqVO;
import com.ruoyi.workflow.listener.model.entity.BpmProcessListenerDO;
import com.ruoyi.workflow.listener.mapper.BpmProcessListenerMapper;
import com.ruoyi.workflow.listener.model.enums.BpmProcessListenerTypeEnum;
import com.ruoyi.workflow.listener.model.enums.BpmProcessListenerValueTypeEnum;
import jakarta.annotation.Resource;
import org.flowable.engine.delegate.JavaDelegate;
import org.flowable.engine.delegate.TaskListener;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.*;

/**
 * BPM 流程监听器服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
public class BpmProcessListenerServiceImpl implements BpmProcessListenerService {

    /**
     * BPM 流程监听器数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private BpmProcessListenerMapper processListenerMapper;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long createProcessListener(BpmProcessListenerSaveReqVO createReqVO) {
        validateCreateProcessListenerValue(createReqVO);
        BpmProcessListenerDO processListener = BeanUtils.toBean(createReqVO, BpmProcessListenerDO.class);
        processListenerMapper.insert(processListener.setProcessListenerId(null));
        return processListener.getProcessListenerId();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateProcessListener(BpmProcessListenerSaveReqVO updateReqVO) {
        validateProcessListenerExists(updateReqVO.getId());
        validateCreateProcessListenerValue(updateReqVO);
        BpmProcessListenerDO updateObj = BeanUtils.toBean(updateReqVO, BpmProcessListenerDO.class);
        processListenerMapper.updateById(updateObj);
    }

    /**
     * 校验创建流程监听器值。
     *
     * @param createReqVO 管理端BPM 流程监听器新增/修改
     * @since 1.0.0
     */
    private void validateCreateProcessListenerValue(BpmProcessListenerSaveReqVO createReqVO) {
        // class 类型
        if (createReqVO.getValueType().equals(BpmProcessListenerValueTypeEnum.CLASS.getType())) {
            try {
                Class<?> clazz = Class.forName(createReqVO.getValue());
                if (createReqVO.getType().equals(BpmProcessListenerTypeEnum.EXECUTION.getType())
                    && !JavaDelegate.class.isAssignableFrom(clazz)) {
                    throw exception(PROCESS_LISTENER_CLASS_IMPLEMENTS_ERROR, createReqVO.getValue(),
                            JavaDelegate.class.getName());
                } else if (createReqVO.getType().equals(BpmProcessListenerTypeEnum.TASK.getType())
                    && !TaskListener.class.isAssignableFrom(clazz)) {
                    throw exception(PROCESS_LISTENER_CLASS_IMPLEMENTS_ERROR, createReqVO.getValue(),
                            TaskListener.class.getName());
                }
            } catch (ClassNotFoundException e) {
                throw exception(PROCESS_LISTENER_CLASS_NOT_FOUND, createReqVO.getValue());
            }
            return;
        }
        // 表达式
        if (!StrUtil.startWith(createReqVO.getValue(), "${") || !StrUtil.endWith(createReqVO.getValue(), "}")) {
            throw exception(PROCESS_LISTENER_EXPRESSION_INVALID, createReqVO.getValue());
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void deleteProcessListener(Long id) {
        validateProcessListenerExists(id);
        processListenerMapper.deleteById(id);
    }

    /**
     * 校验流程监听器是否存在。
     *
     * @param id 编号
     * @since 1.0.0
     */
    private void validateProcessListenerExists(Long id) {
        if (processListenerMapper.selectById(id) == null) {
            throw exception(PROCESS_LISTENER_NOT_EXISTS);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public BpmProcessListenerDO getProcessListener(Long id) {
        return processListenerMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<BpmProcessListenerDO> getProcessListenerPage(BpmProcessListenerPageReqVO pageReqVO) {
        return processListenerMapper.selectPage(pageReqVO);
    }

}