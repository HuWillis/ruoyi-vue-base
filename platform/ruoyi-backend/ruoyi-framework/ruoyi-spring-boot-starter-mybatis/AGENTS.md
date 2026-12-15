# 数据访问 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-mybatis`。
- Java 包：`com.ruoyi.framework.mybatis / datasource / translate`。
- 提供数据源、MyBatis-Plus 扩展、查询包装器和字段翻译集成。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiDataSourceAutoConfiguration](src/main/java/com/ruoyi/framework/datasource/config/RuoyiDataSourceAutoConfiguration.java)
- [RuoyiMybatisAutoConfiguration](src/main/java/com/ruoyi/framework/mybatis/config/RuoyiMybatisAutoConfiguration.java)
- [RuoyiTranslateAutoConfiguration](src/main/java/com/ruoyi/framework/translate/config/RuoyiTranslateAutoConfiguration.java)
- [BaseMapperX](src/main/java/com/ruoyi/framework/mybatis/core/mapper/BaseMapperX.java)
- [BaseDO](src/main/java/com/ruoyi/framework/mybatis/core/dataobject/BaseDO.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先读自动配置、插件与 Mapper/Wrapper 扩展，再看具体 Mapper、SQL 和实体。
3. 涉及 SQL 改写时同时读取数据权限与租户插件，核对实际插件顺序和数据库方言。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-mybatis -am verify
```

已有 BaseMapperXTest、QueryWrapperXTest、ForUpdateInnerInterceptorTest、RuoyiMybatisAutoConfigurationTest 等；事务锁和实际数据库兼容改动需要相应真实数据库证据。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- Mapper 扫描与根包、@Mapper 标记相关；功能 DO 位于 model.entity，不把实体移入 framework。
- POM 包含多种 JDBC 驱动及动态数据源支持，驱动存在不代表各数据库均有真实回归。

## 6. 开发规范与交付检查

- 分页、排序、锁、乐观更新与条件更新核对实际 SQL 和影响行数；SQL 使用参数绑定。
- 按[Mapper 命名规则](../../AGENTS.md#mybatis-plus-与自定义-mapper-命名)区分 Java 默认方法与独立 SQL 映射。`BaseMapperX` 的 `selectPage` 重载复用已有查询，不要为每个重载创建同名 XML 语句。新增包装器说明空集合、空值和条件省略对查询范围的影响。
- [拦截器顺序测试](src/test/java/com/ruoyi/framework/mybatis/config/RuoyiMybatisAutoConfigurationTest.java)核对基础配置中的分页、乐观锁及 ForUpdate 顺序。租户、数据权限或方言变化还要检查实际组合后的 SQL 与结果，不能由该测试推断真实数据库兼容。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
