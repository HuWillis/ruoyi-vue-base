# RuoYi Vue Base 仓库协作规范

适用于整个仓库。先读本文件，再读目标目录及其上级的 `AGENTS.md`；子级补充工程事实，不重复共同规则。当前开发基线为 **1.0.0**，Maven 开发版本为 `1.0.0-SNAPSHOT`。

## 沟通、范围与授权

- 默认简体中文，结论在前，表达简洁；代码、命令和日志保留原文。
- 用户最新明确决定优先于旧文档。历史对话、记忆和其他代理结论只作线索，必须通过当前源码、依赖或运行结果复核。
- 修改前核实仓库、分支、HEAD、远程和未提交内容，先读相关规范与调用链。审查默认只读，保留已有工作。
- 新功能开发先说明目标仓库、需求分支和基线提交。同一需求的修复与复核沿用原分支。新建分支前核实实际基线、远端差异与同名分支归属，遇到分叉不强制覆盖。仅审查或编写文档时不提前开发业务。
- 非简单改动先明确范围及“输入/条件 → 期望行为 → 验证方法”，覆盖关键失败与兼容场景；业务或接口仍有歧义时先查资料，再询问。
- 每处修改对应当前需求及必需调用方；不顺手重构、加依赖、批量改名或格式化。独立问题另行说明，引用修复不等于授权改变业务、接口或数据。
- 已授权的常规步骤直接完成，沿用已确认分支；不擅自 stash、reset、clean、覆盖他人工作或改写已推送历史。提交、推送、发布及真实数据操作遵守当前授权，不重复索取已有授权。
- 不输出或提交密码、令牌、私钥、完整凭证配置及真实业务数据。`.env`、`.local/`、开发环境覆盖配置、日志和构建产物保持忽略跟踪。

## 工程导航

