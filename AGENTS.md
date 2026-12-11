# RuoYi Vue Base 仓库协作规范

适用于本仓库全部目录。当前开发基线为 **1.0.0**，Maven 开发版本为 `1.0.0-SNAPSHOT`。本文件维护共同约束和工程入口；详细包设计以[包结构约定](docs/architecture/PACKAGES.md)为主本，能力范围以[功能边界](docs/SCOPE.md)为准。

## 沟通、范围与授权

- 默认简体中文，结论在前，表达简洁；代码、命令和日志保留原文。
- 用户最新明确决定优先于旧文档和历史结论。历史对话、记忆和其他代理结论只作线索，必须通过当前源码、依赖或运行结果复核。
- 修改前核实仓库、分支、HEAD、远程和未提交内容，先读相关规范与调用链。审查默认只读，保留已有工作。
- 非简单改动先说明本次范围，明确“输入/条件 → 期望行为 → 验证方法”，包括权限、失败与兼容场景。业务规则不清楚时先查资料，仍不明确再询问。
- 每处修改须对应当前需求及其必需调用方。用户要求调整 Controller 时，只同步 Controller、直接引用、对应生成模板和必要验证；不得推导为 Service、Mapper、DO、VO、DTO 的批量改名或全项目格式化。
- 新发现的独立问题单独说明，不混入当前变更。引用关系修复不等于授权调整业务规则、响应字段、接口路径或数据结构。
- 已授权的常规步骤直接完成。同一需求沿用已确认分支；需要隔离新代码需求时使用独立分支，文档任务不因此扩展为业务开发。
- 不擅自 stash、reset、clean、覆盖他人工作或重写已推送历史。提交、推送、合并、发布及真实数据操作按当前会话授权执行；已有授权不重复询问。
- 不输出或提交密码、令牌、私钥、完整凭证配置、真实业务数据及本机临时文件。`.env`、`.local/`、开发环境覆盖配置、日志和构建产物保持忽略跟踪。

## 工程入口与技术边界

本项目是保留系统管理、基础设施和 Flowable 工作流的模块化单体，只有 `ruoyi-server` 一个应用启动入口。Java 根包和 Maven groupId 为 `com.ruoyi`。

| 修改范围 | 入口与职责 |
| --- | --- |
| 本地开发、构建和服务启动 | [README](README.md)、[开发约定](CONTRIBUTING.md) |
| 聚合构建与插件 | [backend/pom.xml](backend/pom.xml) |
| 依赖版本 | [ruoyi-dependencies](backend/ruoyi-dependencies/pom.xml) |
| 全项目通用类型、异常、工具 | [ruoyi-common](backend/ruoyi-common) |
| 技术机制、SPI、自动配置和测试支持 | [ruoyi-framework](backend/ruoyi-framework) |
| 身份、组织、权限、租户、字典和通知 | [ruoyi-module-system](backend/ruoyi-module-system) |
| 文件、配置、代码生成、任务和 API 日志 | [ruoyi-module-infra](backend/ruoyi-module-infra) |
| 流程模型、实例、任务和 Flowable 集成 | [ruoyi-module-bpm](backend/ruoyi-module-bpm)，Java 包为 `workflow` |
| 应用装配、配置和扫描 | [ruoyi-server](backend/ruoyi-server) |
| Vue 3 管理前端 | [frontend/package.json](frontend/package.json) |
| 数据库初始化与升级 | [database/mysql](database/mysql)、[包名迁移说明](docs/architecture/PACKAGE-MIGRATION.md) |
| 上游同步与验证证据 | [上游来源](docs/UPSTREAM.md)、[验证记录](docs/VALIDATION.md) |

- Java 源码目标为 17；使用 JDK 17 构建，CI 配置 JDK 17/21 矩阵。前端使用 Vue 3、TypeScript、Element Plus，Node/pnpm 要求以 `frontend/package.json` 为准。
- 保持现有 Spring Security、MyBatis-Plus、Redis 和 Flowable 技术栈。没有明确需求时不切换认证框架、不拆微服务、不引入额外架构层或依赖。
- 商城、支付、CRM、ERP 等领域实现不属于本底座。新增独立业务模块按已确认需求接入，不能放回 system、infra 或 framework。
- 新模块同时核对聚合 POM、BOM、server 依赖及 `ruoyi.info.component-scan-packages`，不能只创建目录就宣称已接入。

## 包结构与命名

