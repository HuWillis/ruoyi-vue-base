# Docker 本地部署与更新

所有命令都在仓库根目录执行。Compose 项目名为 `ruoyi-vue-base`，四个服务仅供本机开发使用。后端启用 `local` 配置，允许 Flowable 初始化引擎表，默认关闭登录验证码。

## 新电脑首次部署

安装 Git 和支持 Linux 容器的 Docker，启动引擎。需要支持 `dockerfile_inline`、`--wait` 和 BuildKit 缓存挂载的 Compose 版本。首次构建会下载镜像、Alpine 软件包、Maven 和 npm 依赖。宿主机无需另装 Python、JDK、Maven、Node.js 或 pnpm。

```sh
git clone https://github.com/HuWillis/ruoyi-vue-base.git
cd ruoyi-vue-base
docker version
docker compose version
docker compose ls --all
docker volume ls --filter name=ruoyi-vue-base
```

已有检出目录时直接进入该目录。如果发现同名项目、数据卷、`.env` 或 `.local/mysql-init`，先确认是否已有安装。旧数据卷需要配套的原凭据，重新生成密码无法更新卷内已有的账号。

在全新环境执行以下命令。第一条只执行一次，成功后再执行后两条。

```sh
docker compose -f compose.init.yaml run --rm --build init
docker compose up -d --build --wait
docker compose ps
```

[初始化容器](../../compose.init.yaml) 运行 [初始化脚本](../ruoyi-deploy/scripts/init-local.py)，写入本机 `.env`、`.local/mysql-init/sql/` 和前端开发配置，完成后自动移除。重复初始化会被拒绝。`.env` 中的 `COMPOSE_PROFILES=app` 使 [主配置](../../compose.yaml) 自动启动前后端。

