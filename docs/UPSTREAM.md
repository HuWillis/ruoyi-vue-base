# 上游来源与升级

## 固定基线

| 部分 | 上游 | 固定版本 |
| --- | --- | --- |
| 后端 | [YunaiV/ruoyi-vue-pro](https://github.com/YunaiV/ruoyi-vue-pro) | `v2026.11(jdk17/21)`，commit `2601c832abc997d86879f6901dcaaadd0aa65810` |
| 前端 | [yudaocode/yudao-ui-admin-vue3](https://github.com/yudaocode/yudao-ui-admin-vue3) | commit `09932226b1a2350dabbbad4b2e9ea52855a1d86d` |

后端保留原有 Java 17 字节码目标，可在 JDK 17/21 运行。使用完整版的指定版本提取模块，以保留测试支持；未直接采用删去测试组件的 mini 版本。

## 署名与版本

本仓库由 [HuWillis](https://github.com/HuWillis) 维护。源码中的 `@author` 标识当前仓库的维护者，`@since 1.0.0` 对应本仓库的首个版本。上游原作的归属见固定基线、[许可证](../LICENSE)及源文件中的版权声明。

导入源码及前端项目原有署名包括 HUIHUI、Hccake、Juergen Hoeller、Lesan、NaCl、Rossen Stoyanchev、Tsui、Wanwan、ZJQ、Zhougang、airhead、dhb52、gaibu、hexiaowu、hmb、igdianov、j-sentinel、jason、kehaiyou、kemengkai、kyle、mashu、niudehua、preschooler、ruoyi、scholar、shiwp、smallNorthLee、wangjingqi、wangjingyi、wanglhup、weir、xiaoymin、xingyu、xingyu4j、xrcoder、yangkai.shen、yunlong.li、yunlongn、zzf、星语、永不言败、老五、芋道源码、风里雾里、麻薯。

## 本仓库差异

1. 仅保留 dependencies、common、framework、server、system、infra、bpm；启用 BPM 的 Maven 依赖，common 与 framework 并列。
2. 包名 `cn.iocoder.yudao` → `com.ruoyi`，groupId `cn.iocoder.boot` → `com.ruoyi`，模块及配置前缀 `yudao` → `ruoyi`。同步自动配置注册、Mapper、代码生成模板、测试资源和序列化配置。
3. 删除业务前端页面/API/store/静态路由、商城装修组件、财务账套和 IM 入口、业务依赖及百度统计；首页不保留演示统计数据。
4. 删除 infra 业务 CRUD 示例、BPM OA 请假示例、系统模块中仅供商城使用的微信订单同步和依赖会员模块的反射桥接。通用第三方认证、二维码、订阅消息等接口仍保留。
5. 工作流使用现有站内信接口替代短信作为默认通知渠道，初始化四个工作流通知模板；新增受理人、发起人、失败传播回归测试。
6. 配置由环境变量注入敏感值；关闭 mock 身份认证，验证码随机范围不再使用固定测试码。初始化生成随机管理员、数据库、Redis 和 OAuth 凭据。
7. 使用最小管理种子数据，不导入上游历史用户、令牌、日志、外部服务凭据和业务数据。
8. Java 采用功能优先的包布局：`system.user.api/service/mapper/model` 等；BPM Java 包为 `workflow`。框架回调迁入组件 SPI，VO 包不再按端拆分；Controller 保留端子包并使用 Admin/App 类名前缀。既有 HTTP 路径、表名和 Spring Bean 名称保持兼容，Service、Mapper、DO 不做额外批量改名。详见 [包约定](architecture/PACKAGES.md) 和 [类型映射](architecture/package-class-map.json)。
9. 删除未启用业务模块的旧 DefaultController 占位响应及调试入口；同步代码生成器、运行扫描、初始化类型名，并提供已有文件配置与 Redis 缓存的迁移说明和工具。

## SQL 来源

`01-core.sql` 基于上述公开 MIT 上游 MySQL 表结构及 Quartz 表结构整理。

`02-bpm.sql` 根据公开的 BPM DO、类型处理器、Mapper、租户拦截器重新编写，未使用受限文档附件。七张扩展表覆盖当前实体字段，并包含运行时租户拦截器使用的 `tenant_id`。Flowable 的 `ACT_*` 引擎表由本地首次启动初始化；生产使用版本化迁移。

`03-seed.sql.in` 保留通用字典和匹配本项目页面的菜单，新增工作流菜单和通知模板，重建单个初始租户及管理员。带 `.in` 后缀的模板不能直接导入，先运行初始化脚本。

## 后续同步步骤

1. 在独立升级分支记录新的后端 tag/SHA 和前端 SHA，不直接把上游 master 合入 main。
2. 对比保留模块的源码和依赖变化，按本仓库包名映射移植；优先同步权限、租户、数据访问和框架修复。
3. 分别检查配置、数据库实体、SQL 迁移、菜单、前端 API 和代码生成模板，避免仅更新 Java 文件。
4. 对已有部署编写增量迁移，保留本地数据；不要重跑初始化 SQL。
5. 运行 Maven verify、前端构建/类型/静态检查及真实登录和工作流回归，再更新来源表和验证记录。

参考：[项目结构](https://doc.iocoder.cn/project-intro/)、[模块迁移](https://doc.iocoder.cn/migrate-module/)、[改包说明](https://doc.iocoder.cn/project-rename/)。