- 先按功能聚合，再在功能内分层，例如 `system.user.api`、`system.user.controller.admin`、`system.user.service`、`system.user.mapper`、`system.user.model.entity`。
- 跨模块接口放在所属功能的 `api`，契约 DTO 放 `api.dto`，实现放本功能 `service`。跨模块通过 API 协作，不直接引用对方 Service、Mapper 或实体。
- `common` 不依赖 framework 或功能模块；framework 可以依赖 common，不能反向依赖功能实现。框架扩展契约放相应组件的 `spi`。
- `模块.common` 仅放本模块真正共享的代码。文件存储、短信供应商、社交登录等适配归所属功能，不因使用第三方 SDK 就搬进全局 framework。

| 类型 | 已确认约定 |
| --- | --- |
| Controller | 按实际端分包并加类名前缀，例如 `controller.admin.AdminTenantController`、`controller.app.AppTenantController` |
| HTTP 前缀 | admin 为 `/admin-api`，app 为 `/app-api`；不能仅改 Java 包或类名就改变接口地址 |
| VO | 统一放功能 `model.vo`，不再按 admin/app/web 分包；不跟随 Controller 批量加前缀 |
| DTO | 内部传输按需放 `model.dto`，跨模块放 `api.dto`；按功能和契约命名 |
| 端专用 VO/DTO | 字段、校验或权限语义不同才保留独立类型；契约相同则共用，例如文件上传共用 `FileUploadReqVO` |
| DO | MyBatis-Plus 数据库映射对象，位于功能 `model.entity`；保留现有 `XxxDO` 命名，不批量改为 Entity |
| Service、Mapper、Convert | 按功能组织，保持现有类名；不因 Controller 区分端而增加、删除端前缀或拆成两套 |

- 当前已有 `AdminAuthService`、`AdminUserDO` 等名称，不把它们当成本次 Controller 规则带来的新增命名，也不未经授权统一去前缀。
- 当前没有独立 Web 端及对应自动前缀；有明确独立契约时再设计，不能创建空包或虚构已接入的端。
- 改包或类名时同时检查 Spring Bean 名、组件/Mapper 扫描、XML、自动配置注册、反射、序列化类型和代码生成器。数据库或缓存中已有的类名不能靠清库解决。

## 实现、注释与接口契约

- 修复先定位根因，追踪 Controller → Service → API/Mapper → 实际依赖；不能只消除表面报错或放宽校验。
- Controller 负责请求适配和输入校验，Service 承载业务规则及事务，Mapper 负责数据访问；服务不得依赖 Controller 包内的类型。
- 复用现有 `CommonResult`、`PageResult`、`ErrorCode`、`ServiceException` 及已有工具，不另建同义返回、异常或分页体系。
- 权限和租户边界由服务端校验。列表、详情、附件、导出、异步任务及工作流操作都要核查真实身份与数据范围；前端菜单隐藏不能代替鉴权。
- 变更接口时核对实际请求方式、完整路径、JSON 字段、空值、分页、错误码和调用方。不凭页面文案或相似接口编造字段、状态与权限标识。
- 涉及条件更新、状态流转或幂等时检查事务和影响行数。自定义 MyBatis statement 避免与框架注入方法冲突，SQL 使用参数绑定，不拼接未经校验的输入。
- 不用假数据、占位实现、吞异常或无条件成功冒充完成；原型标明范围。异常保留必要因果，日志不得包含凭据或敏感请求内容。
- Java 使用 4 空格缩进，前端遵循现有 ESLint/Prettier/Stylelint；只整理本次修改范围。沿用模块已有注入和转换方式，不借功能修改批量替换写法。
- 新增或修改的公开类型、方法和关键字段补充有意义的中文契约说明：职责、参数约束、返回语义、失败条件及必要单位。权限、事务、并发和兼容逻辑说明原因，不逐行翻译代码。
- 新增公开契约可用 Javadoc/TSDoc 的小写 `@since 1.0.0` 标记首次引入版本；已存在成员保留真实历史，不批量补造作者、版本或日期，保留上游许可证和署名。
- 接口文档按接口、业务逻辑、入参、出参、错误码组织；示例可解析并明确为演示，区分 HTTP 状态与业务错误码。仅写文档不改变接口行为。

## 前端、数据与环境

