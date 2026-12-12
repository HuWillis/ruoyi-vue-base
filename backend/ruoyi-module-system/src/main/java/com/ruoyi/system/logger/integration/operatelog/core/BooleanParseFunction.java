package com.ruoyi.system.logger.integration.operatelog.core;

import com.ruoyi.common.enums.CommonDictTypeConstants;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.framework.dict.core.DictFrameworkUtils;
import com.mzt.logapi.service.IParseFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 是否类型的 {@link IParseFunction} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Component
@Slf4j
public class BooleanParseFunction implements IParseFunction {

    /**
     * 名称。
     *
     * @since 1.0.0
     */
    public static final String NAME = "getBoolean";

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
        return DictFrameworkUtils.parseDictDataLabel(CommonDictTypeConstants.BOOLEAN_STRING, value.toString());
    }

}
