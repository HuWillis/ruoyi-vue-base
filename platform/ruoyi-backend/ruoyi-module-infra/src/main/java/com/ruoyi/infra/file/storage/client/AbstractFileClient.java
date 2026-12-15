package com.ruoyi.infra.file.storage.client;

import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.util.http.HttpUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * 文件客户端的抽象类，提供模板方法，减少子类的冗余代码。
 *
 * @param <Config> Config 对应的类型参数
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public abstract class AbstractFileClient<Config extends FileClientConfig> implements FileClient {

    /**
     * 配置编号。
     *
     * @since 1.0.0
     */
    private final Long id;
    /**
     * 文件配置。
     *
     * @since 1.0.0
     */
    protected Config config;
    /**
     * 原始的文件配置。
     * <p>
     * 原因：{@link #config} 可能被子类所修改，无法用于判断配置是否变更
     *
     * @see <a href="https://t.zsxq.com/29wkW">相关案例</a>
     * @since 1.0.0
     */
    private Config originalConfig;

    /**
     * 创建 AbstractFileClient 实例并初始化编号、配置项。
     *
     * @param id 编号
     * @param config 配置项
     * @since 1.0.0
     */
    public AbstractFileClient(Long id, Config config) {
        this.id = id;
        this.config = config;
        this.originalConfig = config;
    }

    /**
     * 初始化。
     *
     * @since 1.0.0
     */
    public final void init() {
        doInit();
        log.debug("[init][配置({}) 初始化完成]", config);
    }

    /**
     * 自定义初始化。
     *
     * @since 1.0.0
     */
    protected abstract void doInit();

    /**
     * 刷新当前组件的状态。
     *
     * @param config 配置项
     * @since 1.0.0
     */
    public final void refresh(Config config) {
        // 判断是否更新
        if (config.equals(this.originalConfig)) {
            return;
        }
        log.info("[refresh][配置({})发生变化，重新初始化]", config);
        this.config = config;
        this.originalConfig = config;
        this.init();
    }

    /**
     * {@inheritDoc}
     *
     * @since 1.0.0
     */
    @Override
    public Long getId() {
        return id;
    }

    /**
     * 格式化文件的 URL 访问地址。
     * <p>
     * 使用场景：local、ftp、db，通过 FileController 的 getFile 来获取文件内容
     *
     * @param domain 自定义域名
     * @param path 文件路径
     * @return URL 访问地址
     * @since 1.0.0
     */
    protected String formatFileUrl(String domain, String path) {
        return StrUtil.format("{}/admin-api/infra/file/{}/get/{}", domain, getId(), HttpUtils.encodeUrlPath(path));
    }

}
