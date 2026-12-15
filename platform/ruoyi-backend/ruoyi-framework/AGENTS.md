# 框架总规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../../AGENTS.md)。修改具体 Starter 前继续读取其工程规范。

## 1. 工程身份

- `ruoyi-framework` 为 Maven 聚合工程，打包类型为 `pom`，包含 15 个 Starter。
- 提供技术机制、自动配置、扩展 SPI 和测试支持，不承载 system/infra/workflow 的功能实现。
- Java 命名空间按技术组件划分；全项目通用类型已独立到 `ruoyi-common`，不全部堆在 framework。

## 2. 子工程导航

构建清单以[聚合 POM](pom.xml)为准。

| 机制 | 工程规范 |
| --- | --- |
| 数据权限 | [ruoyi-spring-boot-starter-biz-data-permission](ruoyi-spring-boot-starter-biz-data-permission/AGENTS.md) |
| 地区与 IP | [ruoyi-spring-boot-starter-biz-ip](ruoyi-spring-boot-starter-biz-ip/AGENTS.md) |
| 多租户 | [ruoyi-spring-boot-starter-biz-tenant](ruoyi-spring-boot-starter-biz-tenant/AGENTS.md) |
| Elasticsearch | [ruoyi-spring-boot-starter-elasticsearch](ruoyi-spring-boot-starter-elasticsearch/AGENTS.md) |
| Excel 与字典 | [ruoyi-spring-boot-starter-excel](ruoyi-spring-boot-starter-excel/AGENTS.md) |
| 定时任务与异步 | [ruoyi-spring-boot-starter-job](ruoyi-spring-boot-starter-job/AGENTS.md) |
| 监控与追踪 | [ruoyi-spring-boot-starter-monitor](ruoyi-spring-boot-starter-monitor/AGENTS.md) |
| 消息队列 | [ruoyi-spring-boot-starter-mq](ruoyi-spring-boot-starter-mq/AGENTS.md) |
| 数据访问 | [ruoyi-spring-boot-starter-mybatis](ruoyi-spring-boot-starter-mybatis/AGENTS.md) |
| 接口保护 | [ruoyi-spring-boot-starter-protection](ruoyi-spring-boot-starter-protection/AGENTS.md) |
| Redis 与缓存 | [ruoyi-spring-boot-starter-redis](ruoyi-spring-boot-starter-redis/AGENTS.md) |
| 认证授权与操作日志 | [ruoyi-spring-boot-starter-security](ruoyi-spring-boot-starter-security/AGENTS.md) |
| 测试支持 | [ruoyi-spring-boot-starter-test](ruoyi-spring-boot-starter-test/AGENTS.md) |
| Web 与接口通用机制 | [ruoyi-spring-boot-starter-web](ruoyi-spring-boot-starter-web/AGENTS.md) |
| WebSocket 与 SSE | [ruoyi-spring-boot-starter-websocket](ruoyi-spring-boot-starter-websocket/AGENTS.md) |

## 3. AI 读取顺序

1. 后端共同规则、目标 Starter 规范和 POM，确认是运行机制还是测试设施。
2. 自动配置、配置属性、注册清单及关键实现；有些工具模块没有自动配置，不假设统一入口。
3. SPI 和实际功能实现，以及 server 的有效依赖/配置；条件装配必须以源码与运行结果为依据。
4. 相关测试及调用方。涉及数据、路由或消息类型时同步读取迁移说明和兼容契约。

## 4. 构建与测试

仓库根目录、JDK 17，按影响选择单个 Starter（命令见其规范）；框架公共契约影响多个消费者时验证完整后端：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml verify
```

单模块命令中的 `-am` 不会自动包含所有功能模块消费者。公共 SPI、自动配置、Web/安全或数据库机制变化通常还需验证相关功能模块，必要时运行完整后端 reactor。各子规范明确已有测试和缺口，不能把没有自身测试的模块 verify 当作功能验收。

## 5. 本工程关键事实

- 允许依赖 common，禁止依赖 system/infra/workflow 实现；组件间依赖需有明确理由，不为复用一个类引入整层循环依赖。
- 令牌/权限、操作日志、租户、字典、API 日志扩展分别位于 security、operatelog、tenant、dict、apilog 的 `spi`，不搬回 `common.biz`。
- 字典扩展在 Excel Starter，操作日志在 Security Starter，API 日志在 Web Starter，SSE 在 WebSocket Starter；不要只凭 artifactId 猜测源码归属。
- 具体短信供应商、文件存储、社交登录和 Flowable 适配属于功能模块；是否使用第三方库不是迁入 framework 的依据。
- 自动配置的 classpath/属性条件、顺序和回退行为属于公开契约。新增或改名配置类同步检查 Spring Boot 注册清单和消费配置。
- 多租户 Starter 中的 [InvocableHandlerMethod](ruoyi-spring-boot-starter-biz-tenant/src/main/java/org/springframework/messaging/handler/invocation/InvocableHandlerMethod.java) 是 Spring 消息处理兼容类，保留原包名，不迁移到 `com.ruoyi`。

## 6. 开发规范与交付检查

- 各 Starter 公开 SPI、配置类和 Bean 按[后端注释规范](../AGENTS.md#代码注释规范)说明启用条件、默认值、单位、覆盖方式及失败语义。检查实际绑定值和注册文件，不从属性名推断开关。
- 按[高频质量检查](../AGENTS.md#高频质量检查)复核装配。对支持开关或自定义 Bean 的组件，分别验证默认启用条件、显式禁用、用户提供实现和可选依赖缺失。禁用后不应启动无用连接或线程，必要依赖缺失时不能静默放行。
- 改机制前确定实际调用者、启用条件与旧行为；属性默认值、序列化、线程上下文和路由变化须考虑既有应用兼容。
- 对上下文、锁、连接、流与线程池核对异常清理；缓存、消息和异步逻辑核对租户传播及重试语义。
- 沿用既有 SPI，只有明确复用需要才扩展；不把业务接口复制成框架的第二套业务模型。
- 验证覆盖机制本身和受影响消费者；记录外部数据库、Redis、消息系统、搜索或监控未连接的部分。
- 交付前运行架构检查，自查 POM、注册文件、实际调用方和必要迁移，避免只改 Java import。
