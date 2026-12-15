# Excel 与字典 Starter 工程规范

继承[框架总规范](../AGENTS.md)、[后端总规范](../../AGENTS.md)和[仓库总规范](../../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-spring-boot-starter-excel`。
- Java 包：`com.ruoyi.framework.excel / com.ruoyi.framework.dict`。
- 提供表格读写、转换、样式与字典框架回调。作为库参与应用装配，不是独立服务。

## 2. 模块导航

- [POM](pom.xml)
- [ExcelUtils](src/main/java/com/ruoyi/framework/excel/core/util/ExcelUtils.java)
- [DictFrameworkUtils](src/main/java/com/ruoyi/framework/dict/core/DictFrameworkUtils.java)
- [RuoyiDictAutoConfiguration](src/main/java/com/ruoyi/framework/dict/config/RuoyiDictAutoConfiguration.java)
- [自动配置注册清单](src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports)
- [现有测试与测试资源](src/test)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 先读 ExcelUtils、相关转换器和调用方的字段定义，再读对应测试。
3. 字典变更追踪自动配置、SPI、缓存及 system 实现；导出同时检查 HTTP 响应写入。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-framework/ruoyi-spring-boot-starter-excel -am verify
```

已有 ExcelUtilsTest、ColumnWidthMatchStyleStrategyTest、MultiDictConvertTest、DictFrameworkUtilsTest；格式变更需要读取生成文件并核对实际值或样式。

`-am` 覆盖上游，不自动覆盖下游消费者；跨模块契约变化按框架总规范扩大验证。

## 5. 本工程关键事实

- 表格实现以当前 POM 的 Fesod 依赖为准，不照搬旧版库的 API。
- DictDataCommonApi 及其数据契约位于 dict.spi，字典实现由功能模块提供。

## 6. 开发规范与交付检查

- 覆盖空单元格、字典缺失、多值转换、日期与列宽等受影响格式，不只检查文件生成成功。
- 导入错误要保留行/字段原因；导出异常、流关闭和响应头保持一致，不能输出敏感列。
- 核对实际消费模块、配置与已有契约；记录最终代码的实际验证和限制，提交范围遵循根规范。
