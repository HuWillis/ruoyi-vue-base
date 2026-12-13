# 验证记录

各节按日期记录本地验证环境、执行结果和未覆盖的范围。日常安装和更新步骤见 [Docker 部署指南](DOCKER.md)。

## Docker 四容器部署（2026-12-13）

在 Windows、Rancher Desktop 1.25.0、Docker Engine 29.9.2 和 Compose 5.7.0 上验证。应用源码基线为 `main` 的 `d7f4524`。项目 `ruoyi-vue-base` 使用独立网络和两个持久化卷，宿主机四个映射端口均只监听 `127.0.0.1`。

| 检查 | 实际结果 |
| --- | --- |
| 首次部署 | 先用本机覆盖配置启动 MySQL 8.0.44、Redis 7.4.7、Spring Boot 和 Nginx。Maven 使用 JDK 17 打包成功，Node.js 24 和 pnpm 11.25.0 按锁文件安装并构建成功。浏览器显示管理端登录页 |
| 迁入仓库配置 | 移除本机 `COMPOSE_FILE` 设置，保留原镜像版本并启用 `COMPOSE_PROFILES=app`。在根目录执行 `docker compose up -d --build --wait` 后四个服务均为 `healthy`，MySQL 和 Redis 容器 ID 保持不变，原管理员密码仍有效 |
| 新电脑安装模拟 | 从 Git 暂存区导出无本地配置的副本。执行 `docker compose -f compose.init.yaml run --rm --build init` 成功，重复执行被拒绝。采用独立项目名、临时端口和空卷执行构建与启动，四个服务全部健康。MySQL 导入三份 SQL，Flowable 初始化后共 106 张表 |
| 分别更新前后端 | 在隔离副本中分别对 `frontend` 和 `backend` 执行 `docker compose up -d --build --wait --no-deps <服务名>`，两次均通过，数据服务容器未重建 |
| 真实 HTTP | 本机与隔离副本的健康端点均返回 `UP`。前端首页、登录路由和脚本资源可访问。通过 Nginx 验证租户查询、匿名访问拦截、管理员登录、权限菜单、工作流表单列表和退出登录 |
| 原有开发模式 | 在临时目录运行不带 `--docker` 的初始化脚本，保留已有前端开发配置和原 SQL 目录，Compose 默认只列出 MySQL、Redis。Linux 容器内验证了非 root 文件所有者、凭据访问限制和不同 UID 对挂载目录中 SQL 的读取权限 |

初始化镜像第一次下载 Alpine 软件包时连接失败，重试后成功。安装模拟复用了本机镜像和构建缓存，未在另一台物理机或其他宿主系统上实测。本轮跳过后端单元测试，未重跑完整工作流审批、前端类型检查和 lint，未部署到生产环境。

## 包结构调整复验（2026-12-11）

本节对应功能包迁移和最终 Controller 命名调整后的代码。最后确认的命名范围为 Controller 使用 Admin/App 前缀；Service、Mapper、DO 保留既有类名。VO 不按端分包，共用契约复用类型，字段不同的端专用 VO 保留独立类型。

| 命令 / 检查 | 实际结果 |
| --- | --- |
| `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home mvn -f backend/pom.xml -B -ntp clean test-compile` | 全工程生产和测试源码编译成功，清除旧包的构建产物 |
| 同一 JDK 执行 `mvn -f backend/pom.xml -B -ntp verify` | 23 个模块成功；179 份 Surefire 报告合计 1,806 项，0 失败、0 错误、21 项原有跳过，实际执行 1,785 项 |
| `python3 scripts/check-architecture.py` | 1,345 个 Java 文件通过目录、依赖、VO 扁平化和 Controller 端前缀检查 |
| `python3 scripts/migrate-package-cache.py --apply` 后再次预览 | 迁移 1 条既有缓存；重复预览无待迁移项；真实接口验证后 24 条 String 缓存仍无旧类型 |
| 最终可执行 JAR 检查 | 17 个项目运行库中无旧 `com.ruoyi.module`、`framework.common` 类；旧 DefaultController 不在产物中 |

测试新增或扩展覆盖：真实组件扫描下的两端 Controller 注册与 API 前缀；按两种端场景生成工作流命名空间的 Java 代码并动态编译；既有生成器快照、主子表引用和运行行为测试保持原断言。

先停止旧后端，备份本地 MySQL 和 Redis，再执行文件配置类型 SQL 迁移：更新 1 条文件配置，无重建表或重置凭据。迁移前审计：流程监听器、表达式、Flowable 资源和运行变量未检出旧 Java 根包。另用独立临时 Redis 键验证迁移预览、String/Hash/嵌套类型、TTL、永久键与幂等性，检查后删除这些临时键。

最终后端已重新启动，`/actuator/health` 返回 UP。真实 HTTP 检查通过：管理端与 App 地区树内容一致、App 字典、迁移前流程历史可读、两端 Controller 在 OpenAPI 注册、默认数据库文件存储上传/下载与测试文件清理。

