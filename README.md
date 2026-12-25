# RuoYi Vue Base

基于 [ruoyi-vue-pro](https://github.com/YunaiV/ruoyi-vue-pro) 提取的企业通用技术底座，保留系统管理、基础设施与 Flowable 工作流。

后端使用 Spring Boot 3.5、Spring Security、MyBatis-Plus、Redis；管理前端使用 Vue 3、TypeScript、Element Plus。采用模块化单体，Java 根包和 Maven groupId 为 `com.ruoyi`。

[本地启动](#本地启动) · [五端工程划分](delivery/ruoyi-docs/architecture/CLIENTS.md) · [检查](#检查) · [部署与维护](#部署与维护)

## 项目结构与包说明

一个 Git 仓库，三个分组，九个工程。点击分组可折叠，点击工程名进入目录。

<details open>
<summary><strong>platform · 平台服务（2）</strong></summary>

| 工程 | 职责 | 入口 |
| --- | --- | --- |
| [ruoyi-backend](platform/ruoyi-backend/) | Java 后端，系统管理、基础设施和 Flowable 工作流 | [模块说明](delivery/ruoyi-docs/architecture/PACKAGES.md) · [构建](platform/ruoyi-backend/pom.xml) |
| [ruoyi-database](platform/ruoyi-database/) | MySQL 表结构、种子数据和版本迁移 | [初始化](platform/ruoyi-database/mysql/) · [升级](platform/ruoyi-database/AGENTS.md#升级已有数据库) |

</details>

<details open>
<summary><strong>apps · 客户端（5）</strong></summary>

| 分组 | 工程 | 使用场景 | 开发入口 |
| --- | --- | --- | --- |
| web | [ruoyi-ui-admin](apps/web/ruoyi-ui-admin/) | Web 管理端 · Vue 3、Element Plus | [本机 5173](http://127.0.0.1:5173) · [Docker 15173](http://localhost:15173) |
| web | [ruoyi-ui-portal](apps/web/ruoyi-ui-portal/) | Web 用户端 · 桌面浏览器 | [本机 5174](http://localhost:5174) |
| web | [ruoyi-ui-h5](apps/web/ruoyi-ui-h5/) | H5 · 手机浏览器和微信内置浏览器 | [本机 5175](http://localhost:5175) |
| mobile | [ruoyi-ui-app](apps/mobile/ruoyi-ui-app/) | App · Android 和 iOS | [uni-app 与 HBuilderX](apps/mobile/ruoyi-ui-app/AGENTS.md) |
| miniprogram | [ruoyi-ui-mp-weixin](apps/miniprogram/ruoyi-ui-mp-weixin/) | 微信小程序 · 原生小程序 | [微信开发者工具](apps/miniprogram/ruoyi-ui-mp-weixin/AGENTS.md) |

五端各自维护依赖、锁文件和构建入口。[独立构建](delivery/ruoyi-docs/architecture/CLIENTS.md#独立构建)列出启动命令和发布条件。除管理端外，其他四端仅提供基础运行信息页，尚未接入登录和业务接口。

</details>

<details open>
<summary><strong>delivery · 集成交付（2）</strong></summary>

| 工程 | 职责 | 入口 |
| --- | --- | --- |
| [ruoyi-deploy](delivery/ruoyi-deploy/) | 镜像构建、反向代理、初始化和维护 | [Dockerfile](delivery/ruoyi-deploy/docker/) · [Nginx](delivery/ruoyi-deploy/nginx/nginx.conf) · [脚本](delivery/ruoyi-deploy/scripts/AGENTS.md) |
| [ruoyi-docs](delivery/ruoyi-docs/) | 架构说明、部署和升级指南 | [部署](delivery/ruoyi-docs/DOCKER.md) · [版本与迁移](delivery/ruoyi-docs/1.0.md#旧版迁移) |

</details>

仓库根目录统一维护 [CI](.github/workflows/ci.yml)、[协作规范](AGENTS.md)、[首次初始化](compose.init.yaml)和[服务编排](compose.yaml)。所有 `docker compose` 命令都从根目录执行。

## 功能范围

- 系统管理：用户、角色、部门、岗位、菜单、字典、数据权限、多租户、OAuth2、第三方登录、操作和登录日志。
- 基础设施：代码生成、文件存储、配置管理、Quartz 定时任务、API 日志、WebSocket、可选 SSE、限流和幂等。
- 工作流：BPMN 与简易流程设计器、动态表单、审批、待办、已办、抄送、流程分类、用户组、表达式和监听器。
- 通知：站内信、邮件、短信接口。工作流默认使用站内信，首次运行无需配置短信服务。

不包含商城、支付、会员中心、CRM、ERP、WMS、MES、HRM、FMS、PMS、OA、IM、AI、IoT、业务报表，以及请假、学生等业务示例。保留生成器测试和基础组件的技术示例。

## 模块接入指南

| 模块 | 从这里开始 |
| --- | --- |
| [字典](platform/ruoyi-backend/ruoyi-module-system/docs/字典设计与接入.md) | 系统、业务和动态字典选型，租户展示、前端取值、后端校验与 Excel 导入导出 |
| [系统管理](platform/ruoyi-backend/ruoyi-module-system/docs/系统管理设计与接入.md) | 登录、套餐与角色授权、菜单层级、数据权限、账号额度、用户导入与岗位维护 |
| [基础设施](platform/ruoyi-backend/ruoyi-module-infra/docs/基础设施设计与接入.md) | 文件上传、任务调度、异常日志处理和代码生成 |
| [工作流](platform/ruoyi-backend/ruoyi-module-bpm/docs/工作流设计与接入.md) | 模型部署、审批策略、业务发起、任务分页、加签与减签、表单打印 |

各指南包含前后端时序图、调用示例和回归验收步骤。并发写入和跨模块联调见[模块优化验证](delivery/ruoyi-docs/1.0.md#模块优化验证)。已有环境先核对[字典升级步骤](delivery/ruoyi-docs/1.0.md#字典升级)。

## 本地启动

默认 Docker 部署包含 MySQL、Redis、Java 后端和 Web 管理端。日常开发用[本机 Vite 前端](http://127.0.0.1:5173)连接 Docker 后端，保留 [Docker 前端](http://localhost:15173) 查看已部署版本。首次部署用方式一，后续按[日常开发与更新步骤](delivery/ruoyi-docs/DOCKER.md#日常开发)操作。

### 方式一　Docker 运行管理端和后端服务

在仓库根目录执行。新电脑仅需支持 Linux 容器的 Docker、Compose 和 BuildKit。首次部署请确认没有同名项目或遗留数据卷。

```sh
# 仅首次执行，生成本机密码、初始化 SQL 并启用 app
docker compose -f compose.init.yaml run --rm --build init

# 首次启动四个服务
docker compose up -d --build --wait
docker compose ps
```

四个服务健康后，打开 [管理端](http://localhost:15173)。租户为 `RuoYi`，账号为 `admin`，初始密码见根目录 `.env` 中的 `ADMIN_PASSWORD`。已有环境请保留凭据和数据卷，直接按 [Docker 部署指南](delivery/ruoyi-docs/DOCKER.md) 更新。部署实测见 [1.0 验证记录](delivery/ruoyi-docs/1.0.md#验证记录)。

### 方式二　仅在需要宿主机调试 Java 时使用

需要 JDK 17 或 21、Maven、Node.js 24、pnpm 11.25、Docker Compose、Python 3 和 `htpasswd`。首次初始化请使用空数据库。已用方式一初始化的项目先执行 `docker compose stop frontend backend` 释放端口，跳过下方的初始化步骤。

```sh
python3 delivery/ruoyi-deploy/scripts/init-local.py
docker compose up -d --wait mysql redis
mvn -B -ntp -f platform/ruoyi-backend/pom.xml verify
python3 delivery/ruoyi-deploy/scripts/run-backend.py
```

另一个终端启动前端：

```sh
cd apps/web/ruoyi-ui-admin
pnpm install --frozen-lockfile
pnpm dev
```

打开[本机管理端](http://127.0.0.1:5173)，登录方式与第一种方式相同。

MySQL 使用本机端口 `13326`，Redis 使用 `16389`，后端使用 `48080`。Compose 仅绑定本机回环地址；使用独立数据卷，不复用其他项目数据库。`.env`、`.local/`、日志和构建产物均不提交。

本地配置关闭登录验证码以便开发；启用时需同时设置后端 `CAPTCHA_ENABLE=true` 和前端 `VITE_APP_CAPTCHA_ENABLE=true`。初始化脚本同时生成忽略跟踪的 `apps/web/ruoyi-ui-admin/.env.development.local`，使本地前后端验证码设置一致；不会覆盖已有前端本地配置。

`init-local.py` 只执行一次，拒绝覆盖已有凭据和初始化目录。数据库初始化脚本仅在新数据卷第一次启动时执行；修改脚本不会更新已有数据库。不要将初始化脚本用作生产升级脚本。

## 检查

```sh
python3 delivery/ruoyi-deploy/scripts/check-architecture.py
mvn -B -ntp -f platform/ruoyi-backend/pom.xml verify
cd apps/web/ruoyi-ui-admin
pnpm build
pnpm ts:check
pnpm lint
node --test tests/*.test.mjs
```

后端启动后，可运行 `python3 delivery/ruoyi-deploy/scripts/smoke-local.py` 验证真实登录与工作流审批；脚本仅访问本机，使用初始化管理员，并保留明确标注为 Validation 的测试表单、模型和流程记录。仅用于本地测试数据库。

前端构建会生成自动导入的类型声明，因此全新检出时应先 build，再执行类型检查。后端测试中的外部 FTP/SFTP/S3 集成测试沿用上游跳过策略；运行这些测试需另行配置真实服务，不能据此宣称外部存储链路已验证。

## 部署与维护

首版初始化脚本针对 MySQL 8 验证。其他数据库虽有上游框架支持，仍需独立适配和验证。

生产环境使用 `SPRING_PROFILES_ACTIVE=prod`，通过环境变量配置数据库、Redis、管理站点地址和监听地址；生产默认关闭接口文档和 Flowable 自动改表。首次部署须根据实际 Flowable 版本准备引擎表迁移，完成后使用受限应用数据库账号。前端 `dist/` 由 Web 服务托管，并代理 `/admin-api` 到后端；WebSocket 代理需支持升级连接。

文件默认存储在数据库，文件配置中的访问域名需随部署地址更新；可以通过文件配置切换到对象存储。短信、邮件和第三方登录保留通用接入能力，需要自行配置供应商凭据。

[1.0 版本说明](delivery/ruoyi-docs/1.0.md)汇总功能范围、升级步骤、验证记录和上游署名。开发与提交请参阅[仓库协作规范](AGENTS.md)。