等待四个服务都显示 `healthy`。在 [管理端](http://localhost:15173) 用租户 `RuoYi` 和账号 `admin` 登录，初始密码在根目录 `.env` 的 `ADMIN_PASSWORD`。每台新电脑独立生成密码、数据库和缓存，Git 不会同步旧电脑的数据。

| 服务 | 宿主机端口 | 容器端口 | 用途 |
| --- | --- | --- | --- |
| frontend | 15173 | 80 | [Nginx](../ruoyi-deploy/nginx/nginx.conf) 提供 Vue 静态页面，转发 API、WebSocket 和 SSE |
| backend | 48080 | 48080 | Spring Boot 和 Flowable，[健康检查](http://127.0.0.1:48080/actuator/health) 应返回 `UP` |
| mysql | 13326 | 3306 | MySQL，使用 `ruoyi-vue-base_mysql-data` 持久化 |
| redis | 16389 | 6379 | Redis，使用 `ruoyi-vue-base_redis-data` 持久化 |

## 数据源密码加密

首次安装会在 `.env` 独立生成 `MYBATIS_PLUS_ENCRYPTOR_PASSWORD`。恢复数据或换机时，保留同一把密钥并单独安全备份。误换密钥会导致已保存的数据源密码无法解密。

仅当旧环境缺少此项，且 `infra_data_source_config` 中没有已有密文时，执行以下命令补齐配置。已有密文请从原环境恢复对应密钥。脚本发现已有配置会拒绝覆盖，且不会重建数据库或初始化 SQL。

```sh
docker compose -f compose.init.yaml run --rm --build init python delivery/ruoyi-deploy/scripts/init-local.py --add-datasource-key
docker compose up -d --no-deps --wait backend
```

## 日常开发

从旧目录升级时，根目录的 `.env`、`.local/` 和数据卷保持原位。若本机留有旧管理端的 `.env.development.local`，将其迁至 `apps/web/ruoyi-ui-admin/`，先核对目标文件以免覆盖。用新路径重新打开 Maven 工程 `platform/ruoyi-backend/pom.xml`，在各端新目录重新安装锁定的依赖。已有环境无需重新初始化。

首次部署完成后保留四个容器。前端在本机使用 Node.js 24 和 pnpm 11.25.0 启动 Vite，保存文件即可预览。以下命令从仓库根目录开始执行。

```sh
cd apps/web/ruoyi-ui-admin
pnpm install --frozen-lockfile
pnpm dev --port 5173 --strictPort
```

依赖已安装且锁文件未变时可跳过安装。打开 [开发登录页](http://127.0.0.1:5173/login)，Vite 将 `/admin-api` 请求转发给本机 `48080` 端口上的 Docker 后端。[已部署的前端](http://localhost:15173/login) 仍可访问，两者共用后端和数据。停止 Vite 只需在当前终端按 Ctrl+C。

后端也有改动时，保持 MySQL 和 Redis 运行，在仓库根目录单独更新后端。等待健康检查通过再联调。两个前端都会访问更新后的后端。

```sh
docker compose up -d --build --wait --no-deps backend
```

## 单租户与多租户

默认开启多租户，沿用现有部署。只有一个系统租户且无需选择或代访其他租户时，可以在仓库根目录的本机 `.env` 设置 `RUOYI_TENANT_ENABLE=false`。Compose 将同一个值传给后端和前端构建。切换前确认已经使用当前初始化结构，旧库先核对[升级步骤](../../platform/ruoyi-database/AGENTS.md#升级已有数据库)。

- 关闭时，启动必须确认数据库仅有一个未删除且有效的系统租户。另有停用租户、缺少系统租户或租户已过期都会阻止启动。请恢复多租户配置再核查数据，不要删除租户来绕过检查。
- 登录不再输入租户名，服务端使用启动时核实的身份，停用租户选择、代访、租户管理和套餐管理。运行期间沿用租户有效性缓存，定期刷新停用和到期状态。用户、角色、部门数据范围及工作流继续使用原归属。
- 单租户模式下保存角色权限只修改可分配的菜单，保留原有的租户管理、套餐和代访授权，切回多租户后恢复可用。SQL 和缓存仍区分平台基线、当前租户与历史隔离数据，切换模式无需合并或删除任何表。
- 在已有环境中切换模式需要同时重建前后端，执行 `docker compose up -d --build --wait --no-deps backend frontend`。前端开关在构建时生效，单独重启不会更新页面。重新登录并核对字典、角色、附件和审批。切回多租户时设置 `RUOYI_TENANT_ENABLE=true` 并再次重建。
- 本机 Vite 预览需在 `apps/web/ruoyi-ui-admin/.env.development.local` 同步设置 `VITE_APP_TENANT_ENABLE=false` 或 `true` 并重启开发服务器。单独启动后端时对应 Spring 配置为 `ruoyi.tenant.enable`。

## 已有环境更新

若已有库仍使用自增 `id`，先按[数据库升级步骤](../../platform/ruoyi-database/AGENTS.md#升级已有数据库)在副本演练，停写备份后执行增量，前后端一起重建。已执行两份租户增量的旧库只需执行[雪花主键迁移](../../platform/ruoyi-database/mysql/migrations/20261214-snowflake-primary-keys.sql)。全新安装跳过增量。

单实例默认使用节点 `(0, 0)`。多实例写入同一数据集时，在各自的 `.env` 设置不同的 `RUOYI_SNOWFLAKE_DATACENTER_ID` 和 `RUOYI_SNOWFLAKE_WORKER_ID` 组合，两项各取 0 到 31。不同实例也包括可能同时写入该库的开发服务。保持时钟同步，时钟回拨时先排查校时，避免重复使用同一节点和时间段。

前端按迭代更新。完成本机验证、推送 GitHub 并核对远端提交后，确认本机待构建的源码与该提交一致，再按下表更新前端。后端已用同一份代码联调通过时无需重复构建。仅修改文档时跳过部署。

其他电脑在仓库根目录执行 `git pull --ff-only` 同步代码，有冲突或分叉时先处理。需要更新整套环境时执行以下命令，确认四个服务都显示 `healthy`。

```sh
docker compose up -d --build --wait
docker compose ps
```

[后端镜像](../ruoyi-deploy/docker/backend.Dockerfile) 用 JDK 17 和 Maven 打包，跳过单元测试。[前端镜像](../ruoyi-deploy/docker/frontend.Dockerfile) 用 Node.js 24、pnpm 11.25.0 和锁文件构建。修改源码后需要重新构建，单纯重启只会运行已有镜像。Docker 会复用可用的构建缓存。

只更新一端且依赖服务已经正常运行时，可按需执行以下命令。

| 操作 | 命令 |
| --- | --- |
| 仅更新前端 | `docker compose up -d --build --wait --no-deps frontend` |
| 仅更新后端 | `docker compose up -d --build --wait --no-deps backend` |
| 停止全部服务并保留数据 | `docker compose stop` |
| 启动已有服务 | `docker compose up -d --wait` |
| 查看最近的后端日志 | `docker compose logs --tail 80 backend` |

更新会复用已有数据卷。MySQL 只在空卷首次启动时导入初始化 SQL。涉及表结构或种子数据的升级，应先备份，核对版本和 [增量脚本](../../platform/ruoyi-database/mysql/migrations) 后再按迁移说明操作。请勿用 `docker compose down -v` 更新项目，该命令会移除数据卷。

## 已有开发环境如何切换

- 以前用 `python3 delivery/ruoyi-deploy/scripts/init-local.py` 初始化的项目默认只启用数据库和缓存。先停止宿主机上的前后端，保留原 `.env`、原镜像版本和数据卷，在 `.env` 中设置 `COMPOSE_PROFILES=app`，再执行上面的更新命令。原 SQL 路径保持不变。
- 如果本机曾用 `COMPOSE_FILE` 指向旧的 `.local/compose.yaml`，先把旧配置中的 MySQL、Redis 镜像版本分别保留为 `.env` 的 `MYSQL_IMAGE` 和 `REDIS_IMAGE`，再移除这条旧的 `COMPOSE_FILE` 设置，启用 `app`。不要随意降级已有数据卷对应的数据库版本。
- 临时切回 IDE 开发时执行 `docker compose stop frontend backend`，再执行 `docker compose up -d --wait mysql redis`。按 [本机开发步骤](../../README.md) 运行前后端，跳过初始化。切回四容器时先释放前后端端口。

## 常见问题

- **只看到两个容器**　运行 `docker compose config --services`，检查根目录 `.env` 是否启用了 `app`，以及终端是否有同名变量覆盖配置。
- **启动超时**　先运行 `docker compose ps -a`，再用 `docker compose logs --tail 80 mysql backend` 定位首个失败的服务。首次建库和初始化工作流表可能耗时较长。请先排查端口、磁盘和依赖下载问题，保留已有数据。
- **登录失败**　确认使用当前机器对应的密码。修改 `.env` 不会自动重置已入库的管理员密码。请勿提交或公开 `.env`、`.local/`、完整的 Compose 展开配置或未脱敏的日志。