`scripts/smoke-local.py` 通过运行时将 BASE 指向 `http://127.0.0.1:15173/admin-api` 执行，真实登录、错误凭据拒绝、权限菜单、租户请求头拦截、动态表单、流程部署/发起/审批/完成和两类站内信均通过。Validation 流程记录留在本地供查看。

本轮没有修改管理前端源码，未重复执行前端构建；验证了现有开发服务器代理的实际完整链路。JDK 21、外部供应商、完整多租户数据隔离与所有流程设计器交互仍不在本机此次验证范围内。下文保留首次导入时的检查记录。

## 环境

- macOS，OpenJDK 17.0.20.1，Maven 3.10。
- Node.js 24.24.0，pnpm 11.25.0。
- 独立 Docker Compose 项目 `ruoyi-vue-base`，MySQL 8.0.46、Redis 7.2.17。
- Redis 7.4 镜像拉取遇到网络错误，实际验证使用本机已有的官方 Redis 7.2.17 镜像；Compose 默认仍为 7.4，允许通过 `REDIS_IMAGE` 覆盖。

## 构建和自动化测试

| 命令 | 实际结果 |
| --- | --- |
| `JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home mvn -f backend/pom.xml -B -ntp clean verify` | 23 个 Maven 模块成功；Surefire 汇总 1,803 项测试，0 失败、0 错误、21 跳过，即实际执行 1,782 项 |
| `pnpm install --frozen-lockfile` | 成功；使用提交的锁文件 |
| `pnpm build` | 成功 |
| `pnpm ts:check` | 成功，无类型错误 |
| `pnpm lint` | ESLint、Stylelint、Prettier 全部成功 |
| `python3 -m py_compile scripts/*.py` | 三个脚本语法检查通过 |

前端命令在 `frontend/` 下执行，使用独立 Node 运行时。后端测试包括代码生成快照、权限/租户、Flowable 引擎与审批行为测试，以及本次新增的站内信通知、未配置微信客户端错误回归。21 项跳过沿用上游外部服务集成测试策略，没有为通过本次改造而新增跳过项。

首次导入的 `git diff --cached --check` 提示上游文件、代码生成模板及测试快照中的历史尾部空白；未将该检查报告为通过，也未为清除提示而改变快照契约。前端存在上游 Vite 关于未来原生配置加载模式的警告，当前构建和开发服务器可正常启动。

## 全新安装与真实链路

最终初始化脚本在本任务独立的空数据卷中重新运行：

```sh
python3 scripts/init-local.py
docker compose up -d --wait
python3 scripts/run-backend.py
python3 scripts/smoke-local.py
```

初始化创建 61 张基础/工作流扩展/Quartz 表、225 个菜单与225条角色菜单关联、4个工作流站内信模板。菜单无孤立父节点或失效授权。管理员密码为随机16字符，凭据文件权限为0600；重复执行初始化会明确拒绝覆盖。Flowable 引擎表由应用首次启动创建。

真实 HTTP 冒烟脚本使用实际 MySQL、Redis、Flowable 和管理员账号，检查：

1. 匿名请求返回401；错误密码返回认证失败码；正确密码能够登录。
2. 权限菜单包含工作流，用户类型字典存在；已登录会话伪造其他租户请求头被拒绝。
3. 创建动态表单与BPMN模型、部署流程、发起实例，实际查询到待办任务。
4. 审批后流程状态为通过，待办任务消失；任务分配和流程通过的两类站内信持久化成功。

同一冒烟链路通过前端开发服务器 `http://127.0.0.1:15173/admin-api` 再运行成功；首页HTML、`/doc.html` 与 `/v3/api-docs` 的实际HTTP响应检查通过。

脚本会留下名称为 `Validation - ...` 的测试记录供本机查看；初始化种子中不包含这些记录。脚本不输出密码或令牌。

## 静态复核

- Java根包、Maven坐标、自动配置注册、Mapper、生成器模板统一到 `com.ruoyi`；旧根包扫描无匹配。
- 保留菜单的组件文件与12个BPM路由名称匹配；7张BPM扩展表覆盖当前DO字段和租户列。
- 删除OA请假、商城发货与会员反射桥接等残留；未配置监控服务的菜单默认不导入。
- `.env`、开发覆盖配置、私有初始化SQL、日志、构建产物、依赖目录未进入Git跟踪；常见令牌/私钥强特征扫描无匹配。此检查不等同完整安全审计。
- 工程规范与需求范围分别进行只读审查，已复核修复项。

## 明确未验证的范围

- 本机仅验证JDK17；JDK21由仓库CI矩阵配置覆盖，不据此提前宣称已运行通过。
- 未逐项进行浏览器界面操作；未验证所有设计器交互、会签/退回组合与真实业务表单接入。
- 租户HTTP检查验证的是请求头伪造拦截；两个有效租户之间的实际数据隔离尚未进行完整端到端测试。
- 未连接实际短信、邮件、微信/OAuth供应商、FTP/SFTP/S3、外部消息队列或监控平台。
- 未验证生产部署、生产Flowable迁移、其他数据库、集群、容量或性能；生产配置需要部署方设置域名、TLS、凭据和迁移流程。
