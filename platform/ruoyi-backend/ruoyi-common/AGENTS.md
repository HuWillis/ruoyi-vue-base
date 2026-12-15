# 公共模块工程规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-common`。
- Java 根包：`com.ruoyi.common`。
- 提供通用结果、分页、异常、枚举和工具；供框架及功能模块复用。

## 2. 模块导航

- [POM](pom.xml)
- [CommonResult](src/main/java/com/ruoyi/common/model/CommonResult.java)
- [PageResult](src/main/java/com/ruoyi/common/model/PageResult.java)
- [ServiceException](src/main/java/com/ruoyi/common/exception/ServiceException.java)
- [common](src/main/java/com/ruoyi/common)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先查现有类型及工具调用方，确认需求是否属于全项目共享语义。
3. 再读对应单测；修改序列化、时间或分页时核对所有使用方的接口契约。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-common -am verify
```

现有测试覆盖集合、时间、JSON、分页、HTTP 工具等。此命令覆盖本模块及上游，不自动覆盖所有依赖 common 的功能模块；公共契约变更需扩大到消费者。

## 5. 本工程关键事实

- 不依赖 framework、system、infra 或 workflow；已有工具使用 Spring、Jackson、Hutool 等库，并非仅依赖 JDK。
- Web Servlet 适配属于 framework，功能专属 DTO、常量与 SDK 适配留在所属功能。
- CommonResult、PageResult、ErrorCode、ServiceException 是已有公共契约，不能另建同义体系。

## 6. 开发规范与交付检查

- 泛型工具按[后端注释规范](../AGENTS.md#代码注释规范)说明类型参数、可空性、集合可变性和异常。新增纯静态工具前先查已有实现，按[质量检查](../AGENTS.md#高频质量检查)核对封装和资源归属。
- 分页转换区分无匹配记录与当前页越界。`PageResult.empty()` 返回总数 0，`PageResult.empty(total)` 保留给定总数，核查调用方能否正确展示空页和总量。
- 检查空值、边界数值、日期时区、序列化兼容及异常语义，不借工具修复改变接口字段。
- 运行相关现有工具测试；公共结果或序列化变更需覆盖后端调用方及必要前端。
- 执行架构检查，确认没有反向业务依赖；源码格式仅调整当前修改范围。
