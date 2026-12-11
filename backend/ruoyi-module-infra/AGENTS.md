# 基础设施模块工程规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-module-infra`。
- Java 根包：`com.ruoyi.infra`；普通 JAR，由 server 装配。
- 文件、配置、代码生成、任务、API 日志、数据库与 Redis 管理，以及消息推送入口。

## 2. 模块导航

- [POM](pom.xml)
- [CodegenEngine](src/main/java/com/ruoyi/infra/codegen/service/inner/CodegenEngine.java)
- [FileConfigDO](src/main/java/com/ruoyi/infra/file/model/entity/FileConfigDO.java)
- [file](src/main/java/com/ruoyi/infra/file)
- [job](src/main/java/com/ruoyi/infra/job)
- [logger](src/main/java/com/ruoyi/infra/logger)
- [resources](src/main/resources)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 进入对应功能，读取 Controller → Service → API/Mapper 或文件客户端。
3. 生成器变更读取 codegen 模板及测试预期；存储变更读取配置实体、序列化与迁移说明。
4. 核对前端 infra 调用、文件下载/上传或任务的真实使用链路，再选择测试。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f backend/pom.xml -pl ruoyi-module-infra -am verify
```

已有 FileServiceImplTest、文件客户端测试、CodegenEngine 各模板与契约测试、日志和推送测试。选择受影响用例；外部存储真实链路需单独记录实际目标和结果，不能泄露凭据。

## 5. 本工程关键事实

- 跨模块开放 file.api.FileApi、config.api.ConfigApi、websocket.api.WebSocketSenderApi、sse.api.SseSenderApi。
- 文件客户端与其配置属于 file.storage，不放全局 framework；持久化类名与 JSON 类型信息需要兼容旧安装。
- 代码生成输出按功能组织，Controller 区分端，VO 不按端分包；Maven bpm 与 Java workflow 的映射必须保留。
- 生成器包含多种前端模板，不表示本仓库部署了多个前端工程；当前实际管理端只有 frontend。
- 任务配置管理位于本模块，Quartz 执行机制属于 job Starter；WebSocket/SSE 通用机制位于 websocket Starter。

## 6. 开发规范与交付检查

- 文件操作核对访问权限、大小、文件名、流关闭及失败清理；不把导出、直链或下载入口视为自动安全。
- 生成器变更运行相关快照、前端契约、主子表引用及动态编译测试，审查预期差异后再更新。
- 持久化配置或缓存类型变更同步增量迁移，禁止清库或清空 Redis 代替兼容处理。
- 远程存储、监控与推送未连接时明确限制，不将 Mock 或本地文件测试当作远端验收。
