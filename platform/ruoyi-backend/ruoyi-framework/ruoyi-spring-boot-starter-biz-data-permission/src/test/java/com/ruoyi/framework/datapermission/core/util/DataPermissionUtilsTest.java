package com.ruoyi.framework.datapermission.core.util;

import com.ruoyi.framework.datapermission.core.aop.DataPermissionContextHolder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 验证 DataPermissionUtils 的处理结果与边界条件。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class DataPermissionUtilsTest {

    /**
     * 验证 executeIgnore 的否定判断。
     *
     * @since 1.0.0
     */
    @Test
    public void testExecuteIgnore() {
        DataPermissionUtils.executeIgnore(() -> assertFalse(DataPermissionContextHolder.get().enable()));
    }

}
