# 多租户 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-biz-tenant`。
- Java 包：`com.ruoyi.framework.tenant`。
- 提供租户上下文、请求处理以及数据库、缓存、任务和消息的租户协作机制。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiTenantAutoConfiguration](src/main/java/com/ruoyi/framework/tenant/config/RuoyiTenantAutoConfiguration.java)
- [TenantContextHolder](src/main/java/com/ruoyi/framework/tenant/core/context/TenantContextHolder.java)
- [InvocableHandlerMethod](src/main/java/org/springframework/messaging/handler/invocation/InvocableHandlerMethod.java)（消息处理时传递租户上下文，保留 Spring 原包名）
- [src/main/java/com/ruoyi/framework/tenant](src/main/java/com/ruoyi/framework/tenant)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先读自动配置与上下文，再按问题检查过滤器、SQL/缓存或异步集成。
3. 读取当前忽略规则与功能实现，核对授权范围和异常清理行为，不能猜测哪些表或路径豁免。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-biz-tenant -am verify
```

已有 TenantUtilsTest；它不覆盖全部真实多租户链路。跨租户行为变更需使用明确授权的不同租户与数据验证，拒绝一个错误请求头不能代表完整隔离验收。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 功能回调契约位于 tenant.spi，system 负责具体租户能力。
- 租户隔离涉及 Web、MyBatis、Redis、Quartz 和消息路径，不能只看请求头是否存在。

## 6. 开发规范与交付检查

- 覆盖缺失/非法租户、跨租户读写与忽略范围，禁止通过扩大忽略清单解决权限失败。
- 核对线程切换、消息重试及任务完成后的上下文恢复；多租户缓存键不能串数据。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