仓库按 `platform/`（后端、数据库）、`apps/`（五端）和 `delivery/`（部署、文档）分组，根目录共用 Git、CI 和 Compose 配置。目录变更同步检查[工程导航](README.md#项目结构与包说明)、CI 工作目录、构建上下文和脚本路径。

本项目是保留系统管理、基础设施和 Flowable 工作流的模块化单体，只有 `ruoyi-server` 一个应用入口；Java 根包与 Maven groupId 为 `com.ruoyi`。保持现有 Spring Security、MyBatis-Plus、Redis、Flowable 技术栈，不因整理规范而替换技术栈或拆微服务。商城、支付、CRM、ERP 等领域实现不属于底座。

| 修改范围 | 先读的工程规范 |
| --- | --- |
| 后端共同规则、包结构、模块依赖、构建 | [后端总规范](platform/ruoyi-backend/AGENTS.md) |
| 依赖版本与 BOM | [依赖管理](platform/ruoyi-backend/ruoyi-dependencies/AGENTS.md) |
| 全项目通用类型、异常和工具 | [公共模块](platform/ruoyi-backend/ruoyi-common/AGENTS.md) |
| 技术机制、SPI、自动配置及 15 个 Starter | [框架总规范](platform/ruoyi-backend/ruoyi-framework/AGENTS.md)及其子工程导航 |
| 应用入口、装配与配置 | [启动工程](platform/ruoyi-backend/ruoyi-server/AGENTS.md) |
| 身份、组织、权限、租户和通知 | [系统模块](platform/ruoyi-backend/ruoyi-module-system/AGENTS.md) |
| 文件、配置、代码生成、任务和 API 日志 | [基础设施模块](platform/ruoyi-backend/ruoyi-module-infra/AGENTS.md) |
| 流程模型、实例、任务和引擎集成 | [工作流模块](platform/ruoyi-backend/ruoyi-module-bpm/AGENTS.md) |
| Web 管理端 | [管理端规范](apps/web/ruoyi-ui-admin/AGENTS.md) |
| Web 用户端、H5 | [Web 用户端规范](apps/web/ruoyi-ui-portal/AGENTS.md)、[H5 规范](apps/web/ruoyi-ui-h5/AGENTS.md) |
| App、微信小程序 | [App 规范](apps/mobile/ruoyi-ui-app/AGENTS.md)、[微信小程序规范](apps/miniprogram/ruoyi-ui-mp-weixin/AGENTS.md) |
| 初始化、种子与增量 SQL | [数据库规范](platform/ruoyi-database/AGENTS.md) |
| 本地初始化、运行、检查及迁移工具 | [脚本规范](delivery/ruoyi-deploy/scripts/AGENTS.md) |
| 架构、上游来源和验证记录 | [文档规范](delivery/ruoyi-docs/AGENTS.md) |
| GitHub Actions | [CI 规范](.github/AGENTS.md) |

启动与检查命令见 [README](README.md)，功能范围、旧版迁移、验证记录与上游来源见 [1.0 版本说明](delivery/ruoyi-docs/1.0.md)。修改 Starter 时继续读取对应目录的 `AGENTS.md`。

## 开发约定

- 前端遵循[五端工程划分](delivery/ruoyi-docs/architecture/CLIENTS.md)，先看目标端的规范和构建入口。各端独立维护依赖、配置和版本，不跨端引用源码。只有 Web 管理端随现有 Docker 环境部署。
- 新业务放在独立模块中。system 提供组织、身份和通知能力，infra 提供技术基础设施，bpm 通过模块 API 访问公共能力。
- Java 按功能组织，API 放在所属功能下，Controller 按 admin、app 等实际端划分。遵循[包结构约定](delivery/ruoyi-docs/architecture/PACKAGES.md)，修改后在仓库根目录运行 `python3 delivery/ruoyi-deploy/scripts/check-architecture.py`。
- 接口或数据结构变化时，同步核对 SQL、配置、前端、代码生成模板及调用方。

## 实体与表设计

- 新增或调整持久化结构时，一起阅读[后端实体设计](platform/ruoyi-backend/AGENTS.md#持久化实体设计)和[数据库表设计](platform/ruoyi-database/AGENTS.md#应用表设计)。按功能组织代码，常规增删改查沿用 Service、Mapper 和 DO。复杂业务规则按需单独建模。
- 应用数据默认归当前租户，主表、明细、关联、附件和业务日志都遵守同一归属。平台管理数据和平台下发的默认值分别评审，平台可管理不代表所有租户可读取。例外及理由见[租户归属](platform/ruoyi-database/AGENTS.md#租户归属)。
- 设计前明确事实来源、业务键的唯一范围和删除后能否复用。按真实请求、异步任务和数据迁移逐项验证，至少用两个租户覆盖正常操作、同名复用和跨租户拒绝。运行 `python3 delivery/ruoyi-deploy/scripts/check-architecture.py` 核对实体、隔离标记与 DDL，运行时验证另做。
- 规范用于新设计和本次需求涉及的变更。存量差异按实际影响单独评估，不据此批量更名、改基类、删列或迁移数据。保留既有接口、历史数据及引擎表的兼容性。

## 实现与验证

- 修复先定位根因，复用已有实现并完成必要上下游；不用假数据、占位实现、吞异常或无条件成功冒充完成，原型明确标注。
- API、字段、状态、权限和业务规则以当前契约为准，不从相似页面推测。权限和数据边界在服务端校验，前端隐藏入口不能代替鉴权。
- 新增或修改公开契约时同步中文说明，Java 使用 [Javadoc](platform/ruoyi-backend/AGENTS.md#代码注释规范)，TypeScript 使用 [TSDoc](apps/web/ruoyi-ui-admin/AGENTS.md#代码注释规范)。本期首次引入的公开类型和方法单独写一行 `@since 1.0.0`，以后按实际引入版本标注。修改、迁包或改名保留原版本，历史不明不猜填，保留上游许可证及署名。
- 对本次改动逐项检查代码、注释与兼容性。后端按[质量检查](platform/ruoyi-backend/AGENTS.md#高频质量检查)及模块风险复核，管理端按[交付检查](apps/web/ruoyi-ui-admin/AGENTS.md#质量检查)复核，其他端按各自规范独立验证。说明实际运行了哪些工具、人工核对了哪些行为，不把规范要求写成工具已自动执行。
- 先运行相关已有检查，缺少关键行为证据才补测试。断言来自需求或契约；Mock 仅隔离必要边界，不替换被测核心逻辑，不删测试或弱化断言制造通过。
- 仅文档修改核对相对链接、目录、命令、事实和 `git diff --check`；代码修改按对应工程规范运行检查。最终证据必须来自本次最终代码，不复用旧构建结论。
- 分开报告静态检查、编译、单测、真实依赖、HTTP、浏览器及发布结果；跳过项与未验证项明确说明。历史验证记录不代表当前全部功能已经验收。
- 功能交付按代码和注释复核、旧行为对照、受影响链路复测、结果说明的顺序进行。列出通过项、问题复现步骤和未验证项。新路径成功不能代替旧调用方在正常、边界和失败条件下的回归证据。
- 只操作本项目明确对应的进程、容器、端口和数据卷，不通过重建数据、清空缓存或停掉其他项目来修复问题。网络问题不通过关闭 TLS 校验或伪造依赖解决。
- 日常开发按[前后端联调约定](delivery/ruoyi-docs/DOCKER.md#日常开发)执行。管理端用本机 Vite 预览，后端始终用 Docker，后端改动需要联调时只重建 `backend`。管理端改动经授权推送到 GitHub 并核对远端提交后，再更新 `frontend` 容器。仅修改文档或其他客户端时无需重建该容器。
- 完成前自查完整 diff：范围内改动和必要调用方已同步，相关文档已更新，适用检查通过或阻塞已明确，提交及推送状态与实际一致。

## 中文提交与版本

- 标题为 `type(版本号): 中文摘要`，当前使用 `1.0.0`，例如 `docs(1.0.0): 补齐分层工程协作规范`。
- `feat` 为功能、`fix` 为修复、`refactor` 为不改变外部行为的重构、`docs` 为文档、`test` 为测试、`chore` 为构建维护；摘要描述最终实际变更，必要正文用中文记录验证及限制。
- 提交版本字段不代表已发布正式版本；文档提交不自动修改应用版本、创建标签或发布 Release。正式定版再按兼容性选择主、次、补丁版本，并同步核对父 POM、BOM、前端 package.json 和应用信息。
- 提交前核对当前需求版本、近期同类提交、分支、完整 diff 和暂存内容，运行 `git diff --check` 与 `git diff --cached --check`。只提交已授权内容，详细验证过程放在独立记录中。
- 仅在明确要求修改历史提交说明时，核对修改前后的 Git 树和父提交一致。若授权同时覆盖已推送历史的重写，核实远端旧提交并使用指定预期提交的 `--force-with-lease`，远端变化时停止覆盖。
- 获准推送后核对远端分支与本地提交一致；未核实不声称推送成功、CI 通过或服务部署完成。中文提交要求适用于新提交，不改写既有历史。
