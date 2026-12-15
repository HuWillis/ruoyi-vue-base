# 数据权限 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-biz-data-permission`。
- Java 包：`com.ruoyi.framework.datapermission`。
- 提供 SQL 数据范围规则、上下文及部门数据权限扩展。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiDataPermissionAutoConfiguration](src/main/java/com/ruoyi/framework/datapermission/config/RuoyiDataPermissionAutoConfiguration.java)
- [RuoyiDeptDataPermissionAutoConfiguration](src/main/java/com/ruoyi/framework/datapermission/config/RuoyiDeptDataPermissionAutoConfiguration.java)
- [DataPermissionRuleFactoryImpl](src/main/java/com/ruoyi/framework/datapermission/core/rule/DataPermissionRuleFactoryImpl.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先读自动配置、规则工厂、上下文与 SQL 处理器，再读功能模块的规则使用点。
3. 核对关联查询、别名、子查询以及忽略注解的作用范围。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-biz-data-permission -am verify
```

已有 DeptDataPermissionRuleTest、DataPermissionRuleHandlerTest、上下文与注解拦截测试；真实数据库查询的权限结果仍须按实际改动验证。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 规则作用于数据范围；不能替代认证、接口权限或租户隔离。
- 部门权限通过相关框架契约协作，不直接依赖 system 的 Service 或 Mapper。

## 6. 开发规范与交付检查

- 修改 SQL 处理后核对查询结果和 SQL 结构，不以能解析或不报错代替权限正确。
- 忽略范围和嵌套调用必须恢复原上下文，异常路径也不得向线程池后续任务泄漏。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
