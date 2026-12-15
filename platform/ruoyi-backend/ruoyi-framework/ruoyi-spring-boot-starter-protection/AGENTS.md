# 接口保护 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-protection`。
- Java 包：`com.ruoyi.framework.idempotent / lock4j / ratelimiter / signature`。
- 提供幂等、分布式锁、限流与接口签名机制。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [IdempotentAspect](src/main/java/com/ruoyi/framework/idempotent/core/aop/IdempotentAspect.java)
- [ApiSignatureAspect](src/main/java/com/ruoyi/framework/signature/core/aop/ApiSignatureAspect.java)
- [RuoyiRateLimiterConfiguration](src/main/java/com/ruoyi/framework/ratelimiter/config/RuoyiRateLimiterConfiguration.java)
- [RuoyiLock4jConfiguration](src/main/java/com/ruoyi/framework/lock4j/config/RuoyiLock4jConfiguration.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先定位所用注解/切面和自动配置，再读 Redis 或锁调用与受保护接口。
3. 核对键生成、用户/租户维度、签名输入、有效期与异常分支。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-protection -am verify
```

已有 ApiSignatureTest；当前没有为所有保护机制提供完整测试覆盖。受影响的锁、限流和幂等行为需补足相称证据，真实 Redis 原子行为单独验证。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 签名、幂等与限流是独立保护机制，不替代身份认证、租户或资源权限。
- Redis 和 Lock4j 等依赖参与实现，TTL、原子性与锁释放会影响实际行为。

## 6. 开发规范与交付检查

- 验证并发重复、过期、失败重试、重放以及锁释放；不能只测一次正常请求。
- 保护失败不能统一放行，异常响应遵循既有契约；签名密钥和原始凭证不得入日志。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
