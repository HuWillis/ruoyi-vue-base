package com.ruoyi.system.logger.integration.operatelog.core;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.ip.core.utils.AreaUtils;
import com.mzt.logapi.service.IParseFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 地名的 {@link IParseFunction} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@Component
public class AreaParseFunction implements IParseFunction {

    /**
     * 名称。
     *
     * @since 1.0.0
     */
    public static final String NAME = "getArea";

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public boolean executeBefore() {
        return true; // 先转换值后对比
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String functionName() {
        return NAME;
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public String apply(Object value) {
        if (StrUtil.isEmptyIfStr(value)) {
            return "";
        }
        return AreaUtils.format(Convert.toInt(value));
    }

}
