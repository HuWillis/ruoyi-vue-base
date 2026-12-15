# 后端总规范

继承[仓库总规范](../../AGENTS.md)。本文件维护全部 Maven 工程的共同规则，具体职责与入口继续读取目标模块的 `AGENTS.md`。

## 1. 工程身份与导航

- 生产代码、测试和生成的 Java 代码统一使用 Java 8 语法与标准库 API。[父 POM](pom.xml) 使用 `--release 8` 编译项目代码。Spring Boot 等依赖仍要求 JDK 17，使用 JDK 17 构建、运行，[CI](../../.github/workflows/ci.yml) 保留 JDK 17/21 矩阵。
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

1. 仓库规范、本文件、目标模块规范及[包结构主本](../../delivery/ruoyi-docs/architecture/PACKAGES.md)。
2. 实际 Controller → Service → API/Mapper → 依赖实现；同步查看 DTO/VO、实体和相关测试。
3. 需要时读取前端调用、生成模板、SQL、运行配置及框架自动配置，不能仅依据 Java 文件判断装配和数据兼容。
4. 涉及旧安装升级时先读[包迁移说明](../../delivery/ruoyi-docs/1.0.md#旧版迁移)；涉及上游差异时读[上游来源](../../delivery/ruoyi-docs/1.0.md#上游来源)。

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
- 新类优先用构造器和 `final` 字段。扩展既有类或生成模板时沿用其 `@Resource` 等注入方式，避免同类混用多种字段注入或用静态容器隐藏依赖。
- 有字段改名、派生或权限差异时，优先在功能 Convert 或 MapStruct 中显式映射。普通同构转换可沿用项目的 `BeanUtils`。租户、角色、状态与敏感字段按允许方向赋值，禁止直接信任请求同名字段。
- 多个入口共用的状态映射、精度和舍入规则收敛到已有枚举、转换器或所属功能的工具中。金额与数量保留单位和精度，未提供的展示值按契约保留空值，不能擅自填零或使用魔法值。
- 分页在数据源执行，校验页码、条数和排序字段。使用 [PageParam](ruoyi-common/src/main/java/com/ruoyi/common/model/PageParam.java) 时，普通请求从第 1 页开始，每页 1 至 200 条。`PAGE_SIZE_NONE` 供导出等明确路径在服务端设置，不能让普通请求跳过上限。

### 持久化实体设计

- 每个 `XxxDO` 对应一张应用表，放在功能的 `model.entity`。HTTP 入参和出参使用 `XxxReqVO`、`XxxRespVO`，跨模块传输使用 DTO。复杂业务计算或内部查询条件可按需引入 BO、Query，简单 CRUD 不要求逐层创建同构对象。
- 对照[应用表设计](../ruoyi-database/AGENTS.md#应用表设计)核对表名、主键、列名、类型、长度、精度、可空性和默认值。应用实体的主键与业务列同名转驼峰，例如 `@TableId(value = "user_id", type = IdType.ASSIGN_ID)` 配合 `Long userId`。创建时忽略请求主键，更新时使用原值。接口保留 `id`，Hutool 和 Jackson 分别用 `@Alias("id")`、`@JsonProperty("id")`，MapStruct 显式映射。枚举和集合明确存储格式、类型处理器与读写转换。数据库生成列不参与应用写入。
- [BaseDO](ruoyi-framework/ruoyi-spring-boot-starter-mybatis/src/main/java/com/ruoyi/framework/mybatis/core/dataobject/BaseDO.java) 已包含创建、更新审计字段和 `@TableLogic deleted`。[TenantBaseDO](ruoyi-framework/ruoyi-spring-boot-starter-biz-tenant/src/main/java/com/ruoyi/framework/tenant/core/db/TenantBaseDO.java) 另含 `Long tenantId`。子类不重复声明继承字段。审计人使用稳定的字符串标识，核对服务端自动填充与无登录用户场景，不从请求复制审计、删除或租户字段。
- 常规租户实体继承 `TenantBaseDO`，禁止叠加 `@TenantIgnore`。平台实体继承 `BaseDO`，明确标记 `@TenantIgnore`，登记在[平台表清单](../ruoyi-database/AGENTS.md#租户归属)和架构检查中。租户字段禁止从 VO、DTO 复制或通过普通更新转移。
- 登录后核对凭证租户与请求租户，拒绝不一致和保留编号。平台专用入口使用 `@PlatformOnly` 并保留功能权限。平台和普通租户共用入口时，服务层按当前身份限制可操作的资源和范围。切换租户要同时校验平台身份、访问权限和目标有效性，退出或抛错后还原上下文。租户内仍需校验部门、用户及资源权限。
- 角色、用户角色、角色菜单和部门数据范围归当前租户。授权前整批校验用户、角色、菜单和部门，越界请求不得部分写入。标准菜单受套餐约束，自建导航不能添加权限标识。权限缓存命中后仍需核对当前套餐和菜单启用状态。回归覆盖跨租户编号、套餐收缩及无效授权后原关系保持不变。
- [租户拦截器](ruoyi-framework/ruoyi-spring-boot-starter-biz-tenant/src/main/java/com/ruoyi/framework/tenant/core/db/TenantDatabaseInterceptor.java)覆盖应用 Mapper。自定义 SQL、关联查询、批量更新、物理删除和引擎 API 分别验证。绕过仅限职责明确的最小范围，公共回调先验证来源及记录归属，再切入目标租户执行写入。
- Redis、本地缓存、锁、序号按租户隔离。独立于租户的凭证索引只用于定位身份。对象存储使用租户目录，上传登记、签名、下载与删除都核对元数据及对象归属，私有资源不得使用公开桶。切勿仅靠前端隐藏或路径难猜保护文件。
- 异步任务、消息、定时任务和工作流显式传递并恢复上下文，缺失身份不得沿用上一任务。租户任务按有效租户执行，Flowable 查询同时约束引擎租户，附件等不支持租户过滤的接口先核验父资源。至少验证两个租户的读写、缓存命中、批量操作与异常后线程复用。
- 日志、纯关联等表按保留和删除要求选择字段。不含 `deleted` 的表不能直接套用上述两个基类。[审计填充器](ruoyi-framework/ruoyi-spring-boot-starter-mybatis/src/main/java/com/ruoyi/framework/mybatis/core/handler/DefaultDBFieldHandler.java)的插入逻辑依赖 `BaseDO`，独立实体要明确如何填充审计字段、如何隔离租户。
- [MyBatis-Plus 配置](ruoyi-framework/ruoyi-spring-boot-starter-mybatis/src/main/java/com/ruoyi/framework/mybatis/config/RuoyiMybatisAutoConfiguration.java)已注册乐观锁插件。使用插件时标注 `@Version`，更新时传入读取到的版本，验证 SQL 包含版本条件、更新成功后版本递增、旧版本更新返回冲突。
- 多对多关系由关联表维护。以用户岗位为例，接口可保留 `postIds`，服务按需组装返回值。修改现有双写逻辑前核对所有读写入口和历史差异，明确省略字段、`null`、空集合的语义，防止更新用户资料时误清岗位。主记录和关联记录在同一事务中更新，验证失败时一并回滚。
- [DO 模板](ruoyi-module-infra/src/main/resources/codegen/java/dal/do.vm)根据 `tenant_id` 选择 `TenantBaseDO` 或 `BaseDO`。无租户列时先核实平台属性，生成器不能代替共享审批或自动豁免。核对生成结果的父类、公共字段排除和生成列处理。变更生成规则时同步验证模板与生成结果，见[生成器检查](ruoyi-module-infra/AGENTS.md#数据访问与验证)。

### MyBatis-Plus 与自定义 Mapper 命名

1. 先看具体 Mapper、[BaseMapperX](ruoyi-framework/ruoyi-spring-boot-starter-mybatis/src/main/java/com/ruoyi/framework/mybatis/core/mapper/BaseMapperX.java) 及其父接口，再查注解 SQL、XML 的 `namespace` 和 `id`。区分复用现有 SQL 的 Java `default` 方法与新增映射语句。
2. MyBatis 以命名空间和语句 ID 定位 SQL。Java 参数重载不会产生独立的 statement ID。自定义语句占用框架注入名可能使注入被跳过，使用表达意图的独立名称（如 `updateStatusIfMatch`），同步调用方，不能靠传 `null` 或换重载规避。
3. SQL 值用 `#{id}` 等参数绑定。动态列名或排序方向从允许集合选择，禁止直接拼接外部输入。区分“未传筛选条件”和“允许的 ID 集合为空”，后者不得因 `inIfPresent` 省略条件而扩大范围。
4. 条件写入带资源范围、预期状态或版本。核对影响行数，单条状态迁移未命中时按契约处理冲突、重复或不存在。涉及并发或事务时，用目标数据库验证绑定、授权、拒绝、竞争和回滚。

遇到 `BindingException` 或找不到参数时，对照实际 statement、XML 占位符和方法的 `@Param` 名称。优先查同名 `insert`、`update` 等映射是否覆盖框架行为。已冲突时让自定义写入使用独立 ID，验证原有调用和新条件写入。仅发现同名 Java 方法不能判定冲突，参见[授权记录更新](ruoyi-module-system/AGENTS.md#授权记录更新)。

### 外部调用与状态同步

- 变更状态时列出实际写入入口，包括单条与批量操作、导入、定时任务、消息、回调和补偿。共用校验放在能覆盖这些入口的服务中，核对主记录、关联数据、缓存及通知在成功与失败时的一致性。
- 通过现有客户端或适配器调用外部服务，分别判断传输结果、业务返回和后续回执。明确超时、重试和幂等依据。尽量缩短持锁事务，说明必须在事务内执行的调用及回滚无法撤销的副作用。
- 批量与异步写入区分全部成功、部分完成、确定失败和结果未知。按业务键核对已完成项，超时后先查实际结果或依据幂等契约处理。不能把结果未知当作从未执行，也不能把锁冲突当作业务完成。

### 代码注释规范

- 生产类、接口、枚举及有业务含义的内部类型用中文 Javadoc 写明职责、使用场景和边界。接口方法、`public`/`protected` 方法及显式构造器用 Javadoc 说明调用契约。
- 逐个核对 `@param <T>` 和 `@param name`，说明参数含义、单位、范围和空值。非 `void` 方法用 `@return` 说明空结果、布尔值或状态含义。调用方需要处理的异常用 `@throws` 写清触发条件。没有对应项时不写空标签。
- 本期新类型和新增公开成员在各自 Javadoc 中单独写一行 `@since 1.0.0`。向已有类添加公开成员时，类保留原版本，成员写自己的首次引入版本。不使用 `@Since` 注解，不补造作者或日期。
- VO、DTO、DO、枚举与配置字段说明业务含义、取值边界、来源和必要默认值。金额、数量、时间写清单位和精度，状态写清取值，标识写清指向的对象。字段名与实际来源不同要点明源字段及转换依据。核对 `@Schema`、校验注解、序列化名称和配置绑定。
- 权限豁免、锁顺序、事务传播、幂等、失效与兼容逻辑说明原因和失败后果。复杂私有方法与 Spring Bean 写清适用条件。注释不能代替校验。
- 覆写方法可用 `{@inheritDoc}` 继承完整契约，差异另写。简单访问器可简写。生成结果不手工补注释，需调整输出时修改生成源或模板并验证。行为变化同步[接口文档](../../delivery/ruoyi-docs/AGENTS.md#接口文档)。

### 高频质量检查

提交前按改动逐项自查。规则号便于定位 SonarJava 报告，数值作为本项目新增或修改代码的复核标准。当前 [CI](../../.github/workflows/ci.yml) 运行架构检查和 Maven `verify`，没有 Sonar 扫描步骤。未取得扫描报告时只记录人工检查，不宣称已测出复杂度或通过质量门禁。

| 规则索引 | 提交前检查 |
| --- | --- |
| S3011 | 用公开 API、JavaBean 属性或框架扩展点，不新增 `setAccessible(true)`、`trySetAccessible()` 绕过可见性。 |
| S1213、S1118 | 按[排版与命名](#排版与命名)检查静态成员顺序及纯工具类构造器。 |
| S3776、S3358 | 单方法认知复杂度目标不超过 15。优先早返回、按职责提取方法并拆开嵌套三元，避免靠机械拆行降低表面复杂度。 |
| S107 | 普通业务方法超过 7 个参数时，优先将有共同含义的输入提取为请求对象或值对象。不要把无关依赖打包，也不擅改框架覆写签名或公开协议。 |
| S4144、S1192 | 相同职责的重复实现提取共用逻辑。同义字符串字面量出现 3 次及以上时复用或提取具名常量，不合并仅值相同的不同业务概念。 |
| S125、S108 | 移除注释掉的旧实现、无效占位、调试残留和空分支，尤其检查空 catch。 |
| S1128、S1144、S1068、S1481、S1854 | 清理无用导入、私有方法和字段、局部变量及未读取的赋值。删除前核实反射、序列化、模板和框架调用。 |
| S2384 | 不直接保存或返回外部可变集合引用，按契约使用防御性复制。公开静态集合保持不可修改，注意元素自身的可变性。 |
| S2119、S2068 | 普通随机数避免反复创建生成器，并发场景可用 `ThreadLocalRandom`。凭据相关值使用 `SecureRandom` 或已有安全生成器。禁止硬编码凭据。 |
| S2111、S1244、S2259 | 金额按契约用十进制字符串构造 `BigDecimal` 或整数最小单位，避免 `new BigDecimal(double)` 和浮点直接判等。解引用或拆箱前检查可空值，区分缺值、零和空集合。时间写清时区。 |
| S1166、S2142、S2095 | 转换异常保留必要因果并脱敏。捕获 `InterruptedException` 后向上传递或恢复中断标志。自有资源优先用 try-with-resources，调用方持有的流按契约处理。 |
| 日志、事务与权限 | SLF4J 用占位符，不拼接日志、不用 `printStackTrace`，不记录凭据、敏感请求原文或含敏感字段的对象。核对代理调用、事务边界、缓存失效和失败回滚。按身份、操作、资源、租户和状态验证允许与拒绝，撤权后复查旧会话。 |

有对应版本的质量报告时，逐条处理变更引入的问题并复核结果。无法验证或有争议的项说明依据与范围，不通过禁用规则、排除文件或泛化抑制来消除告警。

## 5. 构建与测试

以下命令均在**仓库根目录**执行；先确认 `java -version` 与 `mvn -version` 使用正确 JDK。

```bash
python3 delivery/ruoyi-deploy/scripts/check-architecture.py
mvn -B -ntp -f platform/ruoyi-backend/pom.xml verify
```

- 单模块命令见子工程规范；`-pl` 路径相对 `platform/ruoyi-backend/pom.xml`，`-am` 同时构建上游依赖，但不会自动测试所有下游调用方。
- 包或类迁移需要 `clean verify` 避免旧 class 残留；公共层、SPI、扫描或跨模块变更按影响运行下游或完整 reactor。
- 单测优先使用已有用例。H2、模拟 Redis、Mock 或引擎内存测试通过，不代表 MySQL、Redis、HTTP 或供应商真实链路通过。
- 代码生成器变化需同步对应契约和预期，并运行快照、引用及动态编译测试；不无审查地重生成全部预期。
- 登录、租户、文件或流程行为变更，在已授权的本地环境核查相关成功、拒绝和兼容链路；本地脚本的副作用见[脚本规范](../../delivery/ruoyi-deploy/scripts/AGENTS.md)。
- 静态架构检查基于源码声明和 import，不覆盖反射、间接依赖或运行时装配；检查通过后仍需针对变更核对这些入口。

## 6. 排查与交付检查

- 从触发输入追到实际写入者，按时间串起请求、任务、消息、回调、事务、缓存和回滚。当前字段值或更新时间只能证明现状，不能单独证明由谁触发。区分现场事实、直接原因、根因和推测。
- 证据不足时及时指出缺失环节、时间窗口、脱敏业务标识，给出可用的 traceId 或消息 ID 查询条件及待验证问题。继续核对独立调用链，不能把直接报错点当成已查明的根因。
- Maven 失败先区分编译、装配、坐标、仓库响应、网络与本地缓存。依赖获取受阻按[依赖管理规范](ruoyi-dependencies/AGENTS.md#依赖获取失败时的验证)做定向验证。
- 对照最终 diff 先检查代码、注释和上述风险，再比较旧接口的路径、入参、默认筛选、响应、错误码、SQL 范围和事务行为，核对前端、框架及生成器调用方。
- 回归用例尽可能证明旧实现失败、修复后通过。对受影响的真实依赖复测，记录最终命令、数量、失败或跳过原因与验证范围。仅文档变更按根规范检查。
- 受影响的旧链路按 [README](../../README.md) 核实本项目本地容器和依赖，运行业务需要的回归。环境不具备时说明原因和替代证据。按[调用链与时序图](../../delivery/ruoyi-docs/AGENTS.md#调用链与时序图)说明关键路径、失败分支和兼容影响。数据变更遵循[数据库规范](../ruoyi-database/AGENTS.md)，装配变更遵循[启动工程规范](ruoyi-server/AGENTS.md)。
