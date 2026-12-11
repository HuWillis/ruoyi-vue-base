# 脚本工程规范

继承[仓库总规范](../AGENTS.md)。脚本覆盖本地环境和工程检查，不是生产部署系统。运行前先读具体脚本，确认目标及副作用。

## 1. 脚本导航与副作用

| 脚本 | 行为与边界 |
| --- | --- |
| [check-architecture.py](check-architecture.py) | 读取 Java 源码，检查包路径、依赖边界、VO 包及 Controller 命名；不改业务数据 |
| [init-local.py](init-local.py) | 生成本地凭据、渲染初始化 SQL 和必要前端覆盖配置；已有初始化则拒绝覆盖 |
| [run-backend.py](run-backend.py) | 读取本地环境并运行已有后端 JAR，不负责构建 |
| [smoke-local.py](smoke-local.py) | 调用本地 HTTP 验证工作流，创建并保留 Validation 表单、模型、部署和实例等记录 |
| [migrate-package-cache.py](migrate-package-cache.py) | 默认只读试运行；`--apply` 才修改匹配的 Redis JSON 类型信息 |

## 2. AI 读取顺序

1. 本文件、目标脚本的参数、环境读取和主流程。
2. [README](../README.md)、对应后端/数据库规范；迁移先读[迁移说明](../docs/architecture/PACKAGE-MIGRATION.md)。
3. 确认本地服务、端口和数据属于本项目，已有授权覆盖该操作；不得为了文档检查执行有数据副作用的脚本。

## 3. 使用与验证

仓库根目录执行只读架构检查：

```bash
python3 scripts/check-architecture.py
```

- `init-local.py` 需要 `htpasswd`，拒绝覆盖已有 `.env` 或 `.local/mysql-init`；不可通过删除这些路径强行重复初始化。
- `run-backend.py` 读取本地 `.env`，已有进程环境优先；运行前先构建与当前源码一致的 `backend/ruoyi-server/target/ruoyi-server.jar`，确认 JDK 与端口。
- `smoke-local.py` 当前调用本机 48080 的 admin API，使用本地环境信息；它会写数据，不能用于生产，也不能只因名称含 smoke 就当作只读探测。
- 缓存迁移默认试运行，应用前遵循停旧服务、备份、审查统计等迁移步骤；不能直接默认加 `--apply`。
- 仅语法核对可用 Python `compile` 读取脚本字符串而不执行；脚本行为修改仍需按分支验证退出码、输出和副作用，语法通过不代表执行成功。

## 4. 本工程关键事实

- 架构检查针对 Java 源码声明/import，不完整覆盖反射、配置、间接调用及运行时注册。
- 初始化只复制顶层 SQL 并渲染种子，既有数据库的增量迁移另行执行。
- 本地烟测覆盖部分工作流与通知链路；其中拒绝错误租户请求头不能代表两个有效租户的全量隔离测试。
- 缓存迁移只处理支持的 Redis 类型和匹配 JSON 元数据，基于旧值比较更新并保留 TTL；并非任意缓存格式或 Redis 集群迁移工具。
- 本地凭据与运行产物留在忽略目录；不得在调试输出中打印 `.env`、请求认证头、Redis 值或完整连接信息。

## 5. 开发规范与交付检查

- 保持已有环境变量语义与安全默认值，明确新参数是否只读、是否写数据以及失败退出行为。
- 外部命令失败保留原因，不吞异常或使用旧产物假装成功；网络错误不通过关闭证书校验处理。
- 数据脚本先验证目标，再操作；不要自动清库、删卷、清空 Redis 或停止不相关进程。
- 记录实际执行命令及脱敏结果，说明留下的验证记录；没有运行的数据分支明确标为未验证。
