package com.ruoyi.system.auth.service;

import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.IdUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.ruoyi.system.auth.model.vo.AuthQrcodeCreateRespVO;
import com.ruoyi.system.auth.model.vo.AuthQrcodePollReqVO;
import com.ruoyi.system.auth.cache.AdminAuthQrcodeRedisDAO;
import com.ruoyi.system.auth.model.enums.AuthQrcodeStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 管理后台扫码登录二维码服务实现。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Service
public class AdminAuthQrcodeServiceImpl implements AdminAuthQrcodeService {

    /**
     * 手机端识别登录二维码的前缀，不包含电脑领取凭证。
     *
     * @since 1.0.0
     */
    private static final String QRCODE_PREFIX = "YuDaoLogin:";

    /**
     * 后台认证二维码的Redis读写操作。
     *
     * @since 1.0.0
     */
    @Resource
    private AdminAuthQrcodeRedisDAO qrcodeRedisDAO;

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public AuthQrcodeCreateRespVO createAuthQrcode() {
        String qrcodeId = IdUtil.simpleUUID();
        String secret = IdUtil.simpleUUID();
        qrcodeRedisDAO.create(qrcodeId, DigestUtil.sha256Hex(secret));
        return new AuthQrcodeCreateRespVO().setQrcodeId(qrcodeId).setSecret(secret)
                .setQrContent(QRCODE_PREFIX + qrcodeId).setExpiresIn((int) AdminAuthQrcodeRedisDAO.EXPIRE_TIME.getSeconds());
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public void confirmAuthQrcode(String qrcodeId, Long userId) {
        qrcodeRedisDAO.confirm(qrcodeId, userId);
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Pair<AuthQrcodeStatusEnum, Long> pollAuthQrcode(AuthQrcodePollReqVO reqVO) {
        return qrcodeRedisDAO.poll(reqVO.getQrcodeId(), DigestUtil.sha256Hex(reqVO.getSecret()));
    }

}
