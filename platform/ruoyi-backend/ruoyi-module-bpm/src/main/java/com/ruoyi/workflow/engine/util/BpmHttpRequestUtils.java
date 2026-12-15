package com.ruoyi.workflow.engine.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.core.KeyValue;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.common.util.spring.SpringUtils;
import com.ruoyi.framework.tenant.core.context.TenantContextHolder;
import com.ruoyi.workflow.instance.api.event.BpmProcessInstanceStatusEvent;
import com.ruoyi.workflow.model.vo.simple.BpmSimpleModelNodeVO;
import com.ruoyi.workflow.model.enums.BpmHttpRequestParamTypeEnum;
import com.ruoyi.workflow.engine.config.BpmHttpRequestProperties;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceQueryService;
import com.ruoyi.workflow.instance.service.BpmProcessInstanceUpdateService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception;
import static com.ruoyi.framework.web.core.util.WebFrameworkUtils.HEADER_TENANT_ID;
import static com.ruoyi.workflow.common.constants.ErrorCodeConstants.PROCESS_INSTANCE_HTTP_CALL_ERROR;

/**
 * 工作流发起 HTTP 请求工具类。
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Slf4j
public class BpmHttpRequestUtils {

    /**
     * 执行流程HTTP请求。
     *
     * @param processInstance 流程实例
     * @param url 访问地址
     * @param headerParams 请求头参数
     * @param bodyParams 正文参数
     * @param handleResponse 响应处理逻辑
     * @param response 响应对象
     * @since 1.0.0
     */
    public static void executeBpmHttpRequest(ProcessInstance processInstance,
                                             String url,
                                             List<BpmSimpleModelNodeVO.HttpRequestParam> headerParams,
                                             List<BpmSimpleModelNodeVO.HttpRequestParam> bodyParams,
                                             Boolean handleResponse,
                                             List<KeyValue<String, String>> response) {
        // 0. 校验请求地址的域名 / IP 黑白名单（默认关闭）
        validateHttpRequestUrl(url);
        BpmProcessInstanceUpdateService processInstanceUpdateService = SpringUtils.getBean(BpmProcessInstanceUpdateService.class);

        // 1.1 设置请求头
        MultiValueMap<String, String> headers = buildHttpHeaders(processInstance, headerParams);
        // 1.2 设置请求体
        MultiValueMap<String, String> body = buildHttpBody(processInstance, bodyParams);

        // 2. 发起请求
        RestTemplate restTemplate = SpringUtils.getBean(RestTemplate.class);
        ResponseEntity<String> responseEntity = sendHttpRequest(url, headers, body, restTemplate);

        // 3. 处理返回
        if (Boolean.FALSE.equals(handleResponse)) {
            return;
        }
        // 3.1 判断是否需要解析返回值
        if (responseEntity == null
                || StrUtil.isEmpty(responseEntity.getBody())
                || !responseEntity.getStatusCode().is2xxSuccessful()
                || CollUtil.isEmpty(response)) {
            return;
        }
        // 3.2 解析返回值, 返回值必须符合 CommonResult 规范。
        CommonResult<Map<String, Object>> respResult = JsonUtils.parseObjectQuietly(responseEntity.getBody(),
                new TypeReference<CommonResult<Map<String, Object>>>() {});
        if (respResult == null || !respResult.isSuccess()) {
            return;
        }
        // 3.3 获取需要更新的流程变量
        Map<String, Object> updateVariables = getNeedUpdatedVariablesFromResponse(respResult.getData(), response);
        // 3.4 更新流程变量
        if (CollUtil.isNotEmpty(updateVariables)) {
            processInstanceUpdateService.updateProcessInstanceVariables(processInstance.getId(), updateVariables);
        }
    }

    /**
     * 执行流程HTTP请求。
     *
     * @param event 事件对象
     * @param url 访问地址
     * @since 1.0.0
     */
    public static void executeBpmHttpRequest(BpmProcessInstanceStatusEvent event,
                                             String url) {
        // 1.1 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (TenantContextHolder.getTenantId() != null) {
            headers.add(HEADER_TENANT_ID, String.valueOf(TenantContextHolder.getTenantId()));
        } else {
            BpmProcessInstanceQueryService processInstanceQueryService = SpringUtils.getBean(BpmProcessInstanceQueryService.class);
            ProcessInstance processInstance = processInstanceQueryService.getProcessInstance(event.getId());
            if (processInstance != null) {
                headers.add(HEADER_TENANT_ID, processInstance.getTenantId());
            }
        }
        // 1.2 设置请求体

        // 2. 发起请求
        RestTemplate restTemplate = SpringUtils.getBean(RestTemplate.class);
        sendHttpRequest(url, headers, event, restTemplate);
    }

    /**
     * 发送HTTP请求。
     *
     * @param url 访问地址
     * @param headers 请求头集合
     * @param body 请求体
     * @param restTemplate HTTP客户端
     * @return 远端服务返回的响应内容
     * @since 1.0.0
     */
    public static ResponseEntity<String> sendHttpRequest(String url,
                                                         MultiValueMap<String, String> headers,
                                                         Object body,
                                                         RestTemplate restTemplate) {
        HttpEntity<Object> requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<String> responseEntity;
        try {
            responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);
            log.info("[sendHttpRequest][HTTP 请求，请求头：{}，请求体：{}，响应结果：{}]", headers, body, responseEntity);
        } catch (RestClientException e) {
            log.error("[sendHttpRequest][HTTP 请求，请求头：{}，请求体：{}，请求出错：{}]", headers, body, e.getMessage());
            throw exception(PROCESS_INSTANCE_HTTP_CALL_ERROR);
        }
        return responseEntity;
    }

    /**
     * 构建HTTP请求头。
     *
     * @param processInstance 流程实例
     * @param headerSettings 参与处理的元素集合
     * @return HTTP请求头
     * @since 1.0.0
     */
    public static MultiValueMap<String, String> buildHttpHeaders(ProcessInstance processInstance,
                                                                 List<BpmSimpleModelNodeVO.HttpRequestParam> headerSettings) {
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add(HEADER_TENANT_ID, processInstance.getTenantId());
        Map<String, Object> processVariables = processInstance.getProcessVariables();
        addHttpRequestParam(headers, headerSettings, processVariables);
        return headers;
    }

    /**
     * 构建HTTP正文。
     *
     * @param processInstance 流程实例
     * @param bodySettings 参与处理的元素集合
     * @return HTTP正文
     * @since 1.0.0
     */
    public static MultiValueMap<String, String> buildHttpBody(ProcessInstance processInstance,
                                                              List<BpmSimpleModelNodeVO.HttpRequestParam> bodySettings) {
        Map<String, Object> processVariables = processInstance.getProcessVariables();
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        addHttpRequestParam(body, bodySettings, processVariables);
        if (!body.containsKey("processInstanceId")) { // 避免重复添加
            body.add("processInstanceId", processInstance.getId());
        }
        return body;
    }

    /**
     * 从请求返回值获取需要更新的流程变量。
     *
     * @param result 请求返回结果
     * @param responseSettings 返回设置
     * @return 需要更新的流程变量
     * @since 1.0.0
     */
    public static Map<String, Object> getNeedUpdatedVariablesFromResponse(Map<String, Object> result,
                                                                          List<KeyValue<String, String>> responseSettings) {
        Map<String, Object> updateVariables = new HashMap<>();
        if (CollUtil.isEmpty(result)) {
            return updateVariables;
        }
        responseSettings.forEach(responseSetting -> {
            if (StrUtil.isNotEmpty(responseSetting.getKey()) && result.containsKey(responseSetting.getValue())) {
                updateVariables.put(responseSetting.getKey(), result.get(responseSetting.getValue()));
            }
        });
        return updateVariables;
    }

    /**
     * 添加 HTTP 请求参数。请求头或者请求体。
     *
     * @param params HTTP 请求参数
     * @param paramSettings HTTP 请求参数设置
     * @param processVariables 流程变量
     * @since 1.0.0
     */
    public static void addHttpRequestParam(MultiValueMap<String, String> params,
                                           List<BpmSimpleModelNodeVO.HttpRequestParam> paramSettings,
                                           Map<String, Object> processVariables) {
        if (CollUtil.isEmpty(paramSettings)) {
            return;
        }
        paramSettings.forEach(item -> {
            if (item.getType().equals(BpmHttpRequestParamTypeEnum.FIXED_VALUE.getType())) {
                params.add(item.getKey(), item.getValue());
            } else if (item.getType().equals(BpmHttpRequestParamTypeEnum.FROM_FORM.getType())) {
                params.add(item.getKey(), processVariables.get(item.getValue()).toString());
            }
        });
    }

    /**
     * 校验流程模型配置的请求地址，是否满足 {@link BpmHttpRequestProperties} 的域名 / IP 黑白名单。
     * <p>
     * 1. 未开启时，不做任何校验
     * 2. 开启时，只允许 http、https；黑名单优先，命中则拒绝；白名单非空时，必须命中
     * 3. 只校验 URL 中填写的域名或 IP（忽略大小写，精确匹配），不解析 DNS，不能防御 DNS 重绑定、代理、重定向等场景
     *
     * @param url 请求地址
     * @since 1.0.0
     */
    private static void validateHttpRequestUrl(String url) {
        BpmHttpRequestProperties properties = SpringUtils.getBean(BpmHttpRequestProperties.class);
        if (!Boolean.TRUE.equals(properties.getEnabled())) {
            return;
        }
        String host = getHttpRequestHost(url);
        if (host == null) {
            log.warn("[validateHttpRequestUrl][请求地址({}) 不合法，拒绝请求]", url);
            throw exception(PROCESS_INSTANCE_HTTP_CALL_ERROR);
        }
        if (containsHost(properties.getDenyHosts(), host)) {
            log.warn("[validateHttpRequestUrl][请求地址的主机({}) 在黑名单中，拒绝请求]", host);
            throw exception(PROCESS_INSTANCE_HTTP_CALL_ERROR);
        }
        if (CollUtil.isNotEmpty(properties.getAllowHosts()) && !containsHost(properties.getAllowHosts(), host)) {
            log.warn("[validateHttpRequestUrl][请求地址的主机({}) 不在白名单中，拒绝请求]", host);
            throw exception(PROCESS_INSTANCE_HTTP_CALL_ERROR);
        }
    }

    /**
     * 获取请求地址的主机（域名或 IP），使用与 RestTemplate 相同的 URI 解析方式。
     *
     * @param url 请求地址
     * @return 规范化后的主机；不是 http、https 的绝对地址时，返回 null
     * @since 1.0.0
     */
    private static String getHttpRequestHost(String url) {
        if (StrUtil.isBlank(url)) {
            return null;
        }
        UriComponents uriComponents;
        try {
            uriComponents = UriComponentsBuilder.fromUriString(url).build();
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (!StrUtil.equalsAnyIgnoreCase(uriComponents.getScheme(), "http", "https")
                || StrUtil.isBlank(uriComponents.getHost())) {
            return null;
        }
        return normalizeHost(uriComponents.getHost());
    }

    /**
     * 判断地址是否包含主机名。
     *
     * @param hosts 参与处理的元素集合
     * @param host SMTP 服务器域名
     * @return 地址包含主机名时为 true，否则为 false
     * @since 1.0.0
     */
    private static boolean containsHost(Set<String> hosts, String host) {
        return CollUtil.isNotEmpty(hosts) && hosts.stream().anyMatch(item -> host.equals(normalizeHost(item)));
    }

    /**
     * 规范化主机：去掉首尾空白、转小写，IPv6 去掉方括号。
     *
     * @param host SMTP 服务器域名
     * @return 处理后的字符串
     * @since 1.0.0
     */
    private static String normalizeHost(String host) {
        String result = StrUtil.nullToEmpty(StrUtil.trim(host)).toLowerCase(Locale.ROOT);
        return StrUtil.removeSuffix(StrUtil.removePrefix(result, "["), "]");
    }

}
