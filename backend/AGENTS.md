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

## 4. 代码规范与质量检查

适用于本次新增和修改的代码。每完成一个可编译单元就检查排版、注释与契约，不为补规范批量改动历史文件。

### 排版与命名

- Java 使用 4 空格缩进，一行一条语句、一个字段声明。类型和方法注解独立成行，参数注解可随参数书写。方法体与构造器展开，长参数、链式调用和条件按语义换行。
- `if/else`、`for`、`while`、`do` 使用大括号，不嵌套三元表达式。权限和状态组合条件用有业务含义的变量或方法表达。
- 显式导入用到的类型与静态成员，不新增通配符 import。名称表达职责和单位，移除本次引入的无用导入、调试输出、无效赋值和注释掉的旧实现。
- 成员按静态常量及字段、实例字段、构造器、方法排列，各组间留空行。纯静态工具类用 `final` 和私有构造器，已有等效 Lombok 写法可沿用。

### 分层与公共写法

- Controller 做请求适配、参数校验和响应转换。Service 执行业务、资源权限与事务，不依赖 Controller 包内类型。Mapper 在查询和写入时约束数据范围。分端入口复用业务规则，不从 CRUD 基类自动公开操作。
- 分开核对菜单可见性、接口权限和资源范围。身份与租户按服务端认证及租户上下文确认，不能仅信任请求参数。列表、详情、统计、附件、导出、异步任务和工作流都要覆盖授权与拒绝。
- 普通 JSON 接口复用 `CommonResult`，分页数据用 `PageResult`。固定结构用具名 VO/DTO，不能直接暴露 DO。动态表单等确有动态键时说明 `Map` 的来源和校验规则。二进制下载按实际响应契约处理。
- 业务失败复用稳定的 `ErrorCode` 和 `ServiceException`，保留可定位的内部原因，对外只返回安全文案。不能把权限拒绝或依赖失败伪装成空列表。
- 新增依赖优先用构造器和 `final` 字段，已有 `@Resource` 按模块惯例维护，不通过静态容器隐藏依赖。复用现有 Convert、MapStruct 或 `BeanUtils`，对租户、角色、状态和敏感字段明确允许映射的方向，禁止直接信任请求同名字段。
- 分页在数据源执行，校验页码、条数和排序字段。使用 [PageParam](ruoyi-common/src/main/java/com/ruoyi/common/model/PageParam.java) 时，普通请求从第 1 页开始，每页 1 至 200 条。`PAGE_SIZE_NONE` 供导出等明确路径在服务端设置，不能让普通请求跳过上限。

### MyBatis-Plus 与自定义 Mapper 命名

1. 先看具体 Mapper、[BaseMapperX](ruoyi-framework/ruoyi-spring-boot-starter-mybatis/src/main/java/com/ruoyi/framework/mybatis/core/mapper/BaseMapperX.java) 及其父接口，再查注解 SQL、XML 的 `namespace` 和 `id`。区分复用现有 SQL 的 Java `default` 方法与新增映射语句。
2. MyBatis 以命名空间和语句 ID 定位 SQL。Java 参数重载不会产生独立的 statement ID。自定义语句占用框架注入名可能使注入被跳过，使用表达意图的独立名称（如 `updateStatusIfMatch`），同步调用方，不能靠传 `null` 或换重载规避。
3. SQL 值用 `#{id}` 等参数绑定。动态列名或排序方向从允许集合选择，禁止直接拼接外部输入。区分“未传筛选条件”和“允许的 ID 集合为空”，后者不得因 `inIfPresent` 省略条件而扩大范围。
4. 条件写入带资源范围、预期状态或版本。核对影响行数，单条状态迁移未命中时按契约处理冲突、重复或不存在。涉及并发或事务时，用目标数据库验证绑定、授权、拒绝、竞争和回滚。

### 代码注释规范

