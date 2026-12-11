# 后端总规范

继承[仓库总规范](../AGENTS.md)。本文件维护全部 Maven 工程的共同规则，具体职责与入口继续读取目标模块的 `AGENTS.md`。

## 1. 工程身份与导航

- Java 源码目标为 17，使用 JDK 17 构建；CI 配置 JDK 17/21 矩阵。以[父 POM](pom.xml)和[CI](../.github/workflows/ci.yml)为准。
- Maven groupId 为 `com.ruoyi`，开发版本为 `1.0.0-SNAPSHOT`；当前没有 Maven Wrapper，使用 `mvn`。
- 模块化单体，功能模块以普通 JAR 参与装配，仅 `ruoyi-server` 启动 Spring Boot 应用。

| 工程 | 规范与边界 |
| --- | --- |
| ruoyi-dependencies | [BOM](ruoyi-dependencies/AGENTS.md)：依赖版本，不含业务代码 |
| ruoyi-common | [公共模块](ruoyi-common/AGENTS.md)：全项目通用类型与工具 |
| ruoyi-framework | [框架模块](ruoyi-framework/AGENTS.md)：15 个 Starter、技术机制与 SPI |
| ruoyi-server | [启动工程](ruoyi-server/AGENTS.md)：入口、扫描与运行配置 |
| ruoyi-module-system | [系统模块](ruoyi-module-system/AGENTS.md)：身份、组织、权限等通用能力 |
| ruoyi-module-infra | [基础设施模块](ruoyi-module-infra/AGENTS.md)：文件、配置、生成器与任务等 |
| ruoyi-module-bpm | [工作流模块](ruoyi-module-bpm/AGENTS.md)：Flowable，Java 命名空间为 `workflow` |

## 2. AI 读取顺序

1. 仓库规范、本文件、目标模块规范及[包结构主本](../docs/architecture/PACKAGES.md)。
2. 实际 Controller → Service → API/Mapper → 依赖实现；同步查看 DTO/VO、实体和相关测试。
3. 需要时读取前端调用、生成模板、SQL、运行配置及框架自动配置，不能仅依据 Java 文件判断装配和数据兼容。
4. 涉及旧安装升级时先读[包迁移说明](../docs/architecture/PACKAGE-MIGRATION.md)；涉及上游差异时读[上游来源](../docs/UPSTREAM.md)。

## 3. 包结构与依赖边界

- 按功能聚合再分层：`system.user.api`、`controller.admin`、`service`、`mapper`、`model.entity` 等；按需建包，不创建空架构层。
- 跨模块契约位于所属功能 `api`，契约 DTO 在 `api.dto`，实现位于本功能 `service`。跨模块只通过 API，不直接引用对方 Service、Mapper 或 DO；API 不反向依赖实现。
- `common` 不依赖 framework 或功能模块；framework 可依赖 common，不依赖功能实现。技术机制需要回调功能模块时，在对应 Starter 定义 `spi`。
- `模块.common` 只放本模块共享代码。短信供应商、文件存储、社交登录、工作流引擎适配仍归所属功能，不能因使用 SDK 就搬入全局 framework。
- 新模块核对父 POM、BOM、server 依赖和 `ruoyi.info.component-scan-packages`；源码目录存在不等于已装配。独立业务领域不能重新堆入通用底座模块。

| 类型 | 当前约定 |
| --- | --- |
| Controller | 按实际端分包并加端前缀，如 `controller.admin.AdminTenantController`、`controller.app.AppTenantController` |
| HTTP | 保持 `/admin-api`、`/app-api` 前缀和原业务路径；既有 Controller Bean 名保留兼容 |
| VO | 放功能 `model.vo`，不按 admin/app/web 分包，不跟随 Controller 批量改名 |
| DTO | 内部类型按需放 `model.dto`，对外契约放 `api.dto`；按功能及契约命名 |
| 端专用类型 | 字段、校验、权限语义不同才分开，现有 `AppXxxRespVO` 等可保留；契约相同则共用 |
| DO | MyBatis-Plus 数据库映射对象，位于 `model.entity`，保留 `XxxDO`，不批量改为 Entity |
| Service/Mapper/Convert | 按功能组织，保持现有名称，不随 Controller 的端标识拆分或改名 |

- 用户已明确：Controller 命名调整只同步其直接引用、必要模板和验证，不扩展到 Service、DO、VO、DTO。既有 `AdminAuthService`、`AdminUserDO` 不因本规则增删前缀。
- 当前没有独立 Web 端或其自动路由前缀；不能把浏览器使用管理前端理解成另有 `controller.web`。
- 流程模型功能已有 `workflow.model.vo`，不再嵌套为 `model.model`；完整例外以包结构主本为准。
- 改包或类型时核对 Spring Bean 名、扫描、XML、自动配置注册、反射、JSON 类型元数据和代码生成；数据库与缓存中的旧类名须迁移，不能清库掩盖。

## 4. 实现与契约

- Controller 负责请求适配及校验；Service 负责业务规则与事务；Mapper 负责数据访问。Service 不依赖 Controller 包内类型。
- 复用 `CommonResult`、`PageResult`、`ErrorCode`、`ServiceException` 及已有工具，不另建同义体系。核对完整 URL、方法、字段、空值、分页、错误码及调用方。
- 登录态、权限和租户校验覆盖列表、详情、附件、导出、异步任务与工作流操作，不仅检查菜单或按钮。
- 状态更新与幂等操作核对事务、并发和影响行数。自定义 MyBatis statement 避免与框架注入方法冲突；SQL 使用参数绑定。
- Java 使用 4 空格缩进，沿用模块的注入、转换和格式习惯，仅整理修改范围。公开类型、方法、关键字段用中文说明职责、约束、返回与失败语义；权限、并发和兼容代码解释原因。
- 接口文档按接口、业务逻辑、入参、出参、错误码组织；示例明确为演示且可解析，区分 HTTP 状态与业务错误码，不把仅修改文档当作行为已改变。

## 5. 构建与测试

以下命令均在**仓库根目录**执行；先确认 `java -version` 与 `mvn -version` 使用正确 JDK。

```bash
python3 scripts/check-architecture.py
mvn -B -ntp -f backend/pom.xml verify
```

- 单模块命令见子工程规范；`-pl` 路径相对 `backend/pom.xml`，`-am` 同时构建上游依赖，但不会自动测试所有下游调用方。
- 包或类迁移需要 `clean verify` 避免旧 class 残留；公共层、SPI、扫描或跨模块变更按影响运行下游或完整 reactor。
- 单测优先使用已有用例。H2、模拟 Redis、Mock 或引擎内存测试通过，不代表 MySQL、Redis、HTTP 或供应商真实链路通过。
- 代码生成器变化需同步对应契约和预期，并运行快照、引用及动态编译测试；不无审查地重生成全部预期。
- 登录、租户、文件或流程行为变更，在已授权的本地环境核查相关成功、拒绝和兼容链路；本地脚本的副作用见[脚本规范](../scripts/AGENTS.md)。
- 静态架构检查基于源码声明和 import，不覆盖反射、间接依赖或运行时装配；检查通过后仍需针对变更核对这些入口。

## 6. 交付检查

- 接口、框架、SQL、前端和生成器的必要调用方已同步；包与依赖边界符合约定，未扩大用户要求的改名范围。
- 记录最终代码实际执行的命令、结果、跳过项和未覆盖的真实依赖；不将仅编译通过表述为端到端通过。
- 数据变更遵循[数据库规范](../database/AGENTS.md)，装配变更遵循[启动工程规范](ruoyi-server/AGENTS.md)，提交版本和授权统一遵循根规范。
