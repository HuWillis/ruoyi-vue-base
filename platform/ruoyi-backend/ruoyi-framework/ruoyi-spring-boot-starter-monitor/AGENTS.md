# 监控与追踪 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-monitor`。
- Java 包：`com.ruoyi.framework.tracer`。
- 提供追踪、指标与监控客户端相关集成。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiTracerAutoConfiguration](src/main/java/com/ruoyi/framework/tracer/config/RuoyiTracerAutoConfiguration.java)
- [RuoyiMetricsAutoConfiguration](src/main/java/com/ruoyi/framework/tracer/config/RuoyiMetricsAutoConfiguration.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 读取 Tracer/Metrics 自动配置、属性与当前应用配置。
3. 追踪请求或异步链路的上下文传播，再核对目标采集端实际配置。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-monitor -am verify
```

本模块目前没有 src/test。verify 只能提供编译和上游证据；指标暴露、Trace 导出及后台可见性需分别验证并说明未连接的后端。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 当前 POM 包含 OpenTelemetry、Prometheus、SkyWalking 日志工具和 Spring Boot Admin 客户端相关依赖。
- 依赖存在不表示采集端、导出器或监控后台已接通；infra 的管理功能与此 Starter 不等同。

## 6. 开发规范与交付检查

- 标签避免高基数与敏感值，日志/Span 不记录密码、令牌或完整业务载荷。
- 监控失败不能无意改变业务响应；验证采集开关、上下文清理与性能影响。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
