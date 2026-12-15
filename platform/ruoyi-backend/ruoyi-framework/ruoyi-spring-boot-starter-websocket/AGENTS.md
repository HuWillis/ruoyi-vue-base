# WebSocket 与 SSE Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-websocket`。
- Java 包：`com.ruoyi.framework.websocket / com.ruoyi.framework.sse`。
- 提供实时连接、会话管理、本地/消息队列推送与 SSE 编码和心跳。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiWebSocketAutoConfiguration](src/main/java/com/ruoyi/framework/websocket/config/RuoyiWebSocketAutoConfiguration.java)
- [RuoyiSseAutoConfiguration](src/main/java/com/ruoyi/framework/sse/config/RuoyiSseAutoConfiguration.java)
- [LoginUserHandshakeInterceptor](src/main/java/com/ruoyi/framework/websocket/core/security/LoginUserHandshakeInterceptor.java)
- [src/main/java](src/main/java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 读取对应自动配置、握手/会话管理与消息发送器，确认使用本地还是 MQ 方式。
3. 跨节点推送读取 MQ 与 tenant 集成，再核对 infra API 调用者和客户端断开行为。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-websocket -am verify
```

已有握手、WebSocket 发送器、MQ 推送、SSE 编码/会话/心跳等测试；真实浏览器连接与多实例投递需分开验证，不由模拟发送器推断。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- infra 提供对外推送 API/入口，Starter 承载连接与投递机制；实际启用看配置，不以类存在推断服务已开放。
- 消息消费时传递租户上下文的 Spring 兼容类 `InvocableHandlerMethod` 位于[多租户 Starter](../ruoyi-spring-boot-starter-biz-tenant/AGENTS.md)，须保留原包名。

## 6. 开发规范与交付检查

- 按租户、用户及会话目标校验投递，不得跨租户广播；未认证握手按既有契约拒绝。
- 覆盖断线清理、心跳、失败连接、重复/跨实例消息及 SSE 事件编码，避免失效会话持续占用资源。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
