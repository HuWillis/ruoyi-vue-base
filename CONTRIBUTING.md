# 开发约定

代理协作、修改范围、验证及中文提交规则见 [仓库协作规范](AGENTS.md)。

- 修改前核实分支和未提交改动。保留他人工作，生产数据操作和部署需在明确授权范围内。
- 新业务从独立 module 开始，不能重新把商城、ERP 等领域实现放回 system、infra、framework。
- system 提供组织、身份和通知能力；infra 提供技术基础设施；bpm 通过模块 API 访问公共能力。
- Java 按功能组织，API 位于所属功能，Controller 按 admin/app 等实际端划分；遵循 [包结构约定](docs/architecture/PACKAGES.md)。提交前运行 `python3 scripts/check-architecture.py`。
- API、数据库字段和业务规则以当前源码及契约为准。涉及结构变更时同时维护 SQL、配置、前端、模板和调用方。
- 修复先定位根因，优先运行已有测试；新测试验证可观察行为，避免把核心逻辑全部 mock 掉。
- 不提交密码、令牌、外部服务凭据、日志、运行数据库或构建产物。
- 提交前运行 README 中的相关检查。记录真实命令、失败原因和未验证项，不将静态检查当成真实链路验证。
