# App 工程规范

继承[仓库总规范](../../../AGENTS.md)，构建命令见[独立构建](../../../delivery/ruoyi-docs/architecture/CLIENTS.md#独立构建)。

- 本工程只面向 Android 与 iOS。先看 [main.ts](src/main.ts)、[页面注册](src/pages.json)、[应用配置](src/manifest.json) 和[首页](src/pages/index/index.vue)。不要在此增加 H5 或微信小程序的构建目标。
- 升级时按 [package.json](package.json) 核对 uni-app 编译器、Vue、Vite 的版本约束，避免照搬 Web 端依赖。公共导出沿用仓库中文 TSDoc 规范。
- 在本目录执行构建、类型和格式检查。核对 `dist/build/app/manifest.json` 版本与源配置一致，`app-service.js` 非空。开发模式使用 `pnpm dev` 编译资源，实际运行需匹配的 HBuilderX 和设备。
- 当前应用标识留空。正式发行需绑定自己的应用，检查版本名和版本号、权限、签名、冷启动及升级。签名证书和私钥保存在工程外，不写入代码或日志。
