# 基础设施模块工程规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../../AGENTS.md)。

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
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-module-infra -am verify
```

已有 FileServiceImplTest、文件客户端测试、CodegenEngine 各模板与契约测试、日志和推送测试。选择受影响用例；外部存储真实链路需单独记录实际目标和结果，不能泄露凭据。

## 5. 本工程关键事实

- 跨模块开放 file.api.FileApi、config.api.ConfigApi、websocket.api.WebSocketSenderApi、sse.api.SseSenderApi。
- 文件客户端与其配置属于 file.storage，不放全局 framework；持久化类名与 JSON 类型信息需要兼容旧安装。
- 代码生成输出按功能组织，Controller 区分端，VO 不按端分包；Maven bpm 与 Java workflow 的映射必须保留。
- 生成器包含多种前端模板，不表示本仓库部署了多个前端工程；管理端源码位于 `apps/web/ruoyi-ui-admin`。
- 任务配置管理位于本模块，Quartz 执行机制属于 job Starter；WebSocket/SSE 通用机制位于 websocket Starter。

## 6. 开发规范与交付检查

### 编码与注释

- 按[后端注释规范](../AGENTS.md#代码注释规范)说明文件大小单位、路径归属、流由谁关闭、部分失败后的处理责任。预签名地址及其凭据不写入日志和示例。
- [Java 生成模板](src/main/resources/codegen/java)涉及方法、字段或包结构时，同步检查输出的注解、中文契约及导入。版本和作者必须有来源，不在模板中写死生成项目的历史。

### 数据访问与验证

- [FileMapper](src/main/java/com/ruoyi/infra/file/mapper/FileMapper.java) 继承 `BaseMapperX`，按配置编号和路径查最新记录。遵循[Mapper 命名规则](../AGENTS.md#mybatis-plus-与自定义-mapper-命名)，核查相同路径不同配置、重复路径、记录不存在及访问拒绝。
- [FileServiceImpl](src/main/java/com/ruoyi/infra/file/service/FileServiceImpl.java) 涉及存储客户端和数据库两处写入。按[质量检查](../AGENTS.md#高频质量检查)核查权限、大小、文件名、流关闭与失败清理。以 [FileServiceImplTest](src/test/java/com/ruoyi/infra/file/service/FileServiceImplTest.java) 为起点，另核对存储成功但数据库失败后的残留、重试与补偿，不能假定数据库回滚会撤销远程文件写入。
- 生成器变更运行相关快照、前端契约、[主子表包名及引用检查](src/test/java/com/ruoyi/infra/codegen/service/inner/CodegenEngineMasterSubPackageTest.java)和[集合字段生成代码动态编译测试](src/test/java/com/ruoyi/infra/codegen/service/inner/CodegenEngineCollectionTest.java)，审查预期差异后再更新。
- 持久化配置或缓存类型变更同步增量迁移，禁止清库或清空 Redis 代替兼容处理。
- 远程存储、监控与推送未连接时明确限制，不将 Mock 或本地文件测试当作远端验收。
- 联调上传时，对照[文件接口](src/main/java/com/ruoyi/infra/file/controller/admin/AdminFileController.java)与[前端上传实现](../../../apps/web/ruoyi-ui-admin/src/components/UploadFile/src/useUpload.ts)。后端接收文件与前端直传后登记是两条入口，改动校验、路径或响应时分别验证。直传超时先查对象及登记结果，重试时避免重复上传和重复记录。
