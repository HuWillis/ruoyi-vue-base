# 认证授权与操作日志 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-security`。
- Java 包：`com.ruoyi.framework.security / com.ruoyi.framework.operatelog`。
- 提供 Spring Security 适配、登录上下文、令牌/权限扩展及操作日志机制。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiSecurityAutoConfiguration](src/main/java/com/ruoyi/framework/security/config/RuoyiSecurityAutoConfiguration.java)
- [RuoyiWebSecurityConfigurerAdapter](src/main/java/com/ruoyi/framework/security/config/RuoyiWebSecurityConfigurerAdapter.java)
- [TokenAuthenticationFilter](src/main/java/com/ruoyi/framework/security/core/filter/TokenAuthenticationFilter.java)
- [RuoyiOperateLogConfiguration](src/main/java/com/ruoyi/framework/operatelog/config/RuoyiOperateLogConfiguration.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 读取安全配置、TokenAuthenticationFilter、LoginUser 与安全工具，再追踪 SPI 实现。
3. 核对 Web 前缀/用户类型及业务 @PreAuthorize，不能单靠路由名称推断访问规则。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-security -am verify
```

本模块目前没有 src/test。功能模块现有认证测试与 Web 集成测试可提供部分证据；过滤器或权限链变化仍需相应 HTTP 成功和拒绝路径验证。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 认证技术栈为 Spring Security；令牌校验和权限通过 security.spi 回调，功能实现不回流到框架。
- 操作日志回调位于 operatelog.spi，记录行为与执行日志须遵循现有契约。

## 6. 开发规范与交付检查

- 修改认证链覆盖无令牌、非法/过期令牌、权限拒绝、异常清理及适用端；不扩大匿名白名单掩盖失败。
- 不启用模拟认证替代真实登录验收；安全上下文与日志不得泄露或跨请求串用身份。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
