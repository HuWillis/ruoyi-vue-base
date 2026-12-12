package com.ruoyi.framework.datapermission.core.util;

import com.ruoyi.framework.datapermission.core.annotation.DataPermission;
import com.ruoyi.framework.datapermission.core.aop.DataPermissionContextHolder;
import lombok.SneakyThrows;

import java.util.concurrent.Callable;

/**
 * 数据权限 Util。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class DataPermissionUtils {

    /**
     * 数据权限停用。
     *
     * @since 1.0.0
     */
    private static DataPermission DATA_PERMISSION_DISABLE;

    /**
     * 获取停用数据权限停用。
     *
     * @return 停用数据权限停用
     * @since 1.0.0
     */
    @DataPermission(enable = false)
    @SneakyThrows
    private static DataPermission getDisableDataPermissionDisable() {
        if (DATA_PERMISSION_DISABLE == null) {
            DATA_PERMISSION_DISABLE = DataPermissionUtils.class
                    .getDeclaredMethod("getDisableDataPermissionDisable")
                    .getAnnotation(DataPermission.class);
        }
        return DATA_PERMISSION_DISABLE;
    }

    /**
     * 忽略数据权限，执行对应的逻辑。
     *
     * @param runnable 逻辑
     * @since 1.0.0
     */
    public static void executeIgnore(Runnable runnable) {
        addDisableDataPermission();
        try {
            // 执行 runnable
            runnable.run();
        } finally {
            removeDataPermission();
        }
    }

    /**
     * 忽略数据权限，执行对应的逻辑。
     *
     * @param <T> 数据类型
     * @param callable 逻辑
     * @return 执行结果
     * @since 1.0.0
     */
    @SneakyThrows
    public static <T> T executeIgnore(Callable<T> callable) {
        addDisableDataPermission();
        try {
            // 执行 callable
            return callable.call();
        } finally {
            removeDataPermission();
        }
    }

    /**
     * 添加忽略数据权限。
     *
     * @since 1.0.0
     */
    public static void addDisableDataPermission(){
        DataPermission dataPermission = getDisableDataPermissionDisable();
        DataPermissionContextHolder.add(dataPermission);
    }

    /**
     * 移除数据权限。
     *
     * @since 1.0.0
     */
    public static void removeDataPermission(){
        DataPermissionContextHolder.remove();
    }

}