- 前端改动先读对应页面、API、请求封装、路由与后端契约；保持加载、空数据、失败和权限拒绝的区别，不把错误转换为空列表冒充成功。
- 使用现有 pnpm 锁文件和脚本，不混用包管理器或顺手升级依赖。全新检出先执行 build 生成自动导入声明，再做类型检查。
- 初始化 SQL 和 `scripts/init-local.py` 用于新环境，不用于升级既有数据库。不得重跑初始化、删除卷或覆盖凭据来修复启动问题。
- 既有数据变更使用有依据的增量迁移，说明执行顺序、影响及恢复方法；涉及持久化类型、缓存和流程定义时按[迁移说明](docs/architecture/PACKAGE-MIGRATION.md)核对。
- 只操作本项目明确对应的进程、容器、端口和数据卷。启动前确认构建产物与当前源码一致，检查失败先定位原因，不停止其他项目服务。
- `scripts/smoke-local.py` 会写入并保留 Validation 流程记录，仅用于本项目本地测试数据；运行前确认目标，不把它用于生产。
- 依赖下载失败先区分网络、代理、缓存和坐标问题，不关闭 TLS 校验、不清空整个依赖缓存、不伪造依赖或用旧产物代替验证。

## 验证与完成标准

先运行相关已有检查，缺少关键行为证据才补测试。断言来自需求和契约，不复制实现；Mock 只隔离必要边界，不替换被测核心逻辑。

| 改动 | 相称的验证 |
| --- | --- |
| 仅文档 | 核对相对链接、目录、命令和事实；运行 `git diff --check`，不重复无关业务测试 |
| Java 包、命名、依赖边界 | `python3 scripts/check-architecture.py`；编译受影响模块和调用方，包迁移时做干净构建避免旧 class 残留 |
| 后端功能 | 使用正确 JDK 运行相关现有测试；必要时 `mvn -B -ntp -f backend/pom.xml verify`，跨模块影响时覆盖整个 reactor |
| 管理前端 | 在 `frontend` 执行 `pnpm build`、`pnpm ts:check`、`pnpm lint`；关键交互另做真实接口或浏览器检查 |
| 登录、租户、文件、流程、数据库或缓存 | 在已授权的本地环境验证受影响真实链路、失败和兼容场景；需要时运行 `python3 scripts/smoke-local.py` |
| 代码生成器 | 同步模板与契约对应的预期结果，运行现有快照、引用校验和动态编译测试；不通过无审查地重生成预期来掩盖差异 |

- 不删除测试、弱化断言或跳过失败检查来制造通过。已有外部服务测试的跳过情况如实记录，不算作实际链路通过。
- 交付前自查完整 diff 与最新需求；修改后使用最终源码重新验证受影响范围，不复用旧构建结论。
- 分别报告编译、静态检查、单测、真实依赖、HTTP、浏览器和发布结果。未配置的供应商、未运行的 JDK 或未覆盖的流程场景明确列出，不用推测补齐。
- 涉及行为或架构变化时维护相关文档和验证证据；文档历史记录不能代表当前所有功能已验收。
- 完成条件：范围内改动和必要调用方已同步，适用检查通过或明确说明阻塞，diff 无混入内容，提交/推送状态与实际一致。

## 中文提交与版本约定

- 提交标题使用 `type(版本号): 中文摘要`。当前使用 `1.0.0`，例如 `docs(1.0.0): 新增仓库协作规范`、`fix(1.0.0): 修复工作流任务查询条件`。
- `feat` 表示功能、`fix` 表示修复、`refactor` 表示不改变外部行为的重构、`docs` 表示文档、`test` 表示测试、`chore` 表示构建与维护。摘要描述最终实际变更，必要正文使用中文说明验证和限制。
- `1.0.0-SNAPSHOT` 是当前 Maven 开发版本，`1.0.0` 是本期基线；提交中的版本字段不等于已经发布正式版本。文档提交不自动升级依赖、修改应用版本、创建标签或发布 Release。
- 后续正式定版按不兼容变更、兼容功能、修复分别考虑主、次、补丁版本。实际版本调整同时核对父 POM、BOM、前端 package.json 和应用信息，不能仅改提交标题代替版本管理。
- 提交前核对分支、完整 diff 和暂存内容，分别运行 `git diff --check` 与 `git diff --cached --check`；只提交当前授权内容。
- 获准推送后核对远端分支与本地提交一致；没有确认时不声称已推送、CI 已通过或服务已部署。中文提交要求适用于新增提交，不据此改写已有历史。
