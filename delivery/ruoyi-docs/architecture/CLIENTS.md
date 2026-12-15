# 五端工程划分

同一个仓库维护五个独立客户端。选用某一端时，只需要检出该端的工程文件和所需的接口说明。每端管理自己的入口、依赖、配置、测试和版本。Android 和 iOS 归 App 工程，分别签名、验收和发布。

已有 Web 管理端保留原有业务能力。其他四端目前只展示本机运行信息，用于核对工程入口和构建结果，均未接入登录、用户业务或后台 API。

## 工程归属

| 分组 | 工程 | 目录 | 负责范围 |
| --- | --- | --- | --- |
| 平台服务 | Java 后端 | `platform/ruoyi-backend/` | 维护接口契约、鉴权和租户隔离 |
| 平台服务 | 数据库 | `platform/ruoyi-database/` | 表结构、种子模板和增量迁移随服务端升级 |
| 客户端 | Web 管理端 | `apps/web/ruoyi-ui-admin/` | 管理人员使用的系统管理、基础设施、工作流 |
| 客户端 | Web 用户端 | `apps/web/ruoyi-ui-portal/` | 面向用户的桌面浏览器页面、路由和交互 |
| 客户端 | H5 | `apps/web/ruoyi-ui-h5/` | 手机浏览器、微信内置浏览器中的移动网页 |
| 客户端 | App | `apps/mobile/ruoyi-ui-app/` | Android 和 iOS 应用，设备能力与安装包 |
| 客户端 | 微信小程序 | `apps/miniprogram/ruoyi-ui-mp-weixin/` | 微信小程序页面、平台配置和审核版本 |
| 集成交付 | 部署 | `delivery/ruoyi-deploy/` | 镜像构建、Nginx、初始化和检查工具 |
| 集成交付 | 文档 | `delivery/ruoyi-docs/` | 架构、联调和升级说明 |

## 独立构建

使用 Node.js 24 和 pnpm 11.25.0。进入目标工程目录后执行下列命令，不必在仓库根目录安装前端依赖。下面以 H5 为例，切换工程时只替换第一行的目录。

```sh
cd apps/web/ruoyi-ui-h5
pnpm install --frozen-lockfile
pnpm build
pnpm ts:check
pnpm lint
```

| 工程 | 开发与预览 | 构建结果与验收 |
| --- | --- | --- |
| [Web 管理端](../../../apps/web/ruoyi-ui-admin/AGENTS.md) | `pnpm dev`，默认端口 5173 | `dist/`，按[联调约定](../DOCKER.md#日常开发)连接 Docker 后端 |
| [Web 用户端](../../../apps/web/ruoyi-ui-portal/AGENTS.md) | `pnpm dev` 使用 5174，`pnpm preview` 使用 4174 | `dist/`，独立托管在站点根路径 |
| [H5](../../../apps/web/ruoyi-ui-h5/AGENTS.md) | `pnpm dev` 使用 5175，`pnpm preview` 使用 4175 | `dist/`，由移动站点托管。核对窄屏、旋转和安全区 |
| [App](../../../apps/mobile/ruoyi-ui-app/AGENTS.md) | `pnpm dev` 持续编译到 `dist/dev/app/`，用 HBuilderX 运行 | `dist/build/app/` 为 [uni-app 编译资源](https://uniapp.dcloud.net.cn/quickstart-cli.html)。生成 APK 或 IPA 还需配置应用标识、平台签名、打包和设备验收 |
| [微信小程序](../../../apps/miniprogram/ruoyi-ui-mp-weixin/AGENTS.md) | 构建后用微信开发者工具导入 `apps/miniprogram/ruoyi-ui-mp-weixin/`，修改源码后重新构建 | `dist/` 为编译后的脚本及原生资源。开发者工具负责平台编译、预览与上传，正式发布需对应 AppID 和授权 |

四个新增工程使用各自的锁文件，`pnpm lint` 运行 Prettier 格式检查。管理端保留 ESLint、Stylelint 和 Prettier。[CI](../../../.github/workflows/ci.yml) 对新增客户端按目录分别检出，执行独立检查，不签名、不上传、不部署。

## 复用边界

- 客户端之间不直接引用源码、依赖目录、环境文件或构建产物。某端的安装、构建、测试不要求先构建其他端。
- 共用后端的接口定义、错误码、编号精度约定和设计规范。确有跨端复用需求时再提取可独立版本化的库，各端自行选择兼容版本。
- 页面、导航、登录回调、凭据存储和设备权限由各端处理。Web 管理端已有的管理员会话不向用户端传递。服务端根据实际接口和身份校验权限与租户边界。
- 浏览器或设备类型不决定接口权限。接入前核实 Controller、请求和响应类型及鉴权配置，不根据管理端路径推导用户接口。长编号保留后端返回的十进制字符串。

## 变更与发布

1. 只改一个客户端时，在该目录安装依赖并执行检查。其他客户端不需要同步发布。例如 H5 修复浏览器兼容问题，只更新 H5 站点即可。
2. 后端接口发生变化时，列出实际调用方并验证旧客户端。先提供向后兼容的服务，再分端升级。已安装的 App 和审核中的小程序可能滞后于 Web 版本。
3. 发布记录按端保存版本、源提交、构建产物、兼容的后端版本和恢复方式。Web 站点保留上一版静态资源。App 和小程序分别走各自的签名、审核或渠道流程。
4. 现有 [Docker 部署](../DOCKER.md)保留 MySQL、Redis、后端和 Web 管理端。新增客户端单独交付，不随管理端镜像自动部署。

当前按目录划分，保留 Git 历史。需要独立的仓库访问权限或单独移交工程时，再评估分仓。
