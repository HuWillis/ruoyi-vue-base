# Java 包与依赖约定

采用模块化单体，按功能聚合代码。Maven 模块控制构建依赖，Java 包表达功能归属。

```text
com.ruoyi
├── common                         全项目通用类型、异常、枚举、工具
├── framework                      技术机制、自动配置和扩展契约
│   ├── web
│   ├── security
│   │   └── spi                    令牌、权限等框架回调契约
│   ├── mybatis
│   ├── redis
│   └── tenant/spi
├── system
│   ├── common                     本模块共享常量、配置
│   ├── user
│   │   ├── api                    提供给其他模块的用户契约
│   │   │   ├── dto
│   │   │   └── event
│   │   ├── controller
│   │   │   └── admin              按实际存在的端划分
│   │   ├── service                内部服务及 API 实现
│   │   ├── mapper
│   │   ├── model
│   │   │   ├── entity
│   │   │   └── vo
│   │   ├── convert
│   │   └── messaging
│   ├── dept/api
│   ├── permission/api
│   └── dict/controller
│       ├── admin
│       └── app
├── infra
│   └── file
│       ├── api
│       ├── controller/admin
│       ├── service
│       └── storage                文件功能拥有的存储适配实现
└── workflow
    ├── common
    ├── engine                     Flowable 集成
    ├── instance/api
    ├── definition
    ├── model
    └── task
```

示例展示已有目录；按功能需要设置包，不批量创建空目录。流程模型功能本身叫 `model`，其值对象直接放 `workflow.model.vo`，避免 `model.model`。

## 多端接口

- `功能.controller.admin`：管理端，自动添加 `/admin-api`。
- `功能.controller.app`：应用端，自动添加 `/app-api`。
- Controller 类名也标明端，例如 `controller.admin.AdminTenantController`、`controller.app.AppTenantController`，便于全局搜索和辨认。现有 Controller 保留原 Spring Bean 名称，接口地址保持不变。
- 如果浏览器与移动 App 使用相同的权限和契约，共用应用端接口。只有存在独立契约时才增加 `功能.controller.web`；当前没有独立 Web 端，也没有为它配置自动前缀。
- 不同端调用同一功能的服务。请求与响应类型统一放 `功能.model.vo`，不再按 admin/app/web 分包；端专用类型通过 `AppXxxRespVO` 等类名表达，契约不同的对象不强行共用。服务不依赖 Controller 包；内部服务数据类型按需放 `model.dto`，跨模块契约数据放 `api.dto`。
- VO、DTO 只有需要区分端时才加 `App`/`Admin` 前缀；共用类型不用加，例如文件上传和地区树两端共用 `FileUploadReqVO`、`AreaNodeRespVO`。Service、Mapper、Convert 按功能命名。已有 `AdminUser` 与 `AdminAuth` 表示管理员身份和认证模型、`AdminServer` 表示 Spring Boot Admin 产品，不属于本规则所指的接口端前缀。

此次保留既有 VO 类名和方法参数，未额外复制一套 DTO 或改变 JSON 字段。独立的业务规则仍在服务中；包迁移不等于将现有应用改造成 DDD。

## 依赖边界

`common` 不依赖 `framework` 或功能模块；已有通用工具仍可使用 Spring、Jackson、Hutool 等库，因此它并非仅依赖 JDK。`ServletUtils` 属于 Web 框架。

`framework` 可以依赖 `common`，不能依赖 system/infra/workflow 实现。原来放在 common.biz 的权限、令牌、字典、租户和日志回调，分别归属相关框架组件的 `spi`。各功能实现这些契约。SPI 是框架的扩展点，不替代功能自己的 API。

system/infra/workflow 之间通过 `功能.api` 交互，不直接引用其他模块的 Mapper、实体和 Service。API 实现放在所属功能的 `service`，API 契约不能引用实现层。模块内部可以调用其他功能的服务，暂不引入额外 Maven 子模块。

`模块.common` 只容纳确实被多个功能共享的代码。短信供应商、文件存储、社交登录和工作流引擎等具体适配仍归所属功能，不能因为使用第三方 SDK 就一律放入全局 framework。

`backend/ruoyi-common` 已与 `ruoyi-framework` 并列。system、infra、bpm 的 Maven artifactId 保留；bpm 的 Java 命名空间为 `com.ruoyi.workflow`，HTTP `/bpm` 和数据库 `bpm_*` 保持兼容。

新增独立业务模块（例如 `ruoyi-module-demo` / `com.ruoyi.demo`）时，需要在父 POM 添加模块、在 server POM 添加依赖，并向 `ruoyi.info.component-scan-packages` 追加 `com.ruoyi.demo`。也可通过环境变量 `RUOYI_INFO_COMPONENT_SCAN_PACKAGES` 提供包含默认四个包和新模块的完整列表。Mapper 已按根包和 `@Mapper` 扫描；实体别名按 `**.model.entity` 扫描。不要通过扫描整个 framework 来接入业务模块。

## 自动检查与代码生成

运行 `python3 scripts/check-architecture.py` 检查源文件与包路径、公共层依赖、跨模块 API 访问和 Service 对 Controller 的依赖。检查基于 Java 源文件声明与 import，不替代对反射、运行时配置和间接依赖的审查。上游保留的 `org.springframework.messaging.handler.invocation.InvocableHandlerMethod` 是兼容补丁，必须保持外部包名。

代码生成器输出相同的功能结构，包括 `controller.admin/app`、`model.vo`、`model.entity`、`mapper`、`service` 和模块 `common.constants`。生成工作流代码时，Maven 目录仍为 ruoyi-module-bpm，Java 包使用 workflow。生成器现有快照、主子表引用校验及动态 Java 编译测试覆盖这些约定。

旧安装升级见 [包名迁移](PACKAGE-MIGRATION.md)。