- 生产类、接口、枚举及有业务含义的内部类型用中文 Javadoc 写明职责、使用场景和边界。接口方法、`public`/`protected` 方法及显式构造器用 Javadoc 说明调用契约。
- 逐个核对 `@param <T>` 和 `@param name`，说明参数含义、单位、范围和空值。非 `void` 方法用 `@return` 说明空结果、布尔值或状态含义。调用方需要处理的异常用 `@throws` 写清触发条件。没有对应项时不写空标签。
- 本期新类型和新公开方法单独写一行 `@since 1.0.0`。它是首次引入版本的 Javadoc 标签，不写成 `@Since` 注解，不在修改旧方法时重置版本或补造作者。
- VO、DTO、DO、枚举与配置字段说明业务含义、单位、状态、来源和必要默认值。核对 `@Schema`、校验注解、序列化名称和配置绑定，已有说明充分时避免重复抄写。
- 权限豁免、锁顺序、事务传播、幂等、失效与兼容逻辑说明原因和失败后果。复杂私有方法与 Spring Bean 写清适用条件。注释不能代替校验。
- 覆写方法可用 `{@inheritDoc}` 继承完整契约，差异另写。简单访问器可简写。生成结果不手工补注释，需调整输出时修改生成源或模板并验证。行为变化同步[接口文档](../docs/AGENTS.md#接口文档)。

### 高频质量检查

按变更逐项人工复核。当前 [CI](../.github/workflows/ci.yml) 的后端步骤运行架构脚本与 Maven `verify`，没有 Sonar 扫描步骤。只有实际取得对应提交的报告才能给出 Sonar 结论。

| 检查项 | 核对内容 |
| --- | --- |
| 方法职责 | 复杂分支先处理失败条件，提取可命名的独立逻辑。普通业务方法超过 7 个参数时评估是否有自然的值对象，避免为凑数量包装依赖。 |
| 重复与残留 | 复用已有常量和工具。检查死分支、未使用成员、重复转换、空 catch 和调试代码。 |
| 反射与封装 | 优先公开 API 和框架扩展点，不新增 `setAccessible(true)` 或 `trySetAccessible()` 绕过可见性。对外集合避免暴露可变内部状态。 |
| 空值与数值 | 区分缺值、零和空集合。金额用 `BigDecimal` 或明确的整数最小单位，避免用二进制浮点构造金额或直接比较浮点金额。时间写清时区和精度。 |
| 凭据与日志 | 安全相关随机值使用 `SecureRandom` 或已有安全生成器。SLF4J 用占位符，禁止硬编码密钥、`printStackTrace` 和记录凭据、原始敏感请求或含敏感字段的对象。 |
| 异常与资源 | 转换异常时保留必要因果并脱敏。捕获 `InterruptedException` 后向上传递或恢复中断标志。自有可关闭资源优先用 try-with-resources，调用方持有的流按契约处理。 |
| 事务与权限 | 核对代理调用、事务边界、缓存失效、重试副作用和失败回滚。对变更涉及的身份、资源、操作、租户和状态分别验证允许与拒绝，撤权后复查旧会话。 |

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

## 6. 排查与交付检查

- 排查时从触发输入追到状态写入者、入口、分支与先后顺序，再核对事件、回调、事务、缓存和回滚。区分现场事实、直接原因、根因与推测。证据不足时说明缺失环节、时间范围及可用的脱敏关联标识。
- Maven 失败先区分编译、装配、坐标、仓库响应、网络与本地缓存。按[依赖管理规范](ruoyi-dependencies/AGENTS.md)定位，不能用旧 class、改版本或清空整个仓库掩盖失败。
- 对照最终 diff 先检查代码、注释和上述风险，再比较旧接口的路径、入参、默认筛选、响应、错误码、SQL 范围和事务行为，核对前端、框架及生成器调用方。
- 回归用例尽可能证明旧实现失败、修复后通过。对受影响的真实依赖复测，记录最终命令、数量、失败或跳过原因与验证范围。仅文档变更按根规范检查。
- 复杂变更按需附[调用链或时序图](../docs/AGENTS.md#调用链与时序图)，写明失败分支及兼容影响。数据变更遵循[数据库规范](../database/AGENTS.md)，装配变更遵循[启动工程规范](ruoyi-server/AGENTS.md)。
