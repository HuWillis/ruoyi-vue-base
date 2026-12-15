package com.ruoyi.system.logger.service;

import com.ruoyi.common.model.PageResult;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.logger.api.dto.LoginLogCreateReqDTO;
import com.ruoyi.system.logger.model.vo.loginlog.LoginLogPageReqVO;
import com.ruoyi.system.logger.model.entity.LoginLogDO;
import com.ruoyi.system.logger.mapper.LoginLogMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;

import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildBetweenTime;
import static com.ruoyi.common.util.date.LocalDateTimeUtils.buildTime;
import static com.ruoyi.common.util.object.ObjectUtils.cloneIgnoreId;
import static com.ruoyi.framework.test.core.util.AssertUtils.assertPojoEquals;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomPojo;
import static com.ruoyi.system.logger.model.enums.LoginResultEnum.CAPTCHA_CODE_ERROR;
import static com.ruoyi.system.logger.model.enums.LoginResultEnum.SUCCESS;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 验证 LoginLogServiceImpl 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(LoginLogServiceImpl.class)
public class LoginLogServiceImplTest extends BaseDbUnitTest {

    /**
     * 登录日志服务。
     *
     * @since 1.0.0
     */
    @Resource
    private LoginLogServiceImpl loginLogService;

    /**
     * 登录日志数据访问接口。
     *
     * @since 1.0.0
     */
    @Resource
    private LoginLogMapper loginLogMapper;

    /**
     * 逐项核对 getLoginLogPage 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testGetLoginLogPage() {
        LoginLogDO loginLogDO = randomPojo(LoginLogDO.class, o -> {
            o.setUserIp("192.168.199.16");
            o.setUsername("wang");
            o.setResult(SUCCESS.getResult());
            o.setCreateTime(buildTime(2021, 3, 6));
        });
        loginLogDO.setTraceId("4bf92f3577b34da6a3ce929d0e0e4736");
        loginLogMapper.insert(loginLogDO);
        // 同一操作发生在另一条链路时不得混入。
        loginLogMapper.insert(cloneIgnoreId(loginLogDO, o -> o.setTraceId("9bf92f3577b34da6a3ce929d0e0e4736")));
        // 测试 status 不匹配
        loginLogMapper.insert(cloneIgnoreId(loginLogDO, o -> o.setResult(CAPTCHA_CODE_ERROR.getResult())));
        // 测试 ip 不匹配
        loginLogMapper.insert(cloneIgnoreId(loginLogDO, o -> o.setUserIp("192.168.128.18")));
        // 测试 username 不匹配
        loginLogMapper.insert(cloneIgnoreId(loginLogDO, o -> o.setUsername("yunai")));
        // 测试 createTime 不匹配
        loginLogMapper.insert(cloneIgnoreId(loginLogDO, o -> o.setCreateTime(buildTime(2021, 2, 6))));
        // 构造调用参数
        LoginLogPageReqVO reqVO = new LoginLogPageReqVO();
        reqVO.setTraceId("4bf92f3577b34da6a3ce929d0e0e4736");
        reqVO.setUsername("wang");
        reqVO.setUserIp("192.168.199");
        reqVO.setStatus(true);
        reqVO.setCreateTime(buildBetweenTime(2021, 3, 5, 2021, 3, 7));

        PageResult<LoginLogDO> pageResult = loginLogService.getLoginLogPage(reqVO);
        // 断言，只查到了一条符合条件的
        assertEquals(1, pageResult.getTotal());
        assertEquals(1, pageResult.getList().size());
        assertPojoEquals(loginLogDO, pageResult.getList().get(0));
    }

    /**
     * 逐项核对 createLoginLog 处理后的对象属性。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateLoginLog() {
        LoginLogCreateReqDTO reqDTO = randomPojo(LoginLogCreateReqDTO.class);

        loginLogService.createLoginLog(reqDTO);
        LoginLogDO loginLogDO = loginLogMapper.selectOne(null);
        assertPojoEquals(reqDTO, loginLogDO);
    }

}
