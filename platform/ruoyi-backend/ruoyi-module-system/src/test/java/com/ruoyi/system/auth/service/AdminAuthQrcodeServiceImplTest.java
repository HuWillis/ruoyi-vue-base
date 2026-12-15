package com.ruoyi.system.auth.service;

import cn.hutool.core.lang.Pair;
import cn.hutool.crypto.digest.DigestUtil;
import com.ruoyi.framework.test.core.ut.BaseDbUnitTest;
import com.ruoyi.system.auth.model.vo.AuthQrcodeCreateRespVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodePollReqVO;
import com.ruoyi.system.auth.cache.AdminAuthQrcodeRedisDAO;
import com.ruoyi.system.auth.model.enums.AuthQrcodeStatusEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static com.ruoyi.framework.test.core.util.RandomUtils.randomLongId;
import static com.ruoyi.framework.test.core.util.RandomUtils.randomString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link AdminAuthQrcodeServiceImpl} 的单元测试类
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Import(AdminAuthQrcodeServiceImpl.class)
public class AdminAuthQrcodeServiceImplTest extends BaseDbUnitTest {

    /**
     * 扫码登录服务。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminAuthQrcodeServiceImpl authQrcodeService;
    /**
     * 后台认证二维码的Redis读写操作。
     *
     * @since 1.0.0
     */
    @MockitoBean
    private AdminAuthQrcodeRedisDAO authQrcodeRedisDAO;

    /**
     * 核对 createAuthQrcode 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testCreateAuthQrcode() {
        AuthQrcodeCreateRespVO result = authQrcodeService.createAuthQrcode();

        // 校验：二维码不包含领取凭证，Redis 只保存凭证摘要。
        assertTrue(result.getQrcodeId().matches("[a-f0-9]{32}"));
        assertTrue(result.getSecret().matches("[a-f0-9]{32}"));
        assertNotEquals(result.getQrcodeId(), result.getSecret());
        assertFalse(result.getQrContent().contains(result.getSecret()));
        assertEquals("YuDaoLogin:" + result.getQrcodeId(), result.getQrContent());
        assertEquals(180, result.getExpiresIn());
        verify(authQrcodeRedisDAO).create(result.getQrcodeId(), DigestUtil.sha256Hex(result.getSecret()));
    }

    /**
     * 核对 confirmAuthQrcode 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testConfirmAuthQrcode() {
        String qrcodeId = randomString();
        Long userId = randomLongId();

        authQrcodeService.confirmAuthQrcode(qrcodeId, userId);

        verify(authQrcodeRedisDAO).confirm(qrcodeId, userId);
    }

    /**
     * 核对 pollAuthQrcode 的调用参数与执行次数。
     *
     * @since 1.0.0
     */
    @Test
    public void testPollAuthQrcode() {
        // 准备参数与 mock
        AuthQrcodePollReqVO reqVO = new AuthQrcodePollReqVO().setSecret(randomString());
        reqVO.setQrcodeId(randomString());
        Pair<AuthQrcodeStatusEnum, Long> expected = Pair.of(AuthQrcodeStatusEnum.CONFIRMED, randomLongId());
        when(authQrcodeRedisDAO.poll(reqVO.getQrcodeId(), DigestUtil.sha256Hex(reqVO.getSecret())))
                .thenReturn(expected);

        Pair<AuthQrcodeStatusEnum, Long> result = authQrcodeService.pollAuthQrcode(reqVO);

        // 校验：领取时同样使用摘要，不把原始凭证传入 Redis。
        assertEquals(expected, result);
        verify(authQrcodeRedisDAO).poll(reqVO.getQrcodeId(), DigestUtil.sha256Hex(reqVO.getSecret()));
    }

}
