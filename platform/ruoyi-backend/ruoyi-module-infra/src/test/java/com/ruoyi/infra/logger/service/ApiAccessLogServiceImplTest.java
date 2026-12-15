package com.ruoyi.infra.logger.service;

import com.ruoyi.framework.apilog.spi.dto.ApiAccessLogCreateReqDTO;
import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.exception.enums.GlobalErrorCodeConstants;
import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.infra.logger.model.vo.apiaccesslog.ApiAccessLogPageReqVO;
import com.ruoyi.infra.logger.model.entity.ApiAccessLogDO;
import com.ruoyi.infra.logger.mapper.ApiAccessLogMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.util.List;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.*;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 验证 ApiAccessLogServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(ApiAccessLogServiceImpl.class)
public class ApiAccessLogServiceImplTest extends BaseDbUnitTest {

    /**
     * 接口访问日志服务。
     *
     * @since 1.0.0
     */
    @Resource
    private ApiAccessLogServiceImpl apiAccessLogService;

    /**
     * API 访问日志数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private ApiAccessLogMapper apiAccessLogMapper;

    /**
     * 逐项核对 getApiAccessLogPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetApiAccessLogPage() {
        ApiAccessLogDO apiAccessLogDO = randomPojo(ApiAccessLogDO.class, o -> {
            o.setUserId(2233L);
            o.setUserType(UserTypeEnum.ADMIN.getValue());
            o.setApplicationName("ruoyi-test");
            o.setRequestUrl("foo");
            o.setBeginTime(buildTime(2021, 3, 13));
            o.setDuration(1000);
            o.setResultCode(GlobalErrorCodeConstants.SUCCESS.getCode());
        });
        apiAccessLogDO.setTraceId("4bf92f3577b34da6a3ce929d0e0e4736");
        apiAccessLogMapper.insert(apiAccessLogDO);
        // 同一操作发生在另一条链路时不得混入。
        apiAccessLogMapper.insert(cloneIgnoreId(apiAccessLogDO, o -> o.setTraceId("9bf92f3577b34da6a3ce929d0e0e4736")));
        // 测试 userId 不匹配
        apiAccessLogMapper.insert(cloneIgnoreId(apiAccessLogDO, o -> o.setUserId(3344L)));
        // 测试 userType 不匹配
        apiAccessLogMapper.insert(cloneIgnoreId(apiAccessLogDO, o -> o.setUserType(UserTypeEnum.MEMBER.getValue())));
        // 测试 applicationName 不匹配
        apiAccessLogMapper.insert(cloneIgnoreId(apiAccessLogDO, o -> o.setApplicationName("test")));
        // 测试 requestUrl 不匹配
        apiAccessLogMapper.insert(cloneIgnoreId(apiAccessLogDO, o -> o.setRequestUrl("bar")));
        // 测试 beginTime 不匹配：构造一个早期时间 2021-02-06 00:00:00
        apiAccessLogMapper.insert(cloneIgnoreId(apiAccessLogDO, o -> o.setBeginTime(buildTime(2021, 2, 6))));
        // 测试 duration 不匹配
        apiAccessLogMapper.insert(cloneIgnoreId(apiAccessLogDO, o -> o.setDuration(100)));
        // 测试 resultCode 不匹配
        apiAccessLogMapper.insert(cloneIgnoreId(apiAccessLogDO, o -> o.setResultCode(2)));
        ApiAccessLogPageReqVO reqVO = new ApiAccessLogPageReqVO();
        reqVO.setTraceId("4bf92f3577b34da6a3ce929d0e0e4736");
        reqVO.setUserId(2233L);
        reqVO.setUserType(UserTypeEnum.ADMIN.getValue());
        reqVO.setApplicationName("ruoyi-test");
        reqVO.setRequestUrl("foo");
        reqVO.setBeginTime(buildBetweenTime(2021, 3, 13, 2021, 3, 13));
        reqVO.setDuration(1000);
        reqVO.setResultCode(GlobalErrorCodeConstants.SUCCESS.getCode());

        PageResult<ApiAccessLogDO> pageResult = apiAccessLogService.getApiAccessLogPage(reqVO);
        // 断言，只查到了一条符合条件的
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(apiAccessLogDO, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 insert 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCleanJobLog() {
        ApiAccessLogDO log01 = randomPojo(ApiAccessLogDO.class, o -> o.setCreateTime(addTime(Duration.ofDays(-3))));
        apiAccessLogMapper.insert(log01);
        ApiAccessLogDO log02 = randomPojo(ApiAccessLogDO.class, o -> o.setCreateTime(addTime(Duration.ofDays(-1)).withNano(0)));
        apiAccessLogMapper.insert(log02);
        Integer exceedDay = 2;
        Integer deleteLimit = 1;

        Integer count = apiAccessLogService.cleanAccessLog(exceedDay, deleteLimit);
        assertEquals(1, count);
        List<ApiAccessLogDO> logs = apiAccessLogMapper.selectList();
        assertEquals(1, logs.size());
        assertPojoEquals(log02, logs.get(0));
    }

    /**
     * 逐项核对 createApiAccessLog 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateApiAccessLog() {
        ApiAccessLogCreateReqDTO createDTO = randomPojo(ApiAccessLogCreateReqDTO.class);

        apiAccessLogService.createApiAccessLog(createDTO);
        ApiAccessLogDO apiAccessLogDO = apiAccessLogMapper.selectOne(null);
        assertPojoEquals(createDTO, apiAccessLogDO);
    }

}
