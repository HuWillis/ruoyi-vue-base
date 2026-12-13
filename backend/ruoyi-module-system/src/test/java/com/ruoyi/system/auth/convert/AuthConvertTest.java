package com.ruoyi.system.auth.convert;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.system.auth.model.vo.AuthSocialLoginReqVO;
import com.ruoyi.system.social.api.dto.SocialUserBindReqDTO;
import com.ruoyi.system.social.model.enums.SocialTypeEnum;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 检查社交账号绑定请求的字段来源。
 *
 * @since 1.0.0
 */
class AuthConvertTest {

    @Test
    void mapsSocialTypeSeparatelyFromUserType() {
        AuthSocialLoginReqVO request = AuthSocialLoginReqVO.builder()
                .type(SocialTypeEnum.DINGTALK.getType()).code("test-code").state("test-state").build();

        SocialUserBindReqDTO result = AuthConvert.INSTANCE.convert(42L, UserTypeEnum.ADMIN.getValue(), request);

        assertEquals(42L, result.getUserId());
        assertEquals(UserTypeEnum.ADMIN.getValue(), result.getUserType());
        assertEquals(request.getType(), result.getSocialType());
        assertEquals(request.getCode(), result.getCode());
        assertEquals(request.getState(), result.getState());
        assertNull(result.getRedirectUri());
    }
}
