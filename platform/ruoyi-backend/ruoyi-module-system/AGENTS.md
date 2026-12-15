# 系统模块工程规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-module-system`。
- Java 根包：`com.ruoyi.system`；普通 JAR，由 server 装配。
- 身份认证、用户、组织、权限、租户、字典及邮件/短信/站内通知等通用能力。

## 2. 模块导航

- [POM](pom.xml)
- [AdminAuthServiceImpl](src/main/java/com/ruoyi/system/auth/service/AdminAuthServiceImpl.java)
- [user](src/main/java/com/ruoyi/system/user)
- [permission](src/main/java/com/ruoyi/system/permission)
- [tenant](src/main/java/com/ruoyi/system/tenant)
- [notify](src/main/java/com/ruoyi/system/notify)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 按实际功能进入 auth/user/permission/tenant 等目录，追踪 Controller、Service、缓存及 Mapper。
3. 跨模块调用读取该功能 api；涉及登录、权限或租户时同时读 security、biz-tenant、biz-data-permission Starter 规范。
4. 核对前端 system API、核心 SQL、相关单测及供应商适配，区分本地逻辑与外部服务。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-module-system -am verify
```

已有 AdminAuthServiceImplTest、AdminAuthQrcodeServiceImplTest、TenantServiceImplTest 及用户/权限/通知等测试。外部供应商测试的跳过项如实记录；登录、租户等行为变更另做对应本地真实链路。

## 5. 本工程关键事实

- API 位于具体功能，如 user.api.AdminUserApi、dept.api.DeptApi、permission.api.PermissionApi；实现留在 service。
- system 通过 infra 的 API 使用基础设施；框架所需令牌、权限、租户、字典、操作日志回调遵循各 Starter 的 SPI。
- AdminAuthService、AdminUserDO 等为已有身份模型名称；Controller 命名调整不扩展为这些类型的改名。
- VO 放功能 model.vo；已有 AppTenantRespVO、AppDictDataRespVO 保留契约差异，AreaNodeRespVO 等共用类型不重复拆分。
- 短信、邮件与社交供应商适配归本模块所属功能；存在 SDK 与单测不代表供应商真实接入成功。

## 6. 开发规范与交付检查

### 编码与注释

- 按[后端注释规范](../AGENTS.md#代码注释规范)说明对外 API 的身份来源、允许范围及用户不存在或停用时的结果。核对 [UserConvert](src/main/java/com/ruoyi/system/user/convert/UserConvert.java) 的管理详情与精简投影，新增字段不能自动扩大可见范围。
- 身份、角色和租户从可信上下文及授权关系确定。认证失败和日志不得泄露凭据。通知发送核对接收人、模板参数、租户与失败处理。

### 数据访问与验证

- [AdminUserMapper](src/main/java/com/ruoyi/system/user/mapper/AdminUserMapper.java) 继承 `BaseMapperX`。自定义 SQL 遵循[Mapper 命名规则](../AGENTS.md#mybatis-plus-与自定义-mapper-命名)。[用户分页服务](src/main/java/com/ruoyi/system/user/service/AdminUserServiceImpl.java)在指定角色没有成员时直接返回空页，不能把空集合传给可选筛选后查出全部用户。
- 改动用户查询时，从 [testGetUserPage](src/test/java/com/ruoyi/system/user/service/AdminUserServiceImplTest.java) 核对部门及子部门筛选。另验未指定角色、指定角色无成员、有成员三种输入，比较列表、总数和[导出](src/main/java/com/ruoyi/system/user/controller/admin/AdminUserController.java)的数据范围及各自权限。
- 按[质量检查](../AGENTS.md#高频质量检查)复核受影响场景。改动授权或登录时检查允许、拒绝、跨租户、撤权及停用后的旧会话。接口变化同步前端、API 调用方和必要种子权限。

### 授权记录更新

[OAuth2ApproveMapper](src/main/java/com/ruoyi/system/oauth2/mapper/OAuth2ApproveMapper.java) 的单参数 `update` 是 Java 默认方法。它按用户、用户类型、客户端和授权范围构造条件，再委托双参数更新，没有为该方法另设 XML 语句。不能仅凭同名判定 SQL 冲突。[saveApprove](src/main/java/com/ruoyi/system/oauth2/service/OAuth2ApproveServiceImpl.java) 根据影响行数选择后续操作。改动时核对[新增和更新用例](src/test/java/com/ruoyi/system/oauth2/service/OAuth2ApproveServiceImplTest.java)，另验相邻授权范围不被误改。

### 异步通知

[短信服务](src/main/java/com/ruoyi/system/sms/service/SmsSendServiceImpl.java) 分别记录发送日志、渠道发送结果和接收回执。获得日志编号不能证明已送达。按[现有测试](src/test/java/com/ruoyi/system/sms/service/SmsSendServiceImplTest.java)核对模板关闭、发送失败和回执处理。涉及重试时验证重复消息和迟到回执不会导致重复发送或错误覆盖结果。
