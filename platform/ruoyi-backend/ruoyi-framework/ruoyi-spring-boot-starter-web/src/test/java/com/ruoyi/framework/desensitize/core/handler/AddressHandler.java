package com.ruoyi.framework.desensitize.core.handler;

import com.ruoyi.framework.desensitize.core.DesensitizeTest;
import com.ruoyi.framework.desensitize.core.base.handler.DesensitizationHandler;
import com.ruoyi.framework.desensitize.core.annotation.Address;

/**
 * {@link Address} 的脱敏处理器
 * <p>
 * 用于 {@link DesensitizeTest} 测试使用
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class AddressHandler implements DesensitizationHandler<Address> {

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String desensitize(String origin, Address annotation) {
        return origin + annotation.replacer();
    }

}
