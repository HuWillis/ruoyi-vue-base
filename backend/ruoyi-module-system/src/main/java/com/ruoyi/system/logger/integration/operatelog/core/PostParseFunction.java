package com.ruoyi.system.logger.integration.operatelog.core;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.system.dept.model.entity.PostDO;
import com.ruoyi.system.dept.service.PostService;
import com.mzt.logapi.service.IParseFunction;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 岗位名字的 {@link IParseFunction} 实现类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
@Component
public class PostParseFunction implements IParseFunction {

    /**
     * 名称。
     *
     * @since 1.0.0
     */
    public static final String NAME = "getPostById";

    /**
     * 岗位服务接口。
     *
     * @since 1.0.0
     */
    @Resource
    private PostService postService;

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

        // 获取岗位信息
        PostDO post = postService.getPost(Convert.toLong(value));
        if (post == null) {
            log.warn("[apply][获取岗位{{}}为空", value);
            return "";
        }
        return post.getName();
    }

}
