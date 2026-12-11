# 系统模块工程规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../AGENTS.md)。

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
mvn -B -ntp -f backend/pom.xml -pl ruoyi-module-system -am verify
```

已有 AdminAuthServiceImplTest、AdminAuthQrcodeServiceImplTest、TenantServiceImplTest 及用户/权限/通知等测试。外部供应商测试的跳过项如实记录；登录、租户等行为变更另做对应本地真实链路。

## 5. 本工程关键事实

- API 位于具体功能，如 user.api.AdminUserApi、dept.api.DeptApi、permission.api.PermissionApi；实现留在 service。
- system 通过 infra 的 API 使用基础设施；框架所需令牌、权限、租户、字典、操作日志回调遵循各 Starter 的 SPI。
- AdminAuthService、AdminUserDO 等为已有身份模型名称；Controller 命名调整不扩展为这些类型的改名。
- VO 放功能 model.vo；已有 AppTenantRespVO、AppDictDataRespVO 保留契约差异，AreaNodeRespVO 等共用类型不重复拆分。
- 短信、邮件与社交供应商适配归本模块所属功能；存在 SDK 与单测不代表供应商真实接入成功。

## 6. 开发规范与交付检查

- 账号停用、令牌失效、权限与租户隔离按受影响契约验证，不能靠前端菜单或单次超管登录验收。
- 认证和日志变更检查错误路径及敏感信息脱敏；密码、验证码、令牌不得进入日志与样例。
- 通知发送核对模板参数、接收人和失败处理；跨模块事件不得绕开租户上下文。
- 接口变化同步前端、API 调用方和必要种子权限；仅改 Controller 时保持服务与 JSON 契约。
