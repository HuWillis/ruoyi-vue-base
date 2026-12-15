# 项目结构与 Java 包说明

`ruoyi-vue-base` 是模块化单体。后端由 `ruoyi-server` 统一启动，系统管理、基础设施和工作流随它一起运行。找代码时先选 Maven 模块，再按功能进入 Java 包。例如用户分页接口在 `ruoyi-module-system` 的 `com.ruoyi.system.user.controller.admin` 中。

下面的目录树从仓库根目录起算。连续的单层目录用 `/` 合并，重复的分层只在代表性功能下展开。

[启动与配置](#启动与配置) · [系统管理](#系统管理) · [基础设施](#基础设施) · [工作流](#工作流) · [框架组件](#框架组件) · [公共模块](#公共模块) · [管理前端](#管理前端) · [新代码放在哪个包](#新代码放在哪个包)

## 后端工程

```text
platform/ruoyi-backend（后端 Maven 工程）
├─ ruoyi-server（启动和装配）
├─ ruoyi-module-system（系统管理，根包 com.ruoyi.system）
├─ ruoyi-module-infra（基础设施，根包 com.ruoyi.infra）
├─ ruoyi-module-bpm（工作流，根包 com.ruoyi.workflow）
├─ ruoyi-framework（技术组件，根包 com.ruoyi.framework）
├─ ruoyi-common（公共类型和工具，根包 com.ruoyi.common）
├─ ruoyi-dependencies/pom.xml（BOM，统一管理框架和第三方库版本）
├─ lombok.config（后端共享的 Lombok 配置）
└─ pom.xml（聚合以上模块，配置 Java 版本、编译和测试插件）
```

[父 POM](../../../platform/ruoyi-backend/pom.xml) 定义构建模块，[启动工程 POM](../../../platform/ruoyi-backend/ruoyi-server/pom.xml) 决定应用装配哪些功能。三个功能模块之间的直接 Maven 依赖为 `ruoyi-module-bpm → ruoyi-module-system → ruoyi-module-infra`，箭头从使用方指向依赖方。

## 启动与配置

```text
platform/ruoyi-backend/ruoyi-server（应用入口）
├─ src/main
│  ├─ java/com/ruoyi/server
│  │  └─ RuoyiServerApplication.java（启动 Spring Boot，按配置扫描组件）
│  └─ resources
│     ├─ application.yaml（公共配置、组件扫描范围和环境变量入口）
│     ├─ application-local.yaml（本地配置，允许 Flowable 自动建表和更新表结构）
│     ├─ application-prod.yaml（生产环境配置）
│     └─ logback-spring.xml（日志输出和滚动策略）
├─ Dockerfile（使用已构建的 target/ruoyi-server.jar 制作运行镜像）
└─ pom.xml（引入功能模块，生成可执行的 ruoyi-server.jar）
```

本地四容器部署使用 [delivery/ruoyi-deploy/docker/backend.Dockerfile](../../ruoyi-deploy/docker/backend.Dockerfile)，由构建阶段执行 Maven 打包。启动命令见 [Docker 部署指南](../DOCKER.md)。

## 系统管理

```text
platform/ruoyi-backend/ruoyi-module-system（身份、组织、权限和通知）
├─ src/main
│  ├─ java/com/ruoyi/system
│  │  ├─ auth（管理员登录、退出和权限信息）
│  │  │  ├─ controller/admin（管理端认证接口）
│  │  │  ├─ service（认证流程和登录校验）
│  │  │  ├─ cache（二维码登录状态）
│  │  │  ├─ model/vo（登录请求、令牌响应和菜单数据）
│  │  │  └─ convert（认证结果转换）
│  │  ├─ user（管理员用户和个人资料）
│  │  │  ├─ api（供其他模块调用的用户接口）
│  │  │  │  ├─ AdminUserApi.java（用户查询和校验契约）
│  │  │  │  ├─ dto（跨模块返回的用户信息）
│  │  │  │  └─ event（用户资料变更消息）
│  │  │  ├─ controller/admin
│  │  │  │  ├─ AdminUserController.java（用户列表、维护和导入导出）
│  │  │  │  └─ AdminUserProfileController.java（个人资料维护）
│  │  │  ├─ service
│  │  │  │  ├─ AdminUserService.java（模块内部用户服务接口）
│  │  │  │  ├─ AdminUserServiceImpl.java（用户业务规则和查询逻辑）
│  │  │  │  └─ AdminUserApiImpl.java（实现对外的 AdminUserApi）
│  │  │  ├─ mapper/AdminUserMapper.java（用户表查询与更新）
│  │  │  ├─ model
│  │  │  │  ├─ entity/AdminUserDO.java（用户表映射）
│  │  │  │  └─ vo（分页、保存、导入及响应对象）
│  │  │  │     └─ profile（个人资料请求与响应）
│  │  │  ├─ convert/UserConvert.java（转换用户和部门信息）
│  │  │  └─ messaging/producer（发布用户资料变更消息）
│  │  ├─ dept（部门和岗位）
│  │  ├─ permission（角色、菜单、权限分配和数据权限接入）
│  │  ├─ tenant（租户和租户套餐）
│  │  │  └─ controller
│  │  │     ├─ admin（管理端租户接口）
│  │  │     └─ app（应用端租户接口）
│  │  ├─ dict（字典类型、字典数据和查询接口）
│  │  ├─ ip（地区树和 IP 归属地查询）
│  │  ├─ captcha（验证码配置、接口和缓存适配）
│  │  ├─ oauth2（客户端、授权和令牌管理）
│  │  ├─ social（第三方登录、社交账号绑定和微信接入）
│  │  ├─ logger（登录日志和操作日志）
│  │  ├─ notice（通知公告）
│  │  ├─ notify（站内信模板、发送和阅读状态）
│  │  ├─ mail（邮箱账号、邮件模板、发送和记录）
│  │  ├─ sms（短信验证码、模板和发送记录）
│  │  │  ├─ gateway（短信供应商客户端和配置）
│  │  │  └─ messaging（短信发送消息和消费者）
│  │  └─ common（系统模块共享的配置、常量和模型）
│  └─ resources
│     ├─ META-INF/services（验证码服务提供者注册文件）
│     └─ images（滑块和点选验证码图片）
├─ src/test（系统功能测试、测试配置和 SQL）
└─ pom.xml（系统模块的构建依赖）
```

### 用户分页查询经过哪些包

1. [用户管理页面](../../../apps/web/ruoyi-ui-admin/src/views/system/user/index.vue) 调用 [UserApi.getUserPage](../../../apps/web/ruoyi-ui-admin/src/api/system/user/index.ts)，请求路径为 `/system/user/page`。管理端请求加上前缀后得到 `GET /admin-api/system/user/page`。
2. [AdminUserController.getUserPage](../../../platform/ruoyi-backend/ruoyi-module-system/src/main/java/com/ruoyi/system/user/controller/admin/AdminUserController.java) 校验 `system:user:query` 权限，用 `UserPageReqVO` 接收查询条件。
3. [AdminUserServiceImpl.getUserPage](../../../platform/ruoyi-backend/ruoyi-module-system/src/main/java/com/ruoyi/system/user/service/AdminUserServiceImpl.java) 处理角色和部门条件，再调用 [AdminUserMapper.selectPage](../../../platform/ruoyi-backend/ruoyi-module-system/src/main/java/com/ruoyi/system/user/mapper/AdminUserMapper.java)。如果指定角色下没有用户，服务直接返回空页。
4. 结果非空时，Controller 查询部门信息并调用 [UserConvert](../../../platform/ruoyi-backend/ruoyi-module-system/src/main/java/com/ruoyi/system/user/convert/UserConvert.java) 组装 `UserRespVO`，最终返回 `CommonResult<PageResult<UserRespVO>>`。

## 基础设施

```text
platform/ruoyi-backend/ruoyi-module-infra（文件、任务、开发工具和运行管理）
├─ src/main
│  ├─ java/com/ruoyi/infra
│  │  ├─ file（文件上传、下载和存储配置）
│  │  │  ├─ api/FileApi.java（跨模块文件接口）
│  │  │  ├─ controller
│  │  │  │  ├─ admin（管理端文件和存储配置接口）
│  │  │  │  └─ app（应用端文件接口）
│  │  │  ├─ service（文件操作、配置管理和 FileApi 实现）
│  │  │  ├─ mapper（文件记录、二进制内容和配置的持久化）
│  │  │  ├─ model
│  │  │  │  ├─ entity（FileDO、FileContentDO 和 FileConfigDO）
│  │  │  │  └─ vo（上传参数、文件信息和配置的请求与响应）
│  │  │  ├─ convert（文件配置转换）
│  │  │  └─ storage（存储适配）
│  │  │     ├─ client（客户端接口、工厂和实现）
│  │  │     │  ├─ db（数据库）
│  │  │     │  ├─ local（本地文件系统）
│  │  │     │  ├─ ftp（FTP 服务器）
│  │  │     │  ├─ sftp（SFTP 服务器）
│  │  │     │  └─ s3（兼容 S3 的对象存储）
│  │  │     ├─ config（存储客户端装配）
│  │  │     ├─ enums（存储类型等枚举）
│  │  │     └─ utils（文件处理工具）
│  │  ├─ codegen（代码生成）
│  │  │  ├─ controller/admin（导入表结构、预览和下载代码）
│  │  │  ├─ service/inner（解析表结构、构造模板参数和渲染代码）
│  │  │  ├─ mapper（生成配置读写）
│  │  │  └─ model（表、列和生成选项）
│  │  ├─ config（参数配置管理）
│  │  ├─ db（数据源配置和表结构查询）
│  │  ├─ job（定时任务和执行日志）
│  │  ├─ logger（API 访问日志与异常日志）
│  │  ├─ monitor（服务监控）
│  │  │  └─ config（Spring Boot Admin 服务端配置）
│  │  ├─ redis（缓存和 Redis 运行信息查询）
│  │  ├─ websocket（WebSocket 消息发送接口和监听示例）
│  │  ├─ sse（服务端事件推送接口）
│  │  └─ common（基础设施模块共享的配置和常量）
│  └─ resources/codegen（代码生成模板）
│     ├─ java（Controller、Service、数据访问层和测试模板）
│     ├─ sql（数据库脚本模板）
│     └─ vue3（Vue 3 管理端模板）
├─ src/test（基础设施测试、生成结果快照和测试 SQL）
└─ pom.xml（基础设施模块的构建依赖）
```

要改生成结果，先看 [CodegenEngine](../../../platform/ruoyi-backend/ruoyi-module-infra/src/main/java/com/ruoyi/infra/codegen/service/inner/CodegenEngine.java) 如何选择 [模板](../../../platform/ruoyi-backend/ruoyi-module-infra/src/main/resources/codegen)。模板目录还包含 Vue 2、Vben 和 uni-app 等目标，当前项目运行的管理端源码在 [ruoyi-ui-admin](../../../apps/web/ruoyi-ui-admin)。

## 工作流

工作流的 Maven 模块名为 `ruoyi-module-bpm`，Java 根包为 `com.ruoyi.workflow`。管理端请求保留 `/admin-api/bpm` 路径，业务表沿用 `bpm_*`，Flowable 引擎表另行管理。

```text
platform/ruoyi-backend/ruoyi-module-bpm（流程设计、部署和审批）
├─ src/main/java/com/ruoyi/workflow
│  ├─ model（流程模型设计和部署）
│  │  ├─ controller/admin（模型管理接口）
│  │  ├─ service（模型保存、校验和部署）
│  │  ├─ convert（模型数据转换）
│  │  ├─ enums（节点、审批方式和流转策略）
│  │  └─ vo（模型请求与响应）
│  │     └─ simple（简易流程设计器的节点结构）
│  ├─ definition（已部署的流程定义和扩展信息）
│  ├─ category（流程分类）
│  ├─ form（动态表单）
│  ├─ group（审批用户组）
│  ├─ expression（流程表达式管理）
│  ├─ listener（流程监听器配置管理）
│  ├─ instance（流程实例）
│  │  ├─ api（跨模块发起、取消流程和更新实例变量）
│  │  │  ├─ dto（接口传输对象）
│  │  │  └─ event（实例状态事件和监听契约）
│  │  ├─ controller/admin（流程实例和抄送接口）
│  │  ├─ service（发起、查询、更新、抄送和 API 实现）
│  │  ├─ mapper（抄送记录读写）
│  │  ├─ model（实例相关实体、枚举和接口对象）
│  │  └─ cache（流程编号生成所需的 Redis 操作）
│  ├─ task（审批任务）
│  │  ├─ api（跨模块任务接口）
│  │  ├─ controller/admin（待办、已办和审批操作）
│  │  ├─ service（任务查询、状态更新和 API 实现）
│  │  └─ model（任务枚举和请求响应对象）
│  ├─ comment（流程评论）
│  ├─ message（流程通知内容组装和发送）
│  ├─ engine（Flowable 引擎集成）
│  │  ├─ config（引擎装配和 HTTP 请求配置）
│  │  ├─ behavior（用户任务、串行和并行多实例行为）
│  │  ├─ candidate（候选人计算和分配策略）
│  │  ├─ event（发布流程实例事件）
│  │  ├─ listener（运行时任务和实例监听器）
│  │  ├─ trigger（表单和 HTTP 触发器）
│  │  ├─ web（工作流 Web 配置与过滤器）
│  │  ├─ enums（候选策略、BPMN 常量和变量名）
│  │  └─ util（BPMN、简易模型和引擎工具）
│  └─ common（工作流共享的常量和模型）
├─ src/test（工作流测试、BPMN 样例和测试 SQL）
└─ pom.xml（Flowable 和系统管理模块等依赖）
```

流程配置页面维护的监听器在 `workflow.listener`，引擎接收实际事件的监听器在 `workflow.engine.listener`。查询流程状态看 `instance`，处理用户待办看 `task`。

## 框架组件

[ruoyi-framework/pom.xml](../../../platform/ruoyi-backend/ruoyi-framework/pom.xml) 聚合 15 个 Starter。下图括号中列出职责和 `com.ruoyi.framework` 下的包名。一个 Starter 可以包含多个包，具体启用哪些组件由应用依赖和自动配置条件决定。

```text
platform/ruoyi-backend/ruoyi-framework（技术组件和扩展接口）
├─ ruoyi-spring-boot-starter-web（Web 请求、日志和序列化）
│  └─ src/main/java/com/ruoyi/framework
│     ├─ web（接口前缀、过滤器、异常处理和 ServletUtils）
│     ├─ apilog（API 日志及回调接口）
│     ├─ swagger（接口文档配置）
│     ├─ jackson（JSON 序列化配置）
│     ├─ encrypt（接口加解密）
│     ├─ desensitize（数据脱敏）
│     ├─ xss（请求内容过滤）
│     └─ banner（启动横幅）
├─ ruoyi-spring-boot-starter-security（认证授权和操作日志）
│  └─ src/main/java/com/ruoyi/framework
│     ├─ security（Spring Security 配置和认证授权机制）
│     │  └─ spi（框架调用功能模块的接口）
│     │     ├─ oauth2（令牌创建和校验）
│     │     └─ permission（权限及数据范围查询）
│     └─ operatelog（操作日志采集与回调）
├─ ruoyi-spring-boot-starter-mybatis（数据访问，datasource、mybatis、translate）
├─ ruoyi-spring-boot-starter-redis（缓存和 Redis 访问，redis）
├─ ruoyi-spring-boot-starter-elasticsearch（搜索引擎配置，elasticsearch）
├─ ruoyi-spring-boot-starter-websocket（实时推送，websocket、sse）
├─ ruoyi-spring-boot-starter-monitor（监控和链路追踪，tracer）
├─ ruoyi-spring-boot-starter-protection（接口保护，idempotent、lock4j、ratelimiter、signature）
├─ ruoyi-spring-boot-starter-job（任务调度，quartz）
├─ ruoyi-spring-boot-starter-mq（消息队列，mq.rabbitmq、mq.redis）
├─ ruoyi-spring-boot-starter-excel（表格导入导出与字典转换，excel、dict）
├─ ruoyi-spring-boot-starter-test（测试基类和测试工具，test）
├─ ruoyi-spring-boot-starter-biz-tenant（租户上下文和隔离，tenant）
├─ ruoyi-spring-boot-starter-biz-data-permission（数据权限过滤，datapermission）
├─ ruoyi-spring-boot-starter-biz-ip（地区和 IP 工具，ip）
└─ pom.xml（Starter 聚合清单）
```

多租户 Starter 中的 [InvocableHandlerMethod](../../../platform/ruoyi-backend/ruoyi-framework/ruoyi-spring-boot-starter-biz-tenant/src/main/java/org/springframework/messaging/handler/invocation/InvocableHandlerMethod.java) 用于在消息处理时传递租户上下文。这是上游保留的兼容类，必须保持 `org.springframework.messaging.handler.invocation` 包名。

## 公共模块

```text
platform/ruoyi-backend/ruoyi-common（各模块可复用的基础类型）
├─ src/main/java/com/ruoyi/common
│  ├─ core（键值对和枚举取值接口）
│  ├─ model（通用响应和分页）
│  │  ├─ CommonResult.java（接口返回结果）
│  │  ├─ PageParam.java（分页查询参数）
│  │  ├─ PageResult.java（分页数据和总数）
│  │  ├─ SortablePageParam.java（支持排序的分页参数）
│  │  └─ SortingField.java（排序字段和方向）
│  ├─ enums（通用状态、用户类型和终端等枚举）
│  ├─ exception（错误码和异常）
│  │  ├─ ErrorCode.java（错误码定义）
│  │  ├─ ServiceException.java（业务异常）
│  │  └─ ServerException.java（服务端异常）
│  ├─ validation（枚举值、手机号和电话号码校验）
│  └─ util（集合、日期、JSON、对象转换等工具）
├─ src/test/java（公共类型和工具测试）
└─ pom.xml（公共模块的构建依赖）
```

## 管理前端

```text
apps/web/ruoyi-ui-admin（Vue 3、TypeScript、Element Plus 和 Pinia）
├─ src
│  ├─ main.ts（创建 Vue 应用并注册插件）
│  ├─ App.vue（根组件）
│  ├─ permission.ts（页面访问控制和路由守卫）
│  ├─ router（路由注册和页面跳转）
│  ├─ store/modules（用户、权限、字典和工作流等状态）
│  ├─ config/axios（请求配置、身份凭据、错误处理和请求取消）
│  ├─ api（按功能封装 HTTP 请求）
│  │  ├─ login（登录、退出和租户查询）
│  │  ├─ system（系统管理接口）
│  │  ├─ infra（基础设施接口）
│  │  └─ bpm（工作流接口）
│  ├─ views（页面）
│  │  ├─ Login（登录和第三方登录）
│  │  ├─ Home（首页）
│  │  ├─ Profile（个人中心）
│  │  ├─ system（用户、组织、权限和租户等管理页面）
│  │  ├─ infra（代码生成、文件、任务和日志等管理页面）
│  │  └─ bpm（流程模型、实例、待办和已办页面）
│  ├─ layout（管理端页面布局）
│  ├─ components（可复用组件）
│  ├─ directives（自定义指令）
│  ├─ hooks（组合式函数）
│  ├─ plugins（Element Plus、表单、图表和国际化等插件）
│  ├─ locales（语言资源）
│  ├─ utils（认证、权限和通用工具）
│  ├─ types（源码中使用的类型声明）
│  ├─ assets（图片和图标等资源）
│  └─ styles（全局样式和主题变量）
├─ build/vite（Vite 插件和依赖优化配置）
├─ public（直接发布的静态文件）
├─ vite.config.ts（开发代理、路径别名和生产分包）
├─ package.json（脚本、依赖和包管理器版本）
└─ pnpm-lock.yaml（依赖锁文件）
```

## 数据库、部署与维护

```text
ruoyi-vue-base
├─ platform/ruoyi-database/mysql（MySQL 脚本）
│  ├─ 01-core.sql（系统管理和基础设施表）
│  ├─ 02-bpm.sql（工作流业务表）
│  ├─ 03-seed.sql.in（首次安装的种子数据模板）
│  └─ migrations（已有库的增量脚本）
├─ delivery/ruoyi-deploy/docker（镜像构建）
│  ├─ backend.Dockerfile（编译并打包 Spring Boot 应用）
│  └─ frontend.Dockerfile（构建 Vue 并交给 Nginx 托管）
├─ delivery/ruoyi-deploy/nginx/nginx.conf（单页应用路由、API 和实时连接代理）
├─ compose.init.yaml（首次初始化）
├─ compose.yaml（四个服务、端口、健康检查和数据卷）
├─ delivery/ruoyi-deploy/scripts
│  ├─ init-local.py（生成本地凭据、初始化 SQL 和前端开发配置）
│  ├─ run-backend.py（读取本地配置并启动已有 JAR）
│  ├─ check-architecture.py（检查 Java 包路径、命名和依赖边界）
│  ├─ smoke-local.py（验证真实登录和审批，会写入测试记录）
│  └─ migrate-package-cache.py（检查和迁移 Redis 中的旧 Java 类型名）
├─ delivery/ruoyi-docs
│  ├─ architecture（包说明与迁移工具使用的类型映射）
│  ├─ 1.0.md（功能范围、旧版迁移、验证记录与上游来源）
│  └─ DOCKER.md（Docker 部署与更新）
├─ .github/workflows/ci.yml（持续集成）
├─ .gitignore（本地配置和构建产物等忽略规则）
├─ AGENTS.md（仓库协作规范与开发约定）
├─ LICENSE（开源许可）
└─ README.md（项目介绍和启动入口）
```

## 新代码放在哪个包

先确定所属功能，再选择分层。已有功能按需增加目录，避免为每个功能预建一套空包。流程模型功能本身就叫 `model`，它的值对象直接放在 `workflow.model.vo`，不再套一层 `model`。

| 代码用途 | 相对功能包的路径 | 项目中的例子 |
| --- | --- | --- |
| 处理管理端、应用端 HTTP 请求 | `controller.admin`、`controller.app` | `AdminTenantController`、`AppTenantController` |
| 描述请求、查询参数和响应 | `model.vo` | `UserPageReqVO`、`UserRespVO` |
| 组织业务规则和事务、实现对外接口 | `service` | `AdminUserServiceImpl`、`AdminUserApiImpl` |
| 表达模块内服务之间传递的数据 | `model.dto` | `workflow.form.model.dto` |
| 映射数据表、执行数据库操作 | `model.entity`、`mapper` | `AdminUserDO`、`AdminUserMapper` |
| 转换不同层的数据对象 | `convert` | `UserConvert` |
| 向其他模块提供契约、传输对象和事件 | `api`、`api.dto`、`api.event` | `AdminUserApi`、`AdminUserRespDTO`、`AdminUserProfileUpdateMessage` |

### 多端接口和命名

- [WebProperties](../../../platform/ruoyi-backend/ruoyi-framework/ruoyi-spring-boot-starter-web/src/main/java/com/ruoyi/framework/web/config/WebProperties.java) 按 Controller 所在包匹配前缀。`controller.admin` 对应 `/admin-api`，`controller.app` 对应 `/app-api`。类名分别以 `Admin`、`App` 开头，维护既有接口时保留 URL 和 Spring Bean 名。
- 浏览器和移动 App 使用相同权限和契约时可共用应用端接口。当前没有独立的 `controller.web` 和自动前缀，只有出现独立契约时才新增端。
- 同一功能的不同端共用服务。VO 统一放在 `model.vo`，不按端建子包。文件上传和地区树分别共用 `FileUploadReqVO`、`AreaNodeRespVO`。契约有差异时用 `AppXxxRespVO` 等类名区分，DTO 同理。调整目录时保留已有方法参数和 JSON 字段。
- Service、Mapper、Convert 和 DO 按功能命名。`AdminUser`、`AdminAuth` 指管理员身份和认证模型，`AdminServer` 指 Spring Boot Admin 产品，保留这些名称。

### 模块依赖和回调

- **同一模块内**，不同功能可以互相调用服务。Service 不依赖 Controller 包。只有多个功能共享的常量、模型和配置才放在 `模块.common`。
- **跨功能模块**，调用方依赖对方的 `功能.api`，避免直接引用对方的 Service、Mapper 或实体。契约也不能反向引用实现。例如工作流的 [BpmMessageServiceImpl](../../../platform/ruoyi-backend/ruoyi-module-bpm/src/main/java/com/ruoyi/workflow/message/service/BpmMessageServiceImpl.java) 通过系统模块的 [NotifyMessageSendApi](../../../platform/ruoyi-backend/ruoyi-module-system/src/main/java/com/ruoyi/system/notify/api/NotifyMessageSendApi.java) 发送站内信，实现位于 `system.notify.service`。
- **框架需要业务信息时**，由框架定义 SPI 回调接口，功能模块实现。权限和令牌在 `security.spi`，租户在 `tenant.spi`，字典在 `dict.spi`，操作日志和 API 日志分别在 `operatelog.spi`、`apilog.spi`。例如 `system.permission.api.PermissionApi` 继承 `security.spi.permission.PermissionCommonApi`。
- **公共层与框架层**，`common` 可使用 Spring、Jackson、Hutool 等库，不依赖 `framework` 或功能模块。`framework` 可依赖 `common`，不依赖功能模块的实现。短信供应商、文件存储、第三方登录和 Flowable 适配由各自功能维护。

### 接入模块与检查

1. 新增独立业务模块时，在 [父 POM](../../../platform/ruoyi-backend/pom.xml) 注册模块，在 [启动工程 POM](../../../platform/ruoyi-backend/ruoyi-server/pom.xml) 引入依赖。
2. 在 [application.yaml](../../../platform/ruoyi-backend/ruoyi-server/src/main/resources/application.yaml) 的 `ruoyi.info.component-scan-packages` 中追加新根包。通过环境变量 `RUOYI_INFO_COMPONENT_SCAN_PACKAGES` 覆盖时提供完整清单，保留 `com.ruoyi.server`、`com.ruoyi.system`、`com.ruoyi.infra`、`com.ruoyi.workflow`。避免把整个框架加入业务扫描范围。
3. [MyBatis 自动配置](../../../platform/ruoyi-backend/ruoyi-framework/ruoyi-spring-boot-starter-mybatis/src/main/java/com/ruoyi/framework/mybatis/config/RuoyiMybatisAutoConfiguration.java) 在根包下扫描带 `@Mapper` 的接口。实体别名按 `**.model.entity` 扫描。
4. 代码生成器沿用上述分层，模块常量放在 `common.constants`。工作流生成目标的 Maven 目录为 `ruoyi-module-bpm`，Java 包使用 `workflow`。修改模板时核对 [生成器测试](../../../platform/ruoyi-backend/ruoyi-module-infra/src/test/java/com/ruoyi/infra/codegen/service/inner) 中的快照、主子表引用和动态编译结果。

在仓库根目录执行 `python3 delivery/ruoyi-deploy/scripts/check-architecture.py`，检查包声明、目录、Controller 命名、VO 分包和依赖边界。脚本只分析 Java 源文件声明与 import。反射、运行时扫描、间接依赖和已持久化的类型名需要另行核对。旧项目升级见 [包名迁移](../1.0.md#旧版迁移) 和 [类型映射](package-class-map.json)。
