package com.ruoyi.infra.logger.service;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.framework.apilog.spi.dto.ApiErrorLogCreateReqDTO;
import com.ruoyi.infra.logger.model.vo.apierrorlog.ApiErrorLogPageReqVO;
import com.ruoyi.infra.logger.model.entity.ApiErrorLogDO;
import com.ruoyi.infra.logger.mapper.ApiErrorLogMapper;
import com.ruoyi.infra.logger.model.enums.ApiErrorLogProcessStatusEnum;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;
import java.time.Duration;
import java.util.List;

import static cn.hutool.core.util.RandomUtil.randomEle;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.*;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertServiceException;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomLongId;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.API_ERROR_LOG_NOT_FOUND;
import static com.ruoyi.infra.common.constants.ErrorCodeConstants.API_ERROR_LOG_PROCESSED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 验证 ApiErrorLogServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(ApiErrorLogServiceImpl.class)
public class ApiErrorLogServiceImplTest extends BaseDbUnitTest {

    /**
     * 接口异常日志服务。
     *
     * @since 1.0.0
     */
    @Resource
    private ApiErrorLogServiceImpl apiErrorLogService;

    /**
     * API 错误日志数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ApiErrorLogMapper apiErrorLogMapper;

    /**
     * 逐项核对 getApiErrorLogPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetApiErrorLogPage() {
        ApiErrorLogDO apiErrorLogDO = randomPojo(ApiErrorLogDO.class, o -> {
            o.setUserId(2233L);
            o.setUserType(UserTypeEnum.ADMIN.getValue());
            o.setApplicationName("ruoyi-test");
            o.setRequestUrl("foo");
            o.setExceptionTime(buildTime(2021, 3, 13));
            o.setProcessStatus(ApiErrorLogProcessStatusEnum.INIT.getStatus());
        });
        apiErrorLogDO.setTraceId("4bf92f3577b34da6a3ce929d0e0e4736");
        apiErrorLogMapper.insert(apiErrorLogDO);
        // 同一操作发生在另一条链路时不得混入。
        apiErrorLogMapper.insert(cloneIgnoreId(apiErrorLogDO, o -> o.setTraceId("9bf92f3577b34da6a3ce929d0e0e4736")));
        // 测试 userId 不匹配
        apiErrorLogMapper.insert(cloneIgnoreId(apiErrorLogDO, o -> o.setUserId(3344L)));
        // 测试 userType 不匹配
        apiErrorLogMapper.insert(cloneIgnoreId(apiErrorLogDO, o -> o.setUserType(UserTypeEnum.MEMBER.getValue())));
        // 测试 applicationName 不匹配
        apiErrorLogMapper.insert(cloneIgnoreId(apiErrorLogDO, o -> o.setApplicationName("test")));
        // 测试 requestUrl 不匹配
        apiErrorLogMapper.insert(cloneIgnoreId(apiErrorLogDO, o -> o.setRequestUrl("bar")));
        // 测试 exceptionTime 不匹配：构造一个早期时间 2021-02-06 00:00:00
        apiErrorLogMapper.insert(cloneIgnoreId(apiErrorLogDO, o -> o.setExceptionTime(buildTime(2021, 2, 6))));
        // 测试 progressStatus 不匹配
        apiErrorLogMapper.insert(cloneIgnoreId(apiErrorLogDO, logDO -> logDO.setProcessStatus(ApiErrorLogProcessStatusEnum.DONE.getStatus())));
        ApiErrorLogPageReqVO reqVO = new ApiErrorLogPageReqVO();
        reqVO.setTraceId("4bf92f3577b34da6a3ce929d0e0e4736");
        reqVO.setUserId(2233L);
        reqVO.setUserType(UserTypeEnum.ADMIN.getValue());
        reqVO.setApplicationName("ruoyi-test");
        reqVO.setRequestUrl("foo");
        reqVO.setExceptionTime(buildBetweenTime(2021, 3, 1, 2021, 3, 31));
        reqVO.setProcessStatus(ApiErrorLogProcessStatusEnum.INIT.getStatus());

        PageResult<ApiErrorLogDO> pageResult = apiErrorLogService.getApiErrorLogPage(reqVO);
        // 断言，只查到了一条符合条件的
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(apiErrorLogDO, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 createApiErrorLog 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateApiErrorLog() {
        ApiErrorLogCreateReqDTO createDTO = randomPojo(ApiErrorLogCreateReqDTO.class);

        apiErrorLogService.createApiErrorLog(createDTO);
        ApiErrorLogDO apiErrorLogDO = apiErrorLogMapper.selectOne(null);
        assertPojoEquals(createDTO, apiErrorLogDO);
        assertEquals(ApiErrorLogProcessStatusEnum.INIT.getStatus(), apiErrorLogDO.getProcessStatus());
    }

    /**
     * 验证 updateApiErrorLogProcess 正常输入时的处理结果。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateApiErrorLogProcess_success() {
        ApiErrorLogDO apiErrorLogDO = randomPojo(ApiErrorLogDO.class,
                o -> o.setProcessStatus(ApiErrorLogProcessStatusEnum.INIT.getStatus()));
        apiErrorLogMapper.insert(apiErrorLogDO);
        Long id = apiErrorLogDO.getApiErrorLogId();
        Integer processStatus = ApiErrorLogProcessStatusEnum.IGNORE.getStatus();
        Long processUserId = randomLongId();

        for (Integer invalid : java.util.Arrays.asList(null, 0, 3)) {
            com.ruoyi.common.exception.ServiceException error = org.junit.jupiter.api.Assertions.assertThrows(
                    com.ruoyi.common.exception.ServiceException.class,
                    () -> apiErrorLogService.updateApiErrorLogProcess(id, invalid, processUserId));
            assertEquals(400, error.getCode());
            assertEquals(ApiErrorLogProcessStatusEnum.INIT.getStatus(), apiErrorLogMapper.selectById(id).getProcessStatus());
        }
        apiErrorLogService.updateApiErrorLogProcess(id, processStatus, processUserId);
        assertServiceException(() -> apiErrorLogService.updateApiErrorLogProcess(id,
                ApiErrorLogProcessStatusEnum.DONE.getStatus(), randomLongId()), API_ERROR_LOG_PROCESSED);
        ApiErrorLogDO dbApiErrorLogDO = apiErrorLogMapper.selectById(apiErrorLogDO.getApiErrorLogId());
        assertEquals(processStatus, dbApiErrorLogDO.getProcessStatus());
        assertEquals(processUserId, dbApiErrorLogDO.getProcessUserId());
        assertNotNull(dbApiErrorLogDO.getProcessTime());
    }

    /**
     * 验证 updateApiErrorLogProcess 在 processed 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateApiErrorLogProcess_processed() {
        ApiErrorLogDO apiErrorLogDO = randomPojo(ApiErrorLogDO.class,
                o -> o.setProcessStatus(ApiErrorLogProcessStatusEnum.DONE.getStatus()));
        apiErrorLogMapper.insert(apiErrorLogDO);
        Long id = apiErrorLogDO.getApiErrorLogId();
        Integer processStatus = ApiErrorLogProcessStatusEnum.IGNORE.getStatus();
        Long processUserId = randomLongId();

        assertServiceException(() ->
                apiErrorLogService.updateApiErrorLogProcess(id, processStatus, processUserId),
                API_ERROR_LOG_PROCESSED);
    }

    /**
     * 验证 updateApiErrorLogProcess 在 notFound 场景下的处理行为。
     *
     * @since 1.0.0
     */
    @Test
    public void testUpdateApiErrorLogProcess_notFound() {
        Long id = randomLongId();
        Integer processStatus = ApiErrorLogProcessStatusEnum.IGNORE.getStatus();
        Long processUserId = randomLongId();

        assertServiceException(() ->
                apiErrorLogService.updateApiErrorLogProcess(id, processStatus, processUserId),
                API_ERROR_LOG_NOT_FOUND);
    }

    /**
     * 逐项核对 insert 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCleanJobLog() {
        ApiErrorLogDO log01 = randomPojo(ApiErrorLogDO.class, o -> o.setCreateTime(addTime(Duration.ofDays(-3))));
        apiErrorLogMapper.insert(log01);
        ApiErrorLogDO log02 = randomPojo(ApiErrorLogDO.class, o -> o.setCreateTime(addTime(Duration.ofDays(-1)).withNano(0)));
        apiErrorLogMapper.insert(log02);
        Integer exceedDay = 2;
        Integer deleteLimit = 1;

        Integer count = apiErrorLogService.cleanErrorLog(exceedDay, deleteLimit);
        assertEquals(1, count);
        List<ApiErrorLogDO> logs = apiErrorLogMapper.selectList();
        assertEquals(1, logs.size());
        assertPojoEquals(log02, logs.get(0));
    }

}
