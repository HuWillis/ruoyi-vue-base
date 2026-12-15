# 地区与 IP Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-biz-ip`。
- Java 包：`com.ruoyi.framework.ip`。
- 提供地区树和本地 IP 归属地查询工具。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [IPUtils](src/main/java/com/ruoyi/framework/ip/core/utils/IPUtils.java)
- [AreaUtils](src/main/java/com/ruoyi/framework/ip/core/utils/AreaUtils.java)
- [src/main/resources](src/main/resources)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先读 AreaUtils、IPUtils 及其资源加载方式，再读使用它们的 system.ip 和 Excel 转换逻辑。
3. 检查现有地区层级、未知地址与资源缺失的处理方式。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-biz-ip -am verify
```

已有 IPUtilsTest、AreaUtilsTest；变更数据文件需验证资源能从最终 JAR 读取，工具测试不代表实时数据准确性。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 本模块使用本地地区/IP 数据，不是在线地图或实时定位服务。
- 本模块没有 Spring Boot 自动配置注册；工具与数据资源在消费者中使用。

## 6. 开发规范与交付检查

- 更新地区/IP 数据时注明来源与兼容影响，保留现有编号和树结构契约的必要兼容。
- 核对非法/未知 IP、空值、地区查找及打包后的资源读取，不将归属地当作精确定位。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
