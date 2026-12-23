package com.ruoyi.infra.logger.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.framework.apilog.spi.dto.ApiErrorLogCreateReqDTO;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.common.util.object.BeanUtils;
import com.ruoyi.common.util.string.StrUtils;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.framework.tenant.core.util.TenantUtils;
import com.ruoyi.infra.logger.model.vo.apierrorlog.ApiErrorLogPageReqVO;
import com.ruoyi.infra.logger.model.entity.ApiErrorLogDO;
import com.ruoyi.infra.logger.mapper.ApiErrorLogMapper;
import com.ruoyi.infra.logger.model.enums.ApiErrorLogProcessStatusEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.invalidParamException;
import static com.ruoyi.infra.logger.model.entity.ApiErrorLogDO.REQUEST_PARAMS_MAX_LENGTH;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.API_ERROR_LOG_NOT_FOUND;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.API_ERROR_LOG_PROCESSED;

/**
 * API 错误日志服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
@Validated
@Slf4j
public class ApiErrorLogServiceImpl implements ApiErrorLogService {

    /**
     * API 错误日志数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ApiErrorLogMapper apiErrorLogMapper;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void createApiErrorLog(ApiErrorLogCreateReqDTO createDTO) {
        ApiErrorLogDO apiErrorLog = BeanUtils.toBean(createDTO, ApiErrorLogDO.class)
                .setProcessStatus(ApiErrorLogProcessStatusEnum.INIT.getStatus());
        apiErrorLog.setRequestParams(StrUtils.maxLength(apiErrorLog.getRequestParams(), REQUEST_PARAMS_MAX_LENGTH));
        try {
            if (TenantContextHolder.getTenantId() != null) {
                apiErrorLogMapper.insert(apiErrorLog);
            } else {
                // 极端情况下，上下文中没有租户时，此时忽略租户上下文，避免插入失败！
                TenantUtils.executeIgnore(() -> apiErrorLogMapper.insert(apiErrorLog));
            }
        } catch (Exception ex) {
            // 兜底处理，目前只有 ruoyi-cloud 会发生：https://gitee.com/yudaocode/yudao-cloud-mini/issues/IC1O0A
            log.error("[createApiErrorLog][记录时({}) 发生异常]", createDTO, ex);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public PageResult<ApiErrorLogDO> getApiErrorLogPage(ApiErrorLogPageReqVO pageReqVO) {
        return apiErrorLogMapper.selectPage(pageReqVO);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public ApiErrorLogDO getApiErrorLog(Long id) {
        return apiErrorLogMapper.selectById(id);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void updateApiErrorLogProcess(Long id, Integer processStatus, Long processUserId) {
        if (!ApiErrorLogProcessStatusEnum.DONE.getStatus().equals(processStatus)
                && !ApiErrorLogProcessStatusEnum.IGNORE.getStatus().equals(processStatus)) {
            throw invalidParamException("处理状态只能为已处理或已忽略");
        }
        // 只有第一次处理可以写入结果，避免覆盖另一位处理人的时间和身份。
        int affected = apiErrorLogMapper.update(ApiErrorLogDO.builder().processStatus(processStatus)
                .processUserId(processUserId).processTime(LocalDateTime.now()).build(),
                new LambdaQueryWrapper<ApiErrorLogDO>().eq(ApiErrorLogDO::getApiErrorLogId, id)
                        .eq(ApiErrorLogDO::getProcessStatus, ApiErrorLogProcessStatusEnum.INIT.getStatus()));
        if (affected == 0) {
            throw exception(apiErrorLogMapper.selectById(id) == null ? API_ERROR_LOG_NOT_FOUND : API_ERROR_LOG_PROCESSED);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    @SuppressWarnings("DuplicatedCode")
    public Integer cleanErrorLog(Integer exceedDay, Integer deleteLimit) {
        int count = 0;
        LocalDateTime expireDate = LocalDateTime.now().minusDays(exceedDay);
        // 循环删除，直到没有满足条件的数据
        for (int i = 0; i < Short.MAX_VALUE; i++) {
            int deleteCount = apiErrorLogMapper.deleteByCreateTimeLt(expireDate, deleteLimit);
            count += deleteCount;
            // 达到删除预期条数，说明到底了
            if (deleteCount < deleteLimit) {
                break;
            }
        }
        return count;
    }

}
