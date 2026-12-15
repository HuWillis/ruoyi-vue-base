# 启动工程规范

继承[后端总规范](../AGENTS.md)和[仓库总规范](../../../AGENTS.md)。

## 1. 工程身份

- Maven artifactId：`ruoyi-server`。
- Java 根包：`com.ruoyi.server`。
- 唯一 Spring Boot 入口，负责依赖装配、组件扫描与环境配置；业务规则属于功能模块。

## 2. 模块导航

- [POM](pom.xml)
- [RuoyiServerApplication](src/main/java/com/ruoyi/server/RuoyiServerApplication.java)
- [application.yaml](src/main/resources/application.yaml)
- [application-local.yaml](src/main/resources/application-local.yaml)
- [application-prod.yaml](src/main/resources/application-prod.yaml)

## 3. AI 读取顺序

1. 上级规范、本文件及 POM。
2. 读取启动类与 application.yaml 的扫描配置，再核对 POM 中实际装配的功能模块。
3. 读取目标环境配置、仓库 compose.yaml 和启动脚本；不输出本地凭据。

## 4. 构建与测试

仓库根目录、JDK 17：

```bash
mvn -B -ntp -f platform/ruoyi-backend/pom.xml -pl ruoyi-server -am verify
```

本工程目前没有独立 src/test；-am 会构建并测试所需上游。需要真实启动时按 README 与 delivery/ruoyi-deploy/scripts/AGENTS.md 操作，打包成功不等于启动或外部服务连接成功。

## 5. 本工程关键事实

- 启动类读取 `ruoyi.info.component-scan-packages`，默认包含 server、system、infra、workflow。
- 新增业务模块必须核对 server 依赖及扫描配置；框架通过对应自动配置装配，不靠扩大业务组件扫描解决。
- 可执行产物为 `target/ruoyi-server.jar`；仓库运行脚本使用该产物，不自动编译。
- 包名扫描、实体别名、API 路径前缀和 Flowable 配置涉及兼容，不能只改一个 YAML 键就当作迁移完成。

## 6. 开发规范与交付检查

- 仅启动工程执行应用的 Boot `repackage`。检查打包依赖、扫描遗漏与重复装配，不在启动类中补写业务逻辑来绕过模块边界。
- 新增配置按[后端注释规范](../AGENTS.md#代码注释规范)写明来源、默认值与生效条件。切换环境后核对实际绑定和必要依赖缺失时的行为，认证失败不得降级为放行。
- 配置通过现有环境变量及本地覆盖注入，禁止提交实际密码或令牌。
- 启动前确认产物来自最终源码、目标端口属于本项目；不停止其他项目服务。
- 装配变更验证启动日志、健康接口和受影响 HTTP 链路；未执行启动不能声称运行成功。
