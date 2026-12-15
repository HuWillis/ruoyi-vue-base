# Elasticsearch Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-elasticsearch`。
- Java 包：`com.ruoyi.framework.elasticsearch`。
- 封装 Elasticsearch/Easy-ES 的自动配置与 ES Mapper 扫描。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiElasticsearchAutoConfiguration](src/main/java/com/ruoyi/framework/elasticsearch/config/RuoyiElasticsearchAutoConfiguration.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先读自动配置与 POM，再确认实际消费者和索引映射。
3. 依赖升级时核对客户端、Easy-ES 与目标服务端版本的兼容证据。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-elasticsearch -am verify
```

本模块目前没有 src/test。verify 可验证编译及上游测试；客户端或查询行为变更需补足相称的配置/契约验证，真实集群未测试要明确说明。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 扫描约定位于根包下的 mapper.es，修改扫描规则需核对配置属性与实际消费者。
- 进入 Maven reactor 不代表 server 已启用搜索或连接真实集群，以消费依赖及配置为准。

## 6. 开发规范与交付检查

- 不把关系库 Mapper 混入 ES 扫描，不以虚构索引或空结果掩盖连接失败。
- 索引结构变化说明兼容、重建或迁移影响；真实索引操作必须在已授权环境。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
