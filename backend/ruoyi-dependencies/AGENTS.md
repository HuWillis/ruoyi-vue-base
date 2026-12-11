# 依赖管理工程规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-dependencies`。
- BOM 工程，打包类型为 `pom`，集中管理内部模块及第三方版本。
- 不包含 Java 运行实现，不是应用启动入口。

## 2. 模块导航

- [POM](pom.xml)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 核对目标坐标的版本属性、dependencyManagement、实际消费 POM 与父工程的插件设置。
3. 升级时读取兼容说明，检查最终解析依赖及受影响模块；不能仅更新 BOM 后宣称运行正常。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f backend/pom.xml -pl ruoyi-dependencies -am validate
```

此命令只验证 BOM 及必要上游的模型；该工程没有业务测试。修改依赖后还需运行实际消费者的 verify，公共依赖影响广时执行完整 reactor。

## 5. 本工程关键事实

- BOM 的 dependencyManagement 管理版本，不会自动把库加入消费者的 classpath。
- 父 POM 负责聚合构建及插件配置；不要将依赖管理和 Maven 插件管理混为一处。
- 内部模块版本与父工程 revision 保持一致；新增模块是否需要纳入 BOM 取决于实际引用。

## 6. 开发规范与交付检查

- 版本调整必须对应当前需求，说明兼容性、传递依赖影响和验证范围。
- 不要通过重复指定版本、关闭 TLS 或伪造本地构件绕开解析失败。
- 涉及公共依赖升级时运行受影响消费者；正式改版遵循根规范，不因文档提交修改 SNAPSHOT。
