# 工作流模块工程规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-module-bpm`。
- Java 根包：`com.ruoyi.workflow`；Maven artifactId 保留 bpm，普通 JAR 由 server 装配。
- Flowable 模型、定义、表单、实例、任务、候选人、监听器与流程通知，属于当前底座必需能力。

## 2. 模块导航

- [POM](pom.xml)
- [BpmFlowableConfiguration](src/main/java/com/ruoyi/workflow/engine/config/BpmFlowableConfiguration.java)
- [instance](src/main/java/com/ruoyi/workflow/instance)
- [task](src/main/java/com/ruoyi/workflow/task)
- [model](src/main/java/com/ruoyi/workflow/model)
- [BpmMessageServiceImpl](src/main/java/com/ruoyi/workflow/message/service/BpmMessageServiceImpl.java)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先确定模型/部署/发起/审批/查询的具体链路，读取对应 Controller 与 Service。
3. 读取 engine 的配置、行为、候选人、监听器及 Flowable 测试，核对实例与任务操作的事务。
4. 检查 system API、前端 bpm 页面和请求、SQL 与现有流程定义兼容性。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f backend/pom.xml -pl ruoyi-module-bpm -am verify
```

已有 BpmModelDeployFlowableTest、BpmProcessLifecycleFlowableTest、BpmTaskServiceFlowableTest、BpmTaskSignFlowableTest 等引擎测试。scripts/smoke-local.py 可验证本地建模到审批通知链路，但会保留测试记录，须按脚本规范确认目标；不能代表所有流程场景。

## 5. 本工程关键事实

- Java workflow、Maven ruoyi-module-bpm、HTTP /bpm 与数据库 bpm_* 是不同维度；包调整不改既有 URL 或表名前缀。
- 跨模块通过 instance.api.BpmProcessInstanceApi、task.api.BpmProcessTaskApi；对 system 的依赖通过其功能 API。
- 工作流引擎集成位于 workflow.engine，不为统一命名搬进通用 framework。
- 流程模型功能的 VO 位于 workflow.model.vo，避免 model.model 嵌套；服务实现存在查询/更新等分工，先读源码，不假设单一实现类。
- Flowable 引擎表与模块业务表共同参与链路；本地自动建引擎表配置不能当作生产升级方案。

## 6. 开发规范与交付检查

- 涉及任务操作核对操作者、候选人、租户、状态与重复提交；不能只凭 taskId 允许变更。
- 流程变更按需求覆盖分支、会签/加签、退回/撤回或取消等受影响情形，核对历史查询与通知。
- 持久化流程定义、监听器类名和缓存旧类型按迁移说明处理，不删除历史实例解决升级问题。
- 工作流不得退回占位响应；交付区分引擎测试、真实 HTTP 审批及前端交互证据。
