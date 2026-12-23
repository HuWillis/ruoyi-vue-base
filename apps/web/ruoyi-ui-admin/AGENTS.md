# 管理前端工程规范

继承[仓库总规范](../../../AGENTS.md)。本目录只负责 Web 管理端。其他四端的入口见[五端工程划分](../../../delivery/ruoyi-docs/architecture/CLIENTS.md)。生成器中的前端模板不代表已部署的客户端。

## 1. 工程身份

- `@ruoyi/ui-admin`，Vue 3、TypeScript、Element Plus、Vite 和 Pinia。
- 工具版本以 [package.json](package.json) 的 engines/packageManager 及 [pnpm 锁文件](pnpm-lock.yaml)为准；当前固定 pnpm 11.25.0，CI 使用 Node 24。
- 管理 system、infra、bpm 功能；浏览器访问不意味着后端另有 `controller.web`。

## 2. 工程导航

| 范围 | 入口 |
| --- | --- |
| 请求、错误、取消与响应处理 | [Axios 封装](src/config/axios)、[配置](src/config/axios/config.ts) |
| 登录凭据与当前用户 | [auth 工具](src/utils/auth.ts)、[用户状态](src/store/modules/user.ts) |
| 权限与路由 | [权限状态](src/store/modules/permission.ts)、[权限工具](src/utils/permission.ts)、[路由](src/router) |
| 系统管理 | [API](src/api/system)、[页面](src/views/system) |
| 基础设施 | [API](src/api/infra)、[页面](src/views/infra) |
| 工作流 | [API](src/api/bpm)、[页面](src/views/bpm) |
| 构建与类型 | [build](build)、[types](types)、[package.json](package.json) |

## 3. AI 读取顺序

1. 本文件、目标页面及复用组件、对应 API 类型和请求封装。
2. 路由、菜单/权限状态及后端 Controller、VO、错误码；跨端字段不凭相似页面推断。
3. 对应业务模块规范，必要时读取生成模板；模板调整与当前前端修改是不同范围。

## 4. 构建与检查

在 `apps/web/ruoyi-ui-admin` 目录执行：

```bash
pnpm install --frozen-lockfile
pnpm build
pnpm ts:check
pnpm lint
```

依赖已安装且锁文件未变时不必重复安装。新检出先 build 生成自动导入声明，再做类型检查。`pnpm lint` 为检查组合；带 fix/write 的脚本会修改文件，不能为局部需求运行全量修复并混入提交。实际开发服务使用 `pnpm dev`，地址以输出及本地配置为准。

## 5. 本工程关键事实

- API 按 system/infra/bpm 组织，URL 和 JSON 契约来自后端；Java Controller 改名不要求同步修改 URL。
- 复用现有请求、刷新令牌、错误提示和取消机制，不在页面复制第二套请求客户端。
- 权限控制用于交互和展示，后端仍负责鉴权及租户隔离；隐藏按钮不能作为接口安全证据。
- 流程设计、动态表单与任务操作存在独立状态和数据契约，不能只验证列表能渲染就宣称审批链路完成。
- 使用现有 pnpm 锁文件及格式工具，不混用包管理器、顺手升级依赖或复制其他项目的检查命令。

## 6. 开发规范与交付检查

### 代码规范

- 应用主键及关联编号使用 `EntityId`。历史小编号可为数字，雪花 ID 使用十进制字符串。表单、树节点、批量数组和 URL 传参保留原值，路由解析用 `parseId`，比较用 `compareId`。禁止对长编号使用 `Number`、`parseInt` 或数值相减。

- 按[编辑器配置](.editorconfig)与 [Prettier 配置](prettier.config.js)使用 2 空格、单引号和无行尾分号的风格，按 100 列目标换行。遵循 [ESLint](eslint.config.mjs) 和 [Stylelint](stylelint.config.js)，只格式化本次修改范围。
- 按功能维护 API、页面和场景组件。API 层处理协议，页面协调查询和提交，组件通过 props、emits 表达输入和事件。权限状态与筛选条件、表单草稿分开，避免组件维护第二套全局身份。
- 固定请求与响应用具名类型，明确可选、可空、枚举和时间单位。外部不确定的数据先收窄或校验，不能用 `any`、双重断言或非空断言掩盖契约不符。保留已有运行时校验。
- 复用 [Axios 拦截器](src/config/axios/service.ts) 中的认证、租户、刷新和错误处理。页面不私自拼接令牌或转储凭据。下载要区分正常二进制内容和错误响应。
- 菜单、路由和按钮依据服务端授权展示。缺少权限或加载失败不得回退为放行。新增入口对应可用页面和真实接口，切换账号或租户后核对旧状态是否残留。
- 从同功能现有页面选取交互与样式参照，沿用 Vue 3、Element Plus 和项目的工具类样式。修改共享组件、响应字段或持久化偏好时，检索实际引用页面，检查默认值与旧缓存兼容，只同步受影响入口。

### 代码注释规范

- 导出的类型、函数和公共方法写中文 TSDoc，说明用途、前提与可观察结果。本期首次引入时单独写一行 `@since 1.0.0`，历史版本遵循根规范。
- 参数和类型参数分别用 `@param name - 说明`、`@typeParam T - 说明`。有返回值时用 `@returns` 说明实际值、空结果及 Promise 成功语义，必要时用 `@throws` 说明异常并写明异步拒绝条件。无对应项不写空标签。
- 接口字段、公共 props、事件载荷和关键状态注明含义、单位、默认值与空值差异。解释请求取消、并发刷新、重复提交和权限变化时为何这样处理，避免照抄类型。行为变更时核对调用方与[接口文档](../../../delivery/ruoyi-docs/AGENTS.md#接口文档)。

### 质量检查

| 触发条件 | 验证结果 |
| --- | --- |
| 首次加载、查询为空、请求失败或无权限 | 展示对应状态，失败有可用的恢复入口，不把失败转换为成功空列表。 |
| 快速切换筛选或分页、退出页面 | 旧响应不覆盖新查询，取消请求不产生误报，加载状态能结束。 |
| 表单校验失败、连续点击或保存失败 | 不重复写入，不误报成功，按契约保留可重试的输入，成功后列表与详情一致。 |
| 登录过期、切换账号或撤权 | 核对路由刷新、菜单与操作入口，直接发起受限请求也由后端拒绝。 |
| 上传、登记、取消或重试 | 对照 [useUpload](src/components/UploadFile/src/useUpload.ts) 和[文件 API](src/api/infra/file/index.ts)区分后端上传和预签名直传。直传需等待对象上传和服务端登记均成功后才向表单返回地址，登记失败须传递给调用方。分别验证上传失败、登记失败和成功提示的时机。 |

按改动选择场景。`pnpm build`、`pnpm ts:check`、`pnpm lint` 分别验证打包、类型和静态规则。另行核对中文注释、浏览器交互与真实 HTTP 结果，模拟请求的覆盖范围单独报告。提交排除构建产物、日志和本地覆盖配置。
