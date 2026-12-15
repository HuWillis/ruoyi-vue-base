# 测试支持 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-test`。
- Java 包：`com.ruoyi.framework.test`。
- 向其他模块提供数据库、Redis、Mockito 测试基类及测试工具，供消费者的测试使用，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [BaseDbUnitTest](src/main/java/com/ruoyi/framework/test/core/ut/BaseDbUnitTest.java)
- [BaseRedisUnitTest](src/main/java/com/ruoyi/framework/test/core/ut/BaseRedisUnitTest.java)
- [BaseMockitoUnitTest](src/main/java/com/ruoyi/framework/test/core/ut/BaseMockitoUnitTest.java)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先读目标基类和测试资源初始化，再读使用它的功能模块测试。
3. 核对测试上下文、清理范围及依赖作用域，避免测试设施意外参与运行装配。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-test -am verify
```

本模块没有自己的 src/test；verify 主要验证测试支持代码及上游。修改基类后必须选择实际消费者或完整 reactor 测试，不能仅凭该模块通过交付。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 测试基类位于 src/main/java，因为它们需要作为依赖被其他模块的测试使用。
- H2、模拟 Redis、对象生成器等是测试设施，不代表真实 MySQL 或 Redis 的行为完全相同。

## 6. 开发规范与交付检查

- 改动基类必须运行实际消费者测试，防止共享上下文或清理方式造成串扰。
- Mock 只隔离必要边界，不替换被测核心逻辑；不要以放宽初始化和忽略异常让测试通过。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
