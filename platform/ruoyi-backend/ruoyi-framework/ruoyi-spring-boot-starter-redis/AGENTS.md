# Redis 与缓存 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-redis`。
- Java 包：`com.ruoyi.framework.redis`。
- 提供 Redis、Redisson、缓存管理与序列化配置。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiRedisAutoConfiguration](src/main/java/com/ruoyi/framework/redis/config/RuoyiRedisAutoConfiguration.java)
- [RuoyiCacheAutoConfiguration](src/main/java/com/ruoyi/framework/redis/config/RuoyiCacheAutoConfiguration.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先读 Redis/Cache 自动配置及自定义序列化，再追踪具体 RedisDAO 或缓存调用。
3. 涉及租户缓存时读取 tenant 集成；类型迁移先读仓库包迁移说明与迁移脚本。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-redis -am verify
```

本模块目前没有 src/test。verify 不提供 Redis 真实兼容证据；序列化变更需验证旧值读取、往返结果、TTL 与受影响消费者。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- Redis key/hash key 与 value/hash value 的序列化约定不同，读取实际配置后再改。
- 缓存可能包含类型元数据；包名、字段及时间序列化变更需考虑已有值兼容。

## 6. 开发规范与交付检查

- 保持 TTL、键命名与租户维度语义，覆盖空值、失效及旧值读取。
- 不得清空共享 Redis 或删除全部缓存规避兼容问题；迁移需明确目标、试运行及恢复方式。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
