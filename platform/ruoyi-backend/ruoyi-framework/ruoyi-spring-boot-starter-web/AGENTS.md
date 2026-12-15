# Web 与接口通用机制 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-web`。
- Java 包：`com.ruoyi.framework.web / apilog / jackson / swagger / xss / desensitize / encrypt / banner`。
- 提供 MVC、错误响应、接口日志、JSON、文档、脱敏/XSS 与接口加密等机制。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiWebAutoConfiguration](src/main/java/com/ruoyi/framework/web/config/RuoyiWebAutoConfiguration.java)
- [WebProperties](src/main/java/com/ruoyi/framework/web/config/WebProperties.java)
- [GlobalExceptionHandler](src/main/java/com/ruoyi/framework/web/core/handler/GlobalExceptionHandler.java)
- [RuoyiApiLogAutoConfiguration](src/main/java/com/ruoyi/framework/apilog/config/RuoyiApiLogAutoConfiguration.java)
- [RuoyiJacksonAutoConfiguration](src/main/java/com/ruoyi/framework/jackson/config/RuoyiJacksonAutoConfiguration.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 按问题读取 WebProperties、自动配置或异常处理器，再跟踪拦截器/过滤器及调用方。
3. 路由变化核对 Controller 包与注解、前端基础地址、用户类型和安全规则；日志变化核对脱敏。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-web -am verify
```

已有 FeatureControllerPrefixTest、GlobalExceptionHandlerTest、GlobalExceptionContentTypeResolverTest、ApiAccessLogSanitizeTest、DesensitizeTest、ApiEncryptTest；路径或过滤器变化需覆盖实际 HTTP 契约。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- admin/app 包匹配与自动路径前缀由 Web 配置处理；当前没有独立 web 端的自动前缀。
- API 日志回调属于 apilog.spi，ServletUtils 属于此 Starter，业务返回类型来自 common。

## 6. 开发规范与交付检查

- 保留完整路径、HTTP 状态、业务错误码及 Content-Type 语义；不能把所有异常统一转换成成功。
- 核对敏感字段、请求体可重复读取、异常响应和串流下载，加密/XSS 改动不能破坏真实载荷。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
