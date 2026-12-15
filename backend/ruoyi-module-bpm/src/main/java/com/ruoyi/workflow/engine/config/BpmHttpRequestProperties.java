package com.ruoyi.workflow.engine.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashSet;
import java.util.Set;

/**
 * BPM 流程模型发起 HTTP 请求的配置类：请求地址的域名 / IP 黑白名单，绑定配置前缀 {@code ruoyi.bpm.http-request}。
 * <p>
 * 作用于流程模型中配置的 HTTP 请求：HTTP 请求触发器、HTTP 回调触发器、任务前置/后置通知、流程前置/后置通知、审批人监听器 HTTP。
 * 默认关闭，不做任何校验，与原有行为一致。如需开启，直接修改本类字段的默认值即可，例如说：
 *
 * <pre>
 * private Boolean enabled = true;
 * private Set&lt;String&gt; allowHosts = new HashSet&lt;&gt;(Arrays.asList("erp.example.internal", "10.0.0.8"));
 * private Set&lt;String&gt; denyHosts = new HashSet&lt;&gt;(Collections.singleton("169.254.169.254"));
 * </pre>
 * <p>
 * 注意：只校验流程模型中填写的 URL 的域名 / IP，不解析 DNS，不能防御 DNS 重绑定、代理、重定向等场景，不是完整的 SSRF 防护
 *
 * @author HuWillis
 * @since 1.0.0
 */
@ConfigurationProperties(prefix = "ruoyi.bpm.http-request")
@Data
public class BpmHttpRequestProperties {

    /**
     * 是否开启黑白名单校验，默认关闭。
     *
     * @since 1.0.0
     */
    private Boolean enabled = false;

    /**
     * 白名单：域名或 IP，忽略大小写后精确匹配，例如 erp.example.internal、10.0.0.8。
     * <p>
     * 非空时，只允许请求列表中的域名或 IP；为空时，不额外限制
     *
     * @since 1.0.0
     */
    private Set<String> allowHosts = new HashSet<>();

    /**
     * 黑名单：域名或 IP，忽略大小写后精确匹配，例如 169.254.169.254。
     * <p>
     * 优先于白名单判断，命中时拒绝请求
     *
     * @since 1.0.0
     */
    private Set<String> denyHosts = new HashSet<>();

}
