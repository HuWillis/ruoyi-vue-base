package com.ruoyi.framework.mybatis.config;

import com.ruoyi.framework.mybatis.core.interceptor.ForUpdateInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

// TODO @AI：这种单测可以去掉吧。
/**
 * {@link RuoyiMybatisAutoConfiguration} 的单元测试
 *
 * @author 芋道源码
 */
public class RuoyiMybatisAutoConfigurationTest {

    @Test
    public void testMybatisPlusInterceptor_order() {
        List<InnerInterceptor> inners = new RuoyiMybatisAutoConfiguration().mybatisPlusInterceptor().getInterceptors();

        // 分页 → 乐观锁 → ForUpdate：各注册一次，ForUpdate 必须是最后一个
        assertEquals(3, inners.size());
        assertInstanceOf(PaginationInnerInterceptor.class, inners.get(0));
        assertInstanceOf(OptimisticLockerInnerInterceptor.class, inners.get(1));
        assertInstanceOf(ForUpdateInnerInterceptor.class, inners.get(2));
    }

}
