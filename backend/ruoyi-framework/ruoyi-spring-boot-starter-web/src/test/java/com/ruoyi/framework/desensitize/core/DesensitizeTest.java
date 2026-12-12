package com.ruoyi.framework.desensitize.core;

import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.desensitize.core.annotation.Address;
import com.ruoyi.framework.desensitize.core.regex.annotation.EmailDesensitize;
import com.ruoyi.framework.desensitize.core.regex.annotation.RegexDesensitize;
import com.ruoyi.framework.desensitize.core.slider.annotation.*;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * {@link DesensitizeTest} 的单元测试
 *
 * @author HuWillis
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
public class DesensitizeTest {

    /**
     * 核对 Desensitize 的实际结果与预期值。
     *
     * @since 1.0.0
     */
    @Test
    public void test() {
        DesensitizeDemo desensitizeDemo = new DesensitizeDemo();
        desensitizeDemo.setNickname("芋道源码");
        desensitizeDemo.setBankCard("9988002866797031");
        desensitizeDemo.setCarLicense("粤A66666");
        desensitizeDemo.setFixedPhone("01086551122");
        desensitizeDemo.setIdCard("530321199204074611");
        desensitizeDemo.setPassword("123456");
        desensitizeDemo.setPhoneNumber("13248765917");
        desensitizeDemo.setSlider1("ABCDEFG");
        desensitizeDemo.setSlider2("ABCDEFG");
        desensitizeDemo.setSlider3("ABCDEFG");
        desensitizeDemo.setEmail("1@email.com");
        desensitizeDemo.setRegex("你好，我是芋道源码");
        desensitizeDemo.setAddress("北京市海淀区上地十街10号");
        desensitizeDemo.setOrigin("芋道源码");

        DesensitizeDemo d = JsonUtils.parseObject(JsonUtils.toJsonString(desensitizeDemo), DesensitizeDemo.class);
        assertNotNull(d);
        assertEquals("芋***", d.getNickname());
        assertEquals("998800********31", d.getBankCard());
        assertEquals("粤A6***6", d.getCarLicense());
        assertEquals("0108*****22", d.getFixedPhone());
        assertEquals("530321**********11", d.getIdCard());
        assertEquals("******", d.getPassword());
        assertEquals("132****5917", d.getPhoneNumber());
        assertEquals("#######", d.getSlider1());
        assertEquals("ABC*EFG", d.getSlider2());
        assertEquals("*******", d.getSlider3());
        assertEquals("1****@email.com", d.getEmail());
        assertEquals("你好，我是*", d.getRegex());
        assertEquals("北京市海淀区上地十街10号*", d.getAddress());
        assertEquals("芋道源码", d.getOrigin());
    }

    /**
     * 供 DesensitizeTest 验证Desensitize示例行为的测试类型。
     *
     * @author HuWillis
     * @since 1.0.0
     */
    @Data
    public static class DesensitizeDemo {

        /**
         * 用户昵称。
         *
         * @since 1.0.0
         */
        @ChineseNameDesensitize
        private String nickname;
        /**
         * 用于验证脱敏效果的银行卡号。
         *
         * @since 1.0.0
         */
        @BankCardDesensitize
        private String bankCard;
        /**
         * 用于验证脱敏效果的车牌号。
         *
         * @since 1.0.0
         */
        @CarLicenseDesensitize
        private String carLicense;
        /**
         * 固定电话号码。
         *
         * @since 1.0.0
         */
        @FixedPhoneDesensitize
        private String fixedPhone;
        /**
         * 身份证号码。
         *
         * @since 1.0.0
         */
        @IdCardDesensitize
        private String idCard;
        /**
         * 密码。
         *
         * @since 1.0.0
         */
        @PasswordDesensitize
        private String password;
        /**
         * 电话编号。
         *
         * @since 1.0.0
         */
        @MobileDesensitize
        private String phoneNumber;
        /**
         * 第一组滑动脱敏输入。
         *
         * @since 1.0.0
         */
        @SliderDesensitize(prefixKeep = 6, suffixKeep = 1, replacer = "#")
        private String slider1;
        /**
         * 第二组滑动脱敏输入。
         *
         * @since 1.0.0
         */
        @SliderDesensitize(prefixKeep = 3, suffixKeep = 3)
        private String slider2;
        /**
         * 第三组滑动脱敏输入。
         *
         * @since 1.0.0
         */
        @SliderDesensitize(prefixKeep = 10)
        private String slider3;
        /**
         * 电子邮箱。
         *
         * @since 1.0.0
         */
        @EmailDesensitize
        private String email;
        /**
         * 正则表达式。
         *
         * @since 1.0.0
         */
        @RegexDesensitize(regex = "芋道源码", replacer = "*")
        private String regex;
        /**
         * 地址。
         *
         * @since 1.0.0
         */
        @Address
        private String address;
        /**
         * 来源。
         *
         * @since 1.0.0
         */
        private String origin;

    }

}
