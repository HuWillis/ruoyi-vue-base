# 从旧包布局升级

本迁移针对此前使用 `com.ruoyi.module.*`、`com.ruoyi.framework.common` 的 ruoyi-vue-base。新的根包见 [包约定](PACKAGES.md)，完整类型对应关系见 [类型映射](package-class-map.json)。

接口地址、权限标识、表名和账号保持不变；Java import 和反射类型名属于本次不兼容变更。下游自定义 Java 扩展需要重新编译，不能直接混用旧、新版本 JAR。

1. 停止所有旧后端实例，备份 MySQL 和 Redis。前端可保持运行。
2. 执行 `database/mysql/migrations/20261211-package-layout.sql`。它只替换文件配置 JSON 中已知的存储类型名，可重复执行，不重置表、不覆盖文件内容或账号。全新安装已使用新的种子模板，不需要此步骤。
3. 使用同一 Redis 连接环境运行 `python3 scripts/migrate-package-cache.py` 预览，再加 `--apply` 执行。脚本读取本地忽略跟踪的 `.env`，环境变量优先；不输出键名、数据或密码。它保留键、Hash 字段和过期时间，使用原值比较避免覆盖并发写入。仅支持单节点 Redis 的 JSON String/Hash 缓存。
4. 检查自定义流程监听器、表达式、已部署 BPMN 和流程变量。包名写在数据中的自定义扩展必须按类型映射迁移；Redis List/Set/ZSet/Stream 队列或非 JSON 序列化数据也需要单独处理。不能通过清空 Redis 或重建数据库代替迁移。
5. 使用 JDK 17 或 21 执行 `mvn -B -ntp -f backend/pom.xml clean verify`，防止 target 中旧包的 class 残留。运行包结构检查后启动新后端，再验证登录、文件存储、已有待办和新流程审批。

上线前必须针对自己的扩展和数据完成上述检查。回退时停止新实例，恢复匹配旧代码的数据库和 Redis 备份，再启动旧构建；不能只替换 JAR。
