# 定时任务与异步 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-job`。
- Java 包：`com.ruoyi.framework.quartz`。
- 提供 Quartz 调度、JobHandler 调用与异步自动配置。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiQuartzAutoConfiguration](src/main/java/com/ruoyi/framework/quartz/config/RuoyiQuartzAutoConfiguration.java)
- [RuoyiAsyncAutoConfiguration](src/main/java/com/ruoyi/framework/quartz/config/RuoyiAsyncAutoConfiguration.java)
- [JobHandlerInvoker](src/main/java/com/ruoyi/framework/quartz/core/handler/JobHandlerInvoker.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 读取 Quartz/Async 自动配置、JobHandlerInvoker 与实际 JobHandler。
3. 核对 infra 的任务创建/执行记录以及异常重试、并发和调度参数。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-job -am verify
```

本模块目前没有 src/test。verify 不代表真实调度执行；调度语义变化需验证实际触发、失败和重复执行，使用专用本地任务而非真实业务任务。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 任务配置管理位于 infra.job；框架负责执行机制，不承载具体业务任务。
- 租户任务协作由 tenant Starter 提供，修改执行链必须核对上下文与异常传播。

## 6. 开发规范与交付检查

- 重复执行和重试需要业务幂等；不能吞掉异常让任务记录显示成功。
- 修改 `JobHandlerInvoker` 时按首次执行、允许重试、次数耗尽核对 `refireCount`、重试间隔与异常传播。区分业务执行失败和执行日志写入失败，外部结果未知时先按[状态同步规则](../../AGENTS.md#外部调用与状态同步)核实已完成的副作用。
- 线程池与调度配置改动检查任务结束和失败时的资源、上下文清理。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
