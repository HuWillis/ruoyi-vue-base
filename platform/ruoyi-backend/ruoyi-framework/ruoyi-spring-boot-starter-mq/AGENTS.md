# 消息队列 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-mq`。
- Java 包：`com.ruoyi.framework.mq`。
- 提供 Redis 消息与多种消息中间件的生产、消费适配。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RedisMQTemplate](src/main/java/com/ruoyi/framework/mq/redis/core/RedisMQTemplate.java)
- [RedisPendingMessageResendJob](src/main/java/com/ruoyi/framework/mq/redis/core/job/RedisPendingMessageResendJob.java)
- [RuoyiRedisMQProducerAutoConfiguration](src/main/java/com/ruoyi/framework/mq/redis/config/RuoyiRedisMQProducerAutoConfiguration.java)
- [RuoyiRedisMQConsumerAutoConfiguration](src/main/java/com/ruoyi/framework/mq/redis/config/RuoyiRedisMQConsumerAutoConfiguration.java)
- [RuoyiRabbitMQAutoConfiguration](src/main/java/com/ruoyi/framework/mq/rabbitmq/config/RuoyiRabbitMQAutoConfiguration.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 确定实际使用的消息后端，读取对应配置、模板、消费者和序列化类型。
3. 重试问题先读 pending 处理及业务幂等，再核对 tenant 的消息上下文传播。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-mq -am verify
```

已有 RedisPendingMessageResendJobTest。其他消息后端及真实投递需按受影响范围验证，Mock 或 Redis 用例不代表 Kafka/RabbitMQ/RocketMQ 已验收。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- POM 包含 Redis、Kafka、RabbitMQ、RocketMQ 相关依赖，实际启用由消费者配置与条件装配决定。
- Redis pending 消息有重发处理；不能假定消息恰好一次或所有消息系统都已接通。

## 6. 开发规范与交付检查

- 处理重复、失败、重试、确认与多实例消费，不能先确认后吞掉业务异常。
- [Redis Stream 重发测试](src/test/java/com/ruoyi/framework/mq/redis/core/job/RedisPendingMessageResendJobTest.java)区分消息体仍存在和已被裁剪两条路径。前者核对重投后对原记录的确认，后者清理 pending 不能视为业务消费成功。变更重发逻辑时，另验未取得锁、重投失败、重投成功但确认失败等分支，检查是否丢失或重复处理。
- 消息类型或包名变化检查历史载荷兼容；不得清空队列代替迁移。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
