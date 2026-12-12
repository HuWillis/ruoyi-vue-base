package com.ruoyi.infra.sse.controller.admin;

import com.ruoyi.common.enums.UserTypeEnum;
import com.ruoyi.common.model.CommonResult;
import com.ruoyi.common.util.json.JsonUtils;
import com.ruoyi.framework.sse.config.SseProperties;
import com.ruoyi.framework.sse.core.sender.SseMessageSender;
import com.ruoyi.framework.websocket.config.WebSocketProperties;
import com.ruoyi.infra.sse.model.vo.SseConfigRespVO;
import com.ruoyi.infra.sse.model.vo.SseDemoSendReqVO;
import com.ruoyi.infra.websocket.message.DemoReceiveMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.ruoyi.common.exception.enums.GlobalErrorCodeConstants.NOT_IMPLEMENTED;
import static com.ruoyi.common.exception.util.ServiceExceptionUtil.exception0;
import static com.ruoyi.common.model.CommonResult.success;
import static com.ruoyi.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 管理端SSE接口。
 *
 * 与 starter 中的 {@link com.ruoyi.framework.sse.core.controller.AdminSseController} 职责不同：
 * 1. starter 的 AdminSseController：裸路径 /infra/sse/connect、/infra/sse/close，负责建立和关闭连接，管理端与用户端共用
 * 2. 本类：/admin-api/infra/sse/get-config、/admin-api/infra/sse/send-demo，提供前端配置与演示消息发送
 *
 * @author HuWillis
 * @since 1.0.0
 */
@Tag(name = "管理后台 - SSE")
@RestController("infraSseController")
@RequestMapping("/infra/sse")
@Validated
public class AdminSseController {

    /**
     * 演示消息的类型。
     *
     * @since 1.0.0
     */
    public static final String DEMO_MESSAGE_TYPE = "demo-sse-test";

    /**
     * WebSocket 配置项。
     *
     * @since 1.0.0
     */
    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 ruoyi.websocket.enable 配置项，可以关闭 WebSocket 的功能，所以这里只能不强制注入
    private WebSocketProperties webSocketProperties;

    /**
     * SSE 配置项。
     *
     * @since 1.0.0
     */
    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false) // 由于 ruoyi.sse.enable 配置项默认关闭 SSE 的功能，所以这里只能不强制注入
    private SseProperties sseProperties;

    /**
     * SSE消息发送器。
     *
     * @since 1.0.0
     */
    @SuppressWarnings("SpringJavaAutowiredFieldsWarningInspection")
    @Autowired(required = false)
    private SseMessageSender sseMessageSender;

    /**
     * 获取 SSE 配置。
     *
     * @return SSE 配置
     * @since 1.0.0
     */
    @GetMapping("/get-config")
    @Operation(summary = "获得 SSE 配置", description = "SSE 页面建立连接使用；通知推送弹窗也通过 websocketEnabled、sseEnabled 判断可选的推送方式")
    public CommonResult<SseConfigRespVO> getSseConfig() {
        SseConfigRespVO respVO = new SseConfigRespVO();
        respVO.setWebsocketEnabled(webSocketProperties != null);
        respVO.setSseEnabled(sseMessageSender != null);
        if (sseProperties != null) {
            respVO.setSsePath(sseProperties.getPath());
            respVO.setSseHeartbeatInterval(sseProperties.getHeartbeatInterval().toMillis());
            respVO.setSseRetryInterval(sseProperties.getRetryInterval().toMillis());
        }
        return success(respVO);
    }

    /**
     * 发送 SSE 演示消息。
     *
     * @param reqVO 管理端SSE 演示消息发送
     * @return 封装处理结果的统一响应
     * @since 1.0.0
     */
    @PostMapping("/send-demo")
    @Operation(summary = "发送 SSE 演示消息", description = "SSE 没有上行通道，通过该接口发布测试事件")
    @PreAuthorize("@ss.hasPermission('infra:sse:send')")
    public CommonResult<String> sendDemoMessage(@Valid @RequestBody SseDemoSendReqVO reqVO) {
        if (sseMessageSender == null) {
            throw exception0(NOT_IMPLEMENTED.getCode(), "SSE 未开启，请配置 ruoyi.sse.enable=true");
        }
        // 未指定接收人时，发送给所有管理员
        DemoReceiveMessage content = new DemoReceiveMessage().setFromUserId(getLoginUserId())
                .setText(reqVO.getText()).setSingle(reqVO.getToUserId() != null);
        return success(sseMessageSender.send(null, UserTypeEnum.ADMIN.getValue(), reqVO.getToUserId(),
                DEMO_MESSAGE_TYPE, JsonUtils.toJsonString(content)));
    }

}
