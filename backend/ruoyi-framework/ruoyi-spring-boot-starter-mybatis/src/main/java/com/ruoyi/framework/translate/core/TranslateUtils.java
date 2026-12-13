package com.ruoyi.framework.translate.core;

import cn.hutool.core.collection.CollUtil;
import org.dromara.core.trans.vo.VO;
import org.dromara.trans.service.impl.TransService;

import java.util.List;

/**
 * VO 数据翻译 Utils。
 *
 * @author HuWillis
 * @since 1.0.0
 */
public class TranslateUtils {

    /**
     * 字段翻译服务。
     *
     * @since 1.0.0
     */
    private static TransService transService;

    /**
     * 初始化组件所需的运行状态。
     *
     * @param transService 字段翻译服务
     * @since 1.0.0
     */
    public static void init(TransService transService) {
        TranslateUtils.transService = transService;
    }

    /**
     * 数据翻译。
     * <p>
     * 使用场景：无法使用 @TransMethodResult 注解的场景，只能通过手动触发翻译
     *
     * @param <T> 数据类型
     * @param data 数据
     * @return 翻译结果
     * @since 1.0.0
     */
    public static <T extends VO> List<T> translate(List<T> data) {
        if (CollUtil.isNotEmpty((data))) {
            transService.transBatch(data);
        }
        return data;
    }

}
