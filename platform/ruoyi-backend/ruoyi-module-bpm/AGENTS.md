# 工作流模块工程规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../../AGENTS.md)。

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
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-module-bpm -am verify
```

已有 BpmModelDeployFlowableTest、BpmProcessLifecycleFlowableTest、BpmTaskServiceFlowableTest、BpmTaskSignFlowableTest 等引擎测试。delivery/ruoyi-deploy/scripts/smoke-local.py 可验证本地建模到审批通知链路，但会保留测试记录，须按脚本规范确认目标；不能代表所有流程场景。

## 5. 本工程关键事实

- Java workflow、Maven ruoyi-module-bpm、HTTP /bpm 与数据库 bpm_* 是不同维度；包调整不改既有 URL 或表名前缀。
- 跨模块通过 instance.api.BpmProcessInstanceApi、task.api.BpmProcessTaskApi；对 system 的依赖通过其功能 API。
- 工作流引擎集成位于 workflow.engine，不为统一命名搬进通用 framework。
- 流程模型功能的 VO 位于 workflow.model.vo，避免 model.model 嵌套；服务实现存在查询/更新等分工，先读源码，不假设单一实现类。
- Flowable 引擎表与模块业务表共同参与链路；本地自动建引擎表配置不能当作生产升级方案。

## 6. 开发规范与交付检查

### 编码与注释

- 按[后端注释规范](../AGENTS.md#代码注释规范)写清人工与自动操作的触发者、批次、事务传播和失败结果。遇到 `@DataPermission(enable = false)`，说明豁免原因并检查任务归属与租户校验，不能只凭任务编号放行。
- [任务更新服务](src/main/java/com/ruoyi/workflow/task/service/BpmTaskUpdateServiceImpl.java)区分人工审批与内部自动审批。修改时核对 `validateTask`、人工操作的 `validateRevisionId` 和引擎完成调用，避免用统一分支抹去批次校验或改变事务边界。

### 数据访问与验证

- [抄送 Mapper](src/main/java/com/ruoyi/workflow/instance/mapper/BpmProcessInstanceCopyMapper.java) 继承 `BaseMapperX`，遵循[Mapper 命名规则](../AGENTS.md#mybatis-plus-与自定义-mapper-命名)。抄送列表核对当前接收人和租户范围。流程引擎查询另查 Flowable API，不能假设通用 Mapper 的条件会自动生效。
- 从[任务更新单测](src/test/java/com/ruoyi/workflow/task/service/BpmTaskUpdateServiceImplTest.java)和[引擎测试](src/test/java/com/ruoyi/workflow/engine/BpmTaskServiceFlowableTest.java)选择相关用例。按[质量检查](../AGENTS.md#高频质量检查)验证非办理人拒绝、无退回批次、退回后人工提交旧批次、有效批次通过及重复提交。失败后检查任务状态、历史与通知是否符合契约。
- 流程变更按需求覆盖分支、会签/加签、退回/撤回或取消等受影响情形。
- 修改任务状态时，对照[任务事件监听器](src/main/java/com/ruoyi/workflow/engine/listener/BpmTaskEventListener.java)核查人工操作、自动处理、取消、定时器与完成事件的先后顺序。区分状态写入和后置通知，检查回滚、重复触发和通知失败后是否会重复推进流程。
- 持久化流程定义、监听器类名和缓存旧类型按迁移说明处理，不删除历史实例解决升级问题。
- 工作流不得退回占位响应；交付区分引擎测试、真实 HTTP 审批及前端交互证据。
