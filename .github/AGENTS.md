# GitHub CI 工程规范

继承[仓库总规范](../AGENTS.md)。本目录目前只有[CI 工作流](workflows/ci.yml)，不包含发布或生产部署流程。

## 1. 工作流身份

- 触发条件为 main 分支 push 和 pull_request；仓库内容权限为只读。
- 后端矩阵使用 JDK 17/21，运行架构检查与完整 Maven verify。
- 管理端作业保留原有检查。新增客户端按[五端工程划分](../delivery/ruoyi-docs/architecture/CLIENTS.md)分别检出，各自使用 Node 24、工程内的 pnpm 版本和锁文件，依次构建、类型检查和格式检查。各端失败独立报告。
- [后端质量检查](../platform/ruoyi-backend/AGENTS.md#高频质量检查)和[前端交付检查](../apps/web/ruoyi-ui-admin/AGENTS.md#质量检查)还包含人工复核项。工作流没有 Sonar 扫描步骤，构建结果也不能证明 Javadoc、TSDoc 与业务语义一致。

## 2. AI 读取顺序

1. CI YAML、[后端规范](../platform/ruoyi-backend/AGENTS.md)、[前端规范](../apps/web/ruoyi-ui-admin/AGENTS.md)。
2. 实际 POM、package.json、锁文件与被调用脚本，确认路径、版本和工作目录。
3. 实际工作流日志及触发提交，区分本地问题、缓存/网络问题和远端环境差异。

## 3. 修改边界

- 管理端 run 默认在 `apps/web/ruoyi-ui-admin`，其他客户端在矩阵指定目录。uses 的文件路径相对于仓库根，稀疏检出的目录要覆盖对应清单和锁文件。
- 保留 frozen-lockfile 与现有质量检查；不要删矩阵、跳过失败、容忍错误或改变断言制造绿色结果。
- 缓存键与锁文件路径随实际依赖变化核对，不清空全局缓存或关闭 TLS 解决未知失败。
- CI 当前不编排真实 MySQL/Redis/供应商环境，也不部署服务；测试成功不等于生产可用或真实链路已验证。
- 权限、触发方式、第三方 Action 或 secrets 变更必须对应明确需求；不要在日志输出凭据或完整环境。

## 4. 验证与交付

从仓库根可复现后端检查：

```bash
python3 delivery/ruoyi-deploy/scripts/check-architecture.py
mvn -B -ntp -f platform/ruoyi-backend/pom.xml verify
```

管理端命令见[前端规范](../apps/web/ruoyi-ui-admin/AGENTS.md)，其他端见[独立构建](../delivery/ruoyi-docs/architecture/CLIENTS.md#独立构建)。修改 YAML 后核对语法、动作参数、矩阵及路径，运行受影响本地检查。App 资源构建和小程序资源检查不覆盖真机、签名、提审和发布。

提交/推送后只有实际查询对应提交的运行结果，才能宣称 CI 通过。文档修改不自动增加发布任务、标签、部署或权限；遵循根规范的中文提交与版本约定。
