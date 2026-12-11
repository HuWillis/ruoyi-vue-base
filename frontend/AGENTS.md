# 管理前端工程规范

继承[仓库总规范](../AGENTS.md)。本仓库目前只有这一个 Vue 管理前端工程；生成器中的其他前端模板不代表已部署多个客户端。

## 1. 工程身份

- `ruoyi-vue-base-ui`，Vue 3、TypeScript、Element Plus、Vite 和 Pinia。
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

在 `frontend` 目录执行：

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

- 沿用现有 ESLint/Prettier/Stylelint，公开接口与关键状态说明中文契约；仅格式化本次范围。
- 区分加载、空数据、错误、无权限和操作成功；不吞掉请求失败并返回空列表或成功提示。
- 表单验证、禁用/重复提交、分页筛选、路由刷新和错误恢复按变更覆盖；敏感配置不进入前端构建产物。
- build、类型检查、lint 与真实浏览器/HTTP 验证分别报告；关键交互用当前后端契约验证，未连接服务的部分明确说明。
- 涉及文档或运行配置时同步对应导航，提交不包含 dist、node_modules、日志或本地环境覆盖文件。
